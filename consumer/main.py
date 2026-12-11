import json
import os
import signal
import sys
import time

import pika
import psycopg

from aggregate import day_of, hour_of, normalize_referrer, parse_user_agent
from geo import country_of

RABBITMQ_HOST = os.environ.get("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.environ.get("RABBITMQ_PORT", "5672"))
RABBITMQ_USER = os.environ.get("RABBITMQ_USER", "shortlink")
RABBITMQ_PASSWORD = os.environ.get("RABBITMQ_PASSWORD", "shortlink")
QUEUE = os.environ.get("CLICK_QUEUE", "shortlink.clicks.aggregate")

DATABASE_URL = os.environ.get(
    "DATABASE_URL", "postgresql://shortlink:shortlink@localhost:5432/shortlink"
)

UPSERT_SQL = """
INSERT INTO click_aggregates (short_code, day, referrer, count)
VALUES (%s, %s, %s, 1)
ON CONFLICT (short_code, day, referrer)
DO UPDATE SET count = click_aggregates.count + EXCLUDED.count
"""

DEVICE_UPSERT_SQL = """
INSERT INTO click_devices (short_code, day, device, browser, count)
VALUES (%s, %s, %s, %s, 1)
ON CONFLICT (short_code, day, device, browser)
DO UPDATE SET count = click_devices.count + EXCLUDED.count
"""

HOUR_UPSERT_SQL = """
INSERT INTO click_hours (short_code, hour, count)
VALUES (%s, %s, 1)
ON CONFLICT (short_code, hour)
DO UPDATE SET count = click_hours.count + EXCLUDED.count
"""

COUNTRY_UPSERT_SQL = """
INSERT INTO click_countries (short_code, country, count)
VALUES (%s, %s, 1)
ON CONFLICT (short_code, country)
DO UPDATE SET count = click_countries.count + EXCLUDED.count
"""


class StopFlag:
    def __init__(self):
        self._stopping = False

    def set(self):
        self._stopping = True

    def is_set(self):
        return self._stopping


def handle_message(db, body):
    event = json.loads(body.decode("utf-8"))
    short_code = event["shortCode"]
    day = day_of(event.get("clickedAt"))
    referrer = normalize_referrer(event.get("referrer"))
    device, browser = parse_user_agent(event.get("userAgent"))
    hour = hour_of(event.get("clickedAt"))
    country = country_of(event.get("ip"))
    with db.cursor() as cur:
        cur.execute(UPSERT_SQL, (short_code, day, referrer))
        cur.execute(DEVICE_UPSERT_SQL, (short_code, day, device, browser))
        cur.execute(HOUR_UPSERT_SQL, (short_code, hour))
        cur.execute(COUNTRY_UPSERT_SQL, (short_code, country))


def connect_with_retry(connect_fn, stop, label, delay=3):
    """Keep trying to connect until it works or the worker is told to stop."""
    while not stop.is_set():
        try:
            return connect_fn()
        except Exception as exc:  # noqa: BLE001 — retry transient startup failures
            print(f"{label} no disponible, reintentando en {delay}s: {exc}", file=sys.stderr, flush=True)
            time.sleep(delay)
    return None


def main():
    stop = StopFlag()
    signal.signal(signal.SIGINT, lambda *_: stop.set())
    signal.signal(signal.SIGTERM, lambda *_: stop.set())

    db = connect_with_retry(
        lambda: psycopg.connect(DATABASE_URL, autocommit=True), stop, "postgres"
    )
    if db is None:
        return 0

    credentials = pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASSWORD)
    parameters = pika.ConnectionParameters(
        host=RABBITMQ_HOST,
        port=RABBITMQ_PORT,
        credentials=credentials,
        heartbeat=30,
        blocked_connection_timeout=30,
    )
    connection = connect_with_retry(
        lambda: pika.BlockingConnection(parameters), stop, "rabbitmq"
    )
    if connection is None:
        db.close()
        return 0

    channel = connection.channel()
    channel.queue_declare(queue=QUEUE, durable=True)
    channel.basic_qos(prefetch_count=1)

    def on_message(ch, method, _properties, body):
        try:
            handle_message(db, body)
        except Exception as exc:  # noqa: BLE001 — log and reject without requeue loop
            print(f"error processing message: {exc}", file=sys.stderr)
            ch.basic_nack(delivery_tag=method.delivery_tag, requeue=False)
            return
        ch.basic_ack(delivery_tag=method.delivery_tag)

    channel.basic_consume(queue=QUEUE, on_message_callback=on_message)

    print(f"consumer listening on queue {QUEUE}", flush=True)
    while not stop.is_set():
        connection.process_data_events(time_limit=1)

    channel.stop_consuming()
    connection.close()
    db.close()
    print("consumer stopped", flush=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())

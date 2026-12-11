"""Pure aggregation helpers for the click consumer.

Kept separate from the I/O (pika/psycopg) so they can be unit-tested without
external services.
"""

from datetime import datetime, timezone
from urllib.parse import urlparse


def normalize_referrer(referrer):
    """Reduce a referrer URL to its host; empty/absent becomes '(direct)'."""
    if not referrer:
        return "(direct)"
    try:
        # Prepend a scheme when missing so urlparse reads a bare host as netloc.
        candidate = referrer if "://" in referrer else "http://" + referrer
        host = urlparse(candidate).netloc
        return host if host and " " not in host else "(direct)"
    except ValueError:
        return "(direct)"


def day_of(clicked_at):
    """UTC date of an ISO-8601 instant; fall back to today on parse errors."""
    if not clicked_at:
        return datetime.now(timezone.utc).date()
    try:
        dt = datetime.fromisoformat(clicked_at.replace("Z", "+00:00"))
        return dt.astimezone(timezone.utc).date()
    except ValueError:
        return datetime.now(timezone.utc).date()

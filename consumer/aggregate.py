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


_BOT_TOKENS = ("bot", "crawler", "spider", "curl", "wget", "headless")


def parse_user_agent(user_agent):
    """Classify a user-agent string into (device, browser).

    Lightweight heuristic (no external parser): fine for analytics bucketing.
    A production system would use a full UA-parser dataset instead.
    """
    if not user_agent:
        return ("other", "unknown")
    ua = user_agent.lower()

    if any(token in ua for token in _BOT_TOKENS):
        return ("bot", "unknown")

    if "tablet" in ua or "ipad" in ua:
        device = "tablet"
    elif any(token in ua for token in ("mobile", "iphone", "android", "windows phone")):
        device = "mobile"
    else:
        device = "desktop"

    if "edg/" in ua:
        browser = "Edge"
    elif "opr/" in ua or "opera" in ua:
        browser = "Opera"
    elif "firefox" in ua:
        browser = "Firefox"
    elif "crios" in ua:
        browser = "Chrome"
    elif "chrome" in ua:
        browser = "Chrome"
    elif "safari" in ua:
        browser = "Safari"
    else:
        browser = "unknown"

    return (device, browser)


def hour_of(clicked_at):
    """UTC hour of day (0-23) of an ISO-8601 instant; fall back to now on errors."""
    if not clicked_at:
        return datetime.now(timezone.utc).hour
    try:
        dt = datetime.fromisoformat(clicked_at.replace("Z", "+00:00"))
        return dt.astimezone(timezone.utc).hour
    except ValueError:
        return datetime.now(timezone.utc).hour

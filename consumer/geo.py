"""Geolocation helper for the click consumer.

Resolves an IP to an ISO 3166-1 alpha-2 country code using a free HTTP API
(ipwho.is) — no API key or database file required. Results are cached in memory,
and private/loopback addresses are skipped, so lookups degrade gracefully to
"unknown" when the network is unavailable.
"""

import json
import urllib.request

_cache = {}


def _is_private(ip):
    """True for loopback and RFC 1918 private addresses (no API call needed)."""
    if ip in ("127.0.0.1", "::1", "localhost"):
        return True
    if ip.startswith(("10.", "192.168.")):
        return True
    # 172.16.0.0/12
    if ip.startswith("172."):
        try:
            second = int(ip.split(".")[1])
            return 16 <= second <= 31
        except (ValueError, IndexError):
            return False
    return False


def _lookup(ip):
    url = f"https://ipwho.is/{ip}"
    req = urllib.request.Request(url, headers={"User-Agent": "shortlink/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=2) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        code = data.get("country_code")
        return code if code else "unknown"
    except Exception:
        return "unknown"


def country_of(ip):
    if not ip:
        return "unknown"
    if ip in _cache:
        return _cache[ip]
    if _is_private(ip):
        _cache[ip] = "unknown"
        return "unknown"
    country = _lookup(ip)
    _cache[ip] = country
    return country

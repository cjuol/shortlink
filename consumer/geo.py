"""Geolocation helper for the click consumer.

Resolves an IP to an ISO 3166-1 alpha-2 country code using a MaxMind GeoLite2
database. Degrades gracefully to "unknown" when the database file is absent or
the IP cannot be resolved (e.g. private addresses), so the pipeline keeps working
without the database installed.
"""

import os

import maxminddb

_reader = None
_loaded = False


def _get_reader():
    global _reader, _loaded
    if not _loaded:
        _loaded = True
        path = os.environ.get("GEOIP_DB", "/app/GeoLite2-Country.mmdb")
        try:
            _reader = maxminddb.open_database(path)
        except Exception:
            _reader = None
    return _reader


def country_of(ip):
    if not ip:
        return "unknown"
    reader = _get_reader()
    if reader is None:
        return "unknown"
    try:
        result = reader.get(ip)
        if result and "country" in result:
            return result["country"].get("iso_code") or "unknown"
    except Exception:
        pass
    return "unknown"

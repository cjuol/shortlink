import unittest
from datetime import datetime, timezone

from aggregate import day_of, normalize_referrer


class NormalizeReferrerTest(unittest.TestCase):
    def test_absent_is_direct(self):
        self.assertEqual(normalize_referrer(None), "(direct)")
        self.assertEqual(normalize_referrer(""), "(direct)")

    def test_full_url_extracts_host(self):
        self.assertEqual(normalize_referrer("https://twitter.com/some/path"), "twitter.com")

    def test_plain_host_passthrough(self):
        self.assertEqual(normalize_referrer("news.ycombinator.com"), "news.ycombinator.com")

    def test_malformed_with_spaces_is_direct(self):
        self.assertEqual(normalize_referrer("not a valid host"), "(direct)")


class DayOfTest(unittest.TestCase):
    def test_iso_instant_utc_date(self):
        self.assertEqual(day_of("2026-12-11T08:54:46.752349318Z"), datetime(2026, 12, 11).date())

    def test_offset_instant_normalized_to_utc(self):
        # 2026-12-10T23:30:00-05:00 == 2026-12-11T04:30:00Z
        self.assertEqual(day_of("2026-12-10T23:30:00-05:00"), datetime(2026, 12, 11).date())

    def test_missing_falls_back_to_today(self):
        self.assertEqual(day_of(None), datetime.now(timezone.utc).date())

    def test_malformed_falls_back_to_today(self):
        self.assertEqual(day_of("not-a-date"), datetime.now(timezone.utc).date())


if __name__ == "__main__":
    unittest.main()

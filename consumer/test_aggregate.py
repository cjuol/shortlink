import unittest
from datetime import datetime, timezone

from aggregate import day_of, hour_of, normalize_referrer, parse_user_agent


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


class ParseUserAgentTest(unittest.TestCase):
    def test_missing_is_other(self):
        self.assertEqual(parse_user_agent(None), ("other", "unknown"))
        self.assertEqual(parse_user_agent(""), ("other", "unknown"))

    def test_desktop_chrome(self):
        ua = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/148.0 Safari/537.36"
        self.assertEqual(parse_user_agent(ua), ("desktop", "Chrome"))

    def test_mobile_chrome_android(self):
        ua = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
        self.assertEqual(parse_user_agent(ua), ("mobile", "Chrome"))

    def test_iphone_safari(self):
        ua = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Version/17.0 Mobile/15E148 Safari/604.1"
        self.assertEqual(parse_user_agent(ua), ("mobile", "Safari"))

    def test_tablet_ipad(self):
        ua = "Mozilla/5.0 (iPad; CPU OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Version/17.0 Safari/604.1"
        self.assertEqual(parse_user_agent(ua), ("tablet", "Safari"))

    def test_firefox_desktop(self):
        ua = "Mozilla/5.0 (X11; Linux x86_64; rv:130.0) Gecko/20100101 Firefox/130.0"
        self.assertEqual(parse_user_agent(ua), ("desktop", "Firefox"))

    def test_bot(self):
        self.assertEqual(parse_user_agent("Googlebot/2.1 (+http://www.google.com/bot.html)"), ("bot", "unknown"))


class HourOfTest(unittest.TestCase):
    def test_utc_hour(self):
        self.assertEqual(hour_of("2026-12-11T08:54:46Z"), 8)
        self.assertEqual(hour_of("2026-12-11T00:00:00Z"), 0)
        self.assertEqual(hour_of("2026-12-11T23:59:59Z"), 23)

    def test_offset_normalized_to_utc(self):
        # 2026-12-10T23:30:00-05:00 == 2026-12-11T04:30:00Z -> hour 4
        self.assertEqual(hour_of("2026-12-10T23:30:00-05:00"), 4)

    def test_missing_falls_back_to_now(self):
        self.assertEqual(hour_of(None), datetime.now(timezone.utc).hour)

    def test_malformed_falls_back_to_now(self):
        self.assertEqual(hour_of("nope"), datetime.now(timezone.utc).hour)


if __name__ == "__main__":
    unittest.main()

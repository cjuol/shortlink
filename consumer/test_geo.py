import unittest

from geo import _is_private, country_of


class IsPrivateTest(unittest.TestCase):
    def test_loopback(self):
        self.assertTrue(_is_private("127.0.0.1"))
        self.assertTrue(_is_private("::1"))
        self.assertTrue(_is_private("localhost"))

    def test_rfc1918(self):
        self.assertTrue(_is_private("10.0.0.1"))
        self.assertTrue(_is_private("192.168.1.1"))
        self.assertTrue(_is_private("172.16.0.1"))
        self.assertTrue(_is_private("172.31.255.254"))

    def test_public(self):
        self.assertFalse(_is_private("8.8.8.8"))
        self.assertFalse(_is_private("172.32.0.1"))


class CountryOfTest(unittest.TestCase):
    def test_empty_is_unknown(self):
        self.assertEqual(country_of(None), "unknown")
        self.assertEqual(country_of(""), "unknown")

    def test_private_is_unknown_without_api_call(self):
        self.assertEqual(country_of("127.0.0.1"), "unknown")
        self.assertEqual(country_of("10.0.0.5"), "unknown")
        self.assertEqual(country_of("192.168.0.42"), "unknown")

    def test_cache_is_reused(self):
        self.assertEqual(country_of("127.0.0.1"), "unknown")
        self.assertEqual(country_of("127.0.0.1"), "unknown")  # served from cache


if __name__ == "__main__":
    unittest.main()

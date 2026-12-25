package com.oltd.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OtdUrlRouterTest {

    @Test
    fun hasAuthTokenCookie_matchesExactCookieNameWithValue() {
        assertTrue(OtdUrlRouter.hasAuthTokenCookie("ct0=abc123; auth_token=deadbeef; twid=u%3D1"))
        assertTrue(OtdUrlRouter.hasAuthTokenCookie("auth_token=xyz"))
        assertFalse(OtdUrlRouter.hasAuthTokenCookie("auth_token=; ct0=abc"))
        assertFalse(OtdUrlRouter.hasAuthTokenCookie("fake_auth_token=xyz; ct0=abc"))
        assertFalse(OtdUrlRouter.hasAuthTokenCookie("foo=auth_token_value"))
        assertFalse(OtdUrlRouter.hasAuthTokenCookie(null))
        assertFalse(OtdUrlRouter.hasAuthTokenCookie(""))
    }

    @Test
    fun isTweetDeckUrl_rejectsSpoofedQueryStrings() {
        assertTrue(OtdUrlRouter.isTweetDeckUrl("https://x.com/i/tweetdeck"))
        assertTrue(OtdUrlRouter.isTweetDeckUrl("https://x.com/i/tweetdeck?foo=bar"))
        assertTrue(OtdUrlRouter.isTweetDeckUrl("https://twitter.com/i/tweetdeck"))
        assertTrue(OtdUrlRouter.isTweetDeckUrl("https://tweetdeck.twitter.com/"))
        assertTrue(OtdUrlRouter.isTweetDeckUrl("https://tweetdeck.x.com/"))

        assertFalse(OtdUrlRouter.isTweetDeckUrl("https://evil.com/?next=https://x.com/i/tweetdeck"))
        assertFalse(OtdUrlRouter.isTweetDeckUrl("https://notx.com/i/tweetdeck"))
        assertFalse(OtdUrlRouter.isTweetDeckUrl("javascript:alert('/i/tweetdeck')"))
    }

    @Test
    fun isPostLoginHomeUrl_matchesOnlyXHome() {
        assertTrue(OtdUrlRouter.isPostLoginHomeUrl("https://x.com/home"))
        assertTrue(OtdUrlRouter.isPostLoginHomeUrl("https://x.com/home/"))
        assertTrue(OtdUrlRouter.isPostLoginHomeUrl("https://twitter.com/home"))

        assertFalse(OtdUrlRouter.isPostLoginHomeUrl("https://evil.com/x.com/home"))
        assertFalse(OtdUrlRouter.isPostLoginHomeUrl("https://x.com/home_timeline"))
    }

    @Test
    fun shouldKeepInWebView_routesExternalAndTcoLinksOut() {
        assertTrue(OtdUrlRouter.shouldKeepInWebView("https://x.com/i/tweetdeck"))
        assertTrue(OtdUrlRouter.shouldKeepInWebView("https://x.com/login"))
        assertTrue(OtdUrlRouter.shouldKeepInWebView("https://x.com/i/flow/login"))
        assertTrue(OtdUrlRouter.shouldKeepInWebView("https://accounts.google.com/o/oauth2/auth"))

        assertFalse(OtdUrlRouter.shouldKeepInWebView("https://t.co/abc123"))
        assertFalse(OtdUrlRouter.shouldKeepInWebView("https://youtube.com/watch?v=123"))
        assertFalse(OtdUrlRouter.shouldKeepInWebView("mailto:test@example.com"))
        assertFalse(OtdUrlRouter.shouldKeepInWebView("intent://scan/#Intent;end"))
    }

    @Test
    fun isSameHost_distinguishesMainFrameFromSubresources() {
        assertTrue(OtdUrlRouter.isSameHost("https://X.COM/i/tweetdeck", "https://x.com/login"))
        assertFalse(OtdUrlRouter.isSameHost("https://expired-site.example/img.jpg", "https://x.com/i/tweetdeck"))
    }

    @Test
    fun isTrustedBridgeOrigin_allowsOnlyHttpsXTweetDeck() {
        assertTrue(OtdUrlRouter.isTrustedBridgeOrigin("https://x.com/i/tweetdeck"))
        assertTrue(OtdUrlRouter.isTrustedBridgeOrigin("https://x.com/i/tweetdeck?via_twitter_login=true"))

        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin("http://x.com/i/tweetdeck"))
        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin("https://x.com/login"))
        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin("https://accounts.google.com/o/oauth2/auth"))
        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin("https://client-api.arkoselabs.com/fc/gc/"))
        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin("https://evil.com/i/tweetdeck"))
        assertFalse(OtdUrlRouter.isTrustedBridgeOrigin(null))
    }

    @Test
    fun isSafeExternalScheme_blocksLocalAndScriptSchemes() {
        assertTrue(OtdUrlRouter.isSafeExternalScheme("https://example.com"))
        assertTrue(OtdUrlRouter.isSafeExternalScheme("http://example.com"))
        assertTrue(OtdUrlRouter.isSafeExternalScheme("mailto:user@example.com"))
        assertTrue(OtdUrlRouter.isSafeExternalScheme("tel:+254700000000"))
        assertTrue(OtdUrlRouter.isSafeExternalScheme("intent://example.com/#Intent;scheme=https;end"))

        assertFalse(OtdUrlRouter.isSafeExternalScheme("file:///etc/passwd"))
        assertFalse(OtdUrlRouter.isSafeExternalScheme("content://com.oltd.android/cookies"))
        assertFalse(OtdUrlRouter.isSafeExternalScheme("javascript:alert(1)"))
        assertFalse(OtdUrlRouter.isSafeExternalScheme("data:text/html,<script>alert(1)</script>"))
        assertFalse(OtdUrlRouter.isSafeExternalScheme(""))
        assertFalse(OtdUrlRouter.isSafeExternalScheme(null))
    }
}

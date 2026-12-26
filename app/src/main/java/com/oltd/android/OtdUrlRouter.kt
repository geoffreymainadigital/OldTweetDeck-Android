package com.oltd.android

import java.net.URI

/**
 * Pure-Kotlin URL and cookie classifier for OldTweetDeck navigation and interception.
 * Kept free of Android framework classes so it can be thoroughly unit-tested on the JVM.
 */
object OtdUrlRouter {

    const val TARGET_TWEETDECK_URL = "https://x.com/i/tweetdeck"
    const val LOGIN_URL = "https://x.com/login"
    const val PROFILE_SETTINGS_URL = "https://x.com/settings/profile"
    const val ASSET_PATH_PREFIX = "/__otd_assets__/"

    private val legacyTweetDeckHosts = setOf(
        "tweetdeck.com",
        "www.tweetdeck.com",
        "tweetdeck.twitter.com",
        "tweetdeck.x.com"
    )

    private val xHosts = setOf(
        "x.com",
        "www.x.com",
        "mobile.x.com",
        "twitter.com",
        "www.twitter.com",
        "mobile.twitter.com"
    )

    // Third-party identity providers used by X's "Sign in with Google / Apple" flows
    private val oauthHosts = setOf(
        "accounts.google.com",
        "appleid.apple.com",
        "arkoselabs.com",
        "client-api.arkoselabs.com",
        "twitter-api.arkoselabs.com"
    )

    private val authPathPrefixes = listOf(
        "/login",
        "/logout",
        "/i/flow/",
        "/i/jf/onboarding",
        "/account/",
        "/oauth/",
        "/i/oauth2/"
    )

    fun parseUri(rawUrl: String?): URI? {
        if (rawUrl.isNullOrBlank()) return null
        return try {
            URI(rawUrl)
        } catch (_: Exception) {
            null
        }
    }

    fun isLegacyTweetDeckHost(host: String?): Boolean {
        val normalized = host?.lowercase() ?: return false
        return normalized in legacyTweetDeckHosts
    }

    fun isLocalAssetRequest(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path ?: return false
        return scheme == "https" && host == "x.com" && path.startsWith(ASSET_PATH_PREFIX)
    }

    fun isTweetDeckMainFrameRequest(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path ?: return false
        return scheme == "https" && host == "x.com" && path.startsWith("/i/tweetdeck")
    }

    fun isTweetDeckUrl(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path ?: ""
        if (host in legacyTweetDeckHosts) return true
        return host in xHosts && path.startsWith("/i/tweetdeck")
    }

    fun isAuthFlowUrl(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path?.lowercase() ?: ""
        if (host in oauthHosts || oauthHosts.any { host.endsWith(".$it") }) return true
        if (host !in xHosts) return false
        return authPathPrefixes.any { path.startsWith(it) }
    }

    fun isPostLoginHomeUrl(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https") return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path?.lowercase() ?: ""
        return host in xHosts && (path == "/home" || path == "/home/")
    }

    /**
     * Returns true for X/Twitter's Edit Profile settings route so it opens inside the
     * authenticated WebView on x.com instead of leaking to an unauthenticated browser
     * where twitter.com/settings/profile can resolve to @Settings.
     */
    fun isProfileSettingsUrl(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host?.lowercase() ?: return false
        val path = uri.path?.lowercase() ?: ""
        return host in xHosts && (path == "/settings/profile" || path.startsWith("/settings/profile/"))
    }

    /**
     * Returns true if the URL should stay inside the WebView (TweetDeck, login/OAuth flows,
     * profile editor, anti-bot challenges). External websites and t.co outbound links return
     * false so they open in Custom Tabs without wiping the user's TweetDeck state.
     */
    fun shouldKeepInWebView(rawUrl: String?): Boolean {
        val uri = parseUri(rawUrl) ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme != "https" && scheme != "http") return false
        val host = uri.host?.lowercase() ?: return false
        if (host == "t.co") return false
        if (isTweetDeckUrl(rawUrl)) return true
        if (isAuthFlowUrl(rawUrl)) return true
        if (isPostLoginHomeUrl(rawUrl)) return true
        if (isProfileSettingsUrl(rawUrl)) return true
        // Allow root x.com/twitter.com redirects during login handoff
        val path = uri.path ?: ""
        return host in xHosts && (path.isEmpty() || path == "/")
    }

    /**
     * Parses an HTTP Cookie header string and checks whether a non-empty `auth_token` cookie exists.
     */
    fun hasAuthTokenCookie(cookieHeader: String?): Boolean {
        if (cookieHeader.isNullOrBlank()) return false
        return cookieHeader.split(";").any { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) return@any false
            val name = part.substring(0, idx).trim()
            val value = part.substring(idx + 1).trim()
            name == "auth_token" && value.isNotEmpty()
        }
    }

    /**
     * Returns true ONLY if the current main-frame URL is a trusted HTTPS TweetDeck origin
     * allowed to invoke privileged OtdAndroidBridge methods.
     */
    fun isTrustedBridgeOrigin(rawUrl: String?): Boolean {
        return isTweetDeckMainFrameRequest(rawUrl)
    }

    /**
     * Rejects dangerous local/script URI schemes before launching external Android Intents.
     */
    fun isSafeExternalScheme(rawUrl: String?): Boolean {
        val scheme = parseUri(rawUrl)?.scheme?.lowercase() ?: return false
        return scheme in setOf("http", "https", "mailto", "tel", "intent")
    }

    /**
     * Compares normalized hostnames of two URLs (used to separate main-frame SSL errors
     * from third-party subresource SSL errors).
     */
    fun isSameHost(urlA: String?, urlB: String?): Boolean {
        val hostA = parseUri(urlA)?.host?.lowercase() ?: return false
        val hostB = parseUri(urlB)?.host?.lowercase() ?: return false
        return hostA == hostB
    }
}

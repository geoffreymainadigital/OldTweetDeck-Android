package com.oltd.android

import android.content.res.AssetManager
import android.util.Log
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.io.IOException

/**
 * Serves the allowlisted local OldTweetDeck shell and static JS/CSS bundles
 * directly on the https://x.com origin via WebViewClient.shouldInterceptRequest.
 */
class OtdAssetServer(private val assets: AssetManager) {

    private val allowedAssets = mapOf(
        "bundle.css" to "text/css",
        "mobile.css" to "text/css",
        "solver.html" to "text/html",
        "challenge.js" to "application/javascript",
        "interception.js" to "application/javascript",
        "vendor.js" to "application/javascript",
        "bundle.js" to "application/javascript",
        "twitter-text.js" to "application/javascript",
        "android-ui.js" to "application/javascript"
    )

    @Volatile
    private var cachedIndexHtml: String? = null

    fun buildDocumentResponse(
        desktopMode: Boolean,
        glassMode: Boolean,
        isDebug: Boolean
    ): WebResourceResponse? {
        val rawHtml = try {
            cachedIndexHtml ?: assets.open("index.html").bufferedReader().use { it.readText() }
                .also { cachedIndexHtml = it }
        } catch (e: IOException) {
            if (isDebug) Log.e(TAG, "Failed to read index.html asset: ${e.message}")
            return null
        }

        val prefix = OtdUrlRouter.ASSET_PATH_PREFIX
        val cssTags = """
            <link rel="stylesheet" id="otd-bundle-css" href="https://x.com${prefix}bundle.css">
            <link rel="stylesheet" id="otd-mobile-css" href="https://x.com${prefix}mobile.css">
        """.trimIndent()

        val debugFlag = if (isDebug) "window.__OTD_DEBUG__ = true;" else ""
        val layoutSetup = if (desktopMode) {
            "document.body && document.body.classList.add('otd-desktop-mode');"
        } else {
            ""
        }
        val glassSetup = if (glassMode) {
            "document.body && document.body.classList.add('otd-glass-mode');"
        } else {
            ""
        }

        val scriptTags = """
            <script>$debugFlag$layoutSetup$glassSetup</script>
            <script src="https://x.com${prefix}challenge.js"></script>
            <script src="https://x.com${prefix}interception.js"></script>
            <script src="https://x.com${prefix}vendor.js"></script>
            <script src="https://x.com${prefix}bundle.js"></script>
            <script src="https://x.com${prefix}twitter-text.js"></script>
            <script src="https://x.com${prefix}android-ui.js"></script>
        """.trimIndent()

        var html = rawHtml
        html = if (html.contains("</head>", ignoreCase = true)) {
            html.replaceFirst("</head>", "$cssTags\n</head>", ignoreCase = true)
        } else {
            "$cssTags\n$html"
        }
        html = if (html.contains("</body>", ignoreCase = true)) {
            html.replaceFirst("</body>", "$scriptTags\n</body>", ignoreCase = true)
        } else {
            "$html\n$scriptTags"
        }

        val bytes = html.toByteArray(Charsets.UTF_8)
        val headers = mapOf(
            "Cache-Control" to "no-store, no-cache, must-revalidate",
            "Content-Type" to "text/html; charset=utf-8"
        )
        if (isDebug) {
            Log.d(TAG, "Served native OldTweetDeck HTML shell (${bytes.size} bytes, desktopMode=$desktopMode)")
        }
        return WebResourceResponse("text/html", "utf-8", 200, "OK", headers, ByteArrayInputStream(bytes))
    }

    fun serveAsset(assetName: String, isDebug: Boolean): WebResourceResponse? {
        val mimeType = allowedAssets[assetName] ?: return null
        return try {
            val stream = assets.open(assetName)
            val headers = mapOf(
                "Cache-Control" to "no-store",
                "Access-Control-Allow-Origin" to "https://x.com"
            )
            if (isDebug) Log.d(TAG, "Serving local asset: $assetName ($mimeType)")
            WebResourceResponse(mimeType, "utf-8", 200, "OK", headers, stream)
        } catch (e: IOException) {
            if (isDebug) Log.e(TAG, "Failed to serve local asset $assetName: ${e.message}")
            null
        }
    }

    companion object {
        private const val TAG = "OtdAssetServer"
    }
}

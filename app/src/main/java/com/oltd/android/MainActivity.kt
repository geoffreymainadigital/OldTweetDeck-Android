package com.oltd.android

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Bundle
import android.os.Environment
import android.os.Message
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.SslErrorHandler
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var fullscreenContainer: FrameLayout
    private lateinit var errorLayout: LinearLayout
    private lateinit var btnRetry: Button
    private lateinit var btnResetSession: Button

    private lateinit var assetServer: OtdAssetServer

    // Modern desktop Chrome user-agent for authenticated TweetDeck sessions
    private val desktopUserAgent =
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/136.0.0.0 Safari/537.36"

    // Genuine Android Chrome-compatible user-agent derived from the system WebView for X login flows,
    // avoiding desktop-Linux UA vs Android Client-Hints mismatches that trigger X login rate-limits.
    private lateinit var authUserAgent: String

    @Volatile
    private var mainFrameError = false

    @Volatile
    private var servedOtdShell = false

    @Volatile
    private var currentMainUrl: String = OtdUrlRouter.TARGET_TWEETDECK_URL

    @Volatile
    private var authExpiryHandled = false

    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val callback = filePathCallback
        filePathCallback = null
        if (callback == null) return@registerForActivityResult

        val uris = extractSelectedUris(result.resultCode, result.data)
        callback.onReceiveValue(uris)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        assetServer = OtdAssetServer(assets)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        fullscreenContainer = findViewById(R.id.fullscreenContainer)
        errorLayout = findViewById(R.id.errorLayout)
        btnRetry = findViewById(R.id.btnRetry)
        btnResetSession = findViewById(R.id.btnResetSession)

        setupWebView()
        setupListeners()
        setupBackNavigation()

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onDestroy() {
        filePathCallback?.onReceiveValue(null)
        filePathCallback = null
        exitFullscreen()

        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.stopLoading()
        webView.removeJavascriptInterface(JS_BRIDGE_NAME)
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        webView.destroy()

        super.onDestroy()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.setBackgroundColor(BG_DARK_COLOR)

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        authUserAgent = WebSettings.getDefaultUserAgent(this)
            .replace("; wv)", ")")
            .replace("Version/4.0 ", "")
        val initialHasAuth = OtdUrlRouter.hasAuthTokenCookie(
            CookieManager.getInstance().getCookie("https://x.com")
        )
        settings.userAgentString = if (initialHasAuth) desktopUserAgent else authUserAgent
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.mediaPlaybackRequiresUserGesture = false
        settings.allowFileAccess = false
        settings.setSupportMultipleWindows(true)
        settings.javaScriptCanOpenWindowsAutomatically = false

        // Pinch-to-zoom available (especially helpful in Desktop Layout mode)
        settings.setSupportZoom(true)
        settings.builtInZoomControls = true
        settings.displayZoomControls = false

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.addJavascriptInterface(OtdAndroidBridge(), JS_BRIDGE_NAME)

        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            startMediaDownload(url, userAgent, contentDisposition, mimeType)
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (OtdUrlRouter.isTweetDeckMainFrameRequest(currentMainUrl)) {
                    progressBar.visibility = View.GONE
                    return
                }
                if (newProgress < 100) {
                    progressBar.visibility = View.VISIBLE
                    progressBar.progress = newProgress
                } else {
                    progressBar.visibility = View.GONE
                }
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                this@MainActivity.filePathCallback?.onReceiveValue(null)
                this@MainActivity.filePathCallback = filePathCallback

                val allowMultiple = fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                val acceptTypes = fileChooserParams?.acceptTypes
                    ?.filter { it.isNotBlank() }
                    ?.toTypedArray()
                    ?: emptyArray()

                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = if (acceptTypes.size == 1 && acceptTypes[0].contains("/")) {
                        acceptTypes[0]
                    } else {
                        "*/*"
                    }
                    if (acceptTypes.isNotEmpty()) {
                        val mimeTypes = acceptTypes.map { t ->
                            when {
                                t.contains("/") -> t
                                t.equals(".json", ignoreCase = true) -> "application/json"
                                else -> "*/*"
                            }
                        }.distinct().toTypedArray()
                        if (mimeTypes.isNotEmpty() && !mimeTypes.contains("*/*")) {
                            putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
                        }
                    }
                    putExtra(Intent.EXTRA_ALLOW_MULTIPLE, allowMultiple)
                }

                return try {
                    fileChooserLauncher.launch(Intent.createChooser(intent, null))
                    true
                } catch (_: ActivityNotFoundException) {
                    this@MainActivity.filePathCallback?.onReceiveValue(null)
                    this@MainActivity.filePathCallback = null
                    false
                }
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                // Create a transient WebView solely to capture the target URL from target="_blank"
                val popupView = WebView(this@MainActivity)
                popupView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        v: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url?.toString()
                        if (!url.isNullOrBlank()) {
                            handleOutgoingUrl(url)
                        }
                        v?.destroy()
                        return true
                    }
                }
                transport.webView = popupView
                resultMsg.sendToTarget()
                return true
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                fullscreenContainer.removeAllViews()
                fullscreenContainer.addView(view)
                fullscreenContainer.visibility = View.VISIBLE
                webView.visibility = View.GONE
            }

            override fun onHideCustomView() {
                exitFullscreen()
            }

            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                if (BuildConfig.DEBUG && consoleMessage != null) {
                    Log.d(
                        "OTD_CONSOLE",
                        "[${consoleMessage.sourceId()}:${consoleMessage.lineNumber()}] ${consoleMessage.message()}"
                    )
                }
                return super.onConsoleMessage(consoleMessage)
            }
        }

        webView.webViewClient = object : WebViewClient() {

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                val rawUrl = uri.toString()

                // 1. Serve allowlisted local assets directly on https://x.com/__otd_assets__/
                if (OtdUrlRouter.isLocalAssetRequest(rawUrl)) {
                    val assetName = uri.path?.removePrefix(OtdUrlRouter.ASSET_PATH_PREFIX) ?: return null
                    return assetServer.serveAsset(assetName, BuildConfig.DEBUG)
                }

                // 2. Intercept the main https://x.com/i/tweetdeck document when authenticated
                if (request.isForMainFrame && OtdUrlRouter.isTweetDeckMainFrameRequest(rawUrl)) {
                    val cookies = cookieManager.getCookie("https://x.com")
                    val hasAuth = OtdUrlRouter.hasAuthTokenCookie(cookies)
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "Intercept check on /i/tweetdeck: hasAuth=$hasAuth")
                    }
                    if (hasAuth) {
                        val response = assetServer.buildDocumentResponse(
                            isDebug = BuildConfig.DEBUG
                        )
                        if (response != null) {
                            servedOtdShell = true
                            authExpiryHandled = false
                            return response
                        }
                    } else {
                        servedOtdShell = false
                    }
                }

                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                if (BuildConfig.DEBUG) Log.d(TAG, "onPageStarted -> $url")
                if (!url.isNullOrBlank() && !url.startsWith("chrome-error://")) {
                    currentMainUrl = url
                }
                mainFrameError = false
                errorLayout.visibility = View.GONE
                webView.visibility = View.VISIBLE
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                super.doUpdateVisitedHistory(view, url, isReload)
                if (url.isNullOrBlank()) return
                if (!url.startsWith("chrome-error://")) {
                    currentMainUrl = url
                }
                // X's login flow navigates to /home via SPA history.pushState without always firing onPageFinished
                if (OtdUrlRouter.isPostLoginHomeUrl(url)) {
                    val cookies = cookieManager.getCookie("https://x.com")
                    if (OtdUrlRouter.hasAuthTokenCookie(cookies)) {
                        if (BuildConfig.DEBUG) Log.d(TAG, "SPA login complete -> redirecting to TweetDeck")
                        servedOtdShell = false
                        webView.settings.userAgentString = desktopUserAgent
                        cookieManager.flush()
                        webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
                    }
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "onPageFinished -> $url (error=$mainFrameError, servedShell=$servedOtdShell)")
                }
                cookieManager.flush()

                if (mainFrameError || url.isNullOrBlank() || url.startsWith("chrome-error://")) {
                    return
                }

                val cookies = cookieManager.getCookie("https://x.com")
                val hasAuth = OtdUrlRouter.hasAuthTokenCookie(cookies)

                when {
                    OtdUrlRouter.isTweetDeckUrl(url) -> {
                        if (!hasAuth) {
                            webView.settings.userAgentString = authUserAgent
                            webView.loadUrl(OtdUrlRouter.LOGIN_URL)
                            return
                        }
                        if (!servedOtdShell) {
                            webView.settings.userAgentString = desktopUserAgent
                            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
                            return
                        }
                    }
                    OtdUrlRouter.isAuthFlowUrl(url) -> {
                        servedOtdShell = false
                        if (webView.settings.userAgentString != authUserAgent) {
                            webView.settings.userAgentString = authUserAgent
                        }
                    }
                    OtdUrlRouter.isPostLoginHomeUrl(url) && hasAuth -> {
                        if (!servedOtdShell) {
                            webView.settings.userAgentString = desktopUserAgent
                            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
                        }
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                if (BuildConfig.DEBUG) {
                    Log.e(
                        TAG,
                        "onReceivedError (${error?.errorCode}): ${error?.description} at ${request?.url} (mainFrame=${request?.isForMainFrame})"
                    )
                }
                if (request?.isForMainFrame == true) {
                    mainFrameError = true
                    showError()
                }
            }

            override fun onReceivedSslError(
                view: WebView?,
                handler: SslErrorHandler?,
                error: SslError?
            ) {
                // Always reject invalid certificates for security
                handler?.cancel()
                val failingUrl = error?.url
                if (BuildConfig.DEBUG) {
                    Log.e(TAG, "SSL Error (${error?.primaryError}) at $failingUrl")
                }
                // Only disrupt the UI if the main frame itself failed SSL validation,
                // NOT when a third-party image/card inside a tweet has a bad cert.
                if (OtdUrlRouter.isSameHost(failingUrl, currentMainUrl)) {
                    mainFrameError = true
                    showError()
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                return handleOutgoingUrl(url)
            }
        }
    }

    /**
     * Routes navigation requests:
     * - Legacy tweetdeck.* domains redirect to https://x.com/i/tweetdeck
     * - X auth/OAuth/TweetDeck routes stay inside WebView
     * - External websites and non-HTTP schemes open in Custom Tabs / system apps
     * Returns true if the URL was handled natively (intercepted), false to let WebView load it.
     */
    private fun handleOutgoingUrl(url: String): Boolean {
        val uri = OtdUrlRouter.parseUri(url)
        val host = uri?.host?.lowercase()
        val scheme = uri?.scheme?.lowercase()

        if (OtdUrlRouter.isLegacyTweetDeckHost(host)) {
            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
            return true
        }

        if (OtdUrlRouter.isProfileSettingsUrl(url)) {
            servedOtdShell = false
            webView.loadUrl(OtdUrlRouter.PROFILE_SETTINGS_URL)
            return true
        }

        if (OtdUrlRouter.shouldKeepInWebView(url)) {
            return false
        }

        if (scheme == "http" || scheme == "https") {
            openInCustomTab(url)
            return true
        }

        // Non-HTTP schemes (mailto:, tel:, intent://, etc.)
        openExternalIntent(url)
        return true
    }

    private fun openInCustomTab(url: String) {
        try {
            val colors = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(BG_DARK_COLOR)
                .build()
            val intent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colors)
                .setShowTitle(true)
                .build()
            intent.launchUrl(this, Uri.parse(url))
        } catch (_: Exception) {
            openExternalIntent(url)
        }
    }

    private fun openExternalIntent(url: String) {
        if (!OtdUrlRouter.isSafeExternalScheme(url)) {
            if (BuildConfig.DEBUG) Log.w(TAG, "Blocked unsafe external URI scheme")
            return
        }
        try {
            val intent = if (url.startsWith("intent://", ignoreCase = true)) {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME).apply {
                    // Prevent intent:// links from targeting internal/unexported components or arbitrary actions
                    action = Intent.ACTION_VIEW
                    component = null
                    selector = null
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
            } else {
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
            }
            if (intent.data != null && !OtdUrlRouter.isSafeExternalScheme(intent.data.toString())) {
                if (BuildConfig.DEBUG) Log.w(TAG, "Blocked unsafe parsed intent data URI")
                return
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, R.string.no_app_for_link, Toast.LENGTH_SHORT).show()
        }
    }

    private fun startMediaDownload(
        url: String,
        userAgent: String,
        contentDisposition: String?,
        mimeType: String?
    ) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            return
        }
        try {
            val filename = URLUtil.guessFileName(url, contentDisposition, mimeType)
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setMimeType(mimeType)
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrEmpty()) {
                    addRequestHeader("Cookie", cookies)
                }
                addRequestHeader("User-Agent", userAgent)
                setTitle(filename)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, filename)
            }
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(this, R.string.download_started, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) Log.e(TAG, "Download failed: ${e.message}")
            openInCustomTab(url)
        }
    }

    private fun setupListeners() {
        btnRetry.setOnClickListener {
            mainFrameError = false
            servedOtdShell = false
            errorLayout.visibility = View.GONE
            webView.visibility = View.VISIBLE
            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
        }

        btnResetSession.setOnClickListener {
            clearSessionAndRelogin(R.string.session_cleared)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (customView != null) {
                    exitFullscreen()
                    return
                }
                if (servedOtdShell) {
                    // Try closing any open TweetDeck modal, lightbox, drawer, or column detail first
                    val dismissJs = """
                        (function() {
                            var modalClose = document.querySelector('.ovl:not([style*="display: none"]) .mdl-dismiss, .otd-modal-close');
                            if (modalClose) { modalClose.click(); return 'closed'; }
                            var openDrawer = document.querySelector('.is-open .js-hide-drawer, .drawer .js-hide-drawer');
                            if (openDrawer && openDrawer.offsetParent !== null) { openDrawer.click(); return 'closed'; }
                            var colBack = document.querySelector('.is-shifted-1 .js-column-back, .is-shifted-2 .js-column-back');
                            if (colBack && colBack.offsetParent !== null) { colBack.click(); return 'closed'; }
                            return 'none';
                        })();
                    """.trimIndent()
                    webView.evaluateJavascript(dismissJs) { result ->
                        if (result != "\"closed\"") {
                            navigateBackOrFinish()
                        }
                    }
                } else {
                    navigateBackOrFinish()
                }
            }
        })
    }

    private fun navigateBackOrFinish() {
        if (OtdUrlRouter.isProfileSettingsUrl(currentMainUrl)) {
            servedOtdShell = false
            webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
            return
        }
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            finish()
        }
    }

    private fun clearSessionAndRelogin(toastResId: Int) {
        servedOtdShell = false
        mainFrameError = false
        errorLayout.visibility = View.GONE
        webView.visibility = View.VISIBLE

        val cookieManager = CookieManager.getInstance()
        cookieManager.removeAllCookies {
            cookieManager.flush()
            WebStorage.getInstance().deleteAllData()
            webView.clearCache(true)
            Toast.makeText(this, toastResId, Toast.LENGTH_SHORT).show()
            webView.loadUrl(OtdUrlRouter.LOGIN_URL)
        }
    }

    private fun exitFullscreen() {
        if (customView == null) return
        fullscreenContainer.visibility = View.GONE
        fullscreenContainer.removeAllViews()
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        webView.visibility = View.VISIBLE
    }

    private fun extractSelectedUris(resultCode: Int, data: Intent?): Array<Uri>? {
        if (resultCode != RESULT_OK || data == null) return null
        val clipData = data.clipData
        if (clipData != null && clipData.itemCount > 0) {
            return Array(clipData.itemCount) { i -> clipData.getItemAt(i).uri }
        }
        val singleUri = data.data ?: return null
        return arrayOf(singleUri)
    }

    private fun showError() {
        webView.visibility = View.GONE
        errorLayout.visibility = View.VISIBLE
        Toast.makeText(this, R.string.error_loading, Toast.LENGTH_SHORT).show()
    }

    inner class OtdAndroidBridge {
        private fun isTrustedCaller(): Boolean =
            servedOtdShell && OtdUrlRouter.isTrustedBridgeOrigin(currentMainUrl)

        @JavascriptInterface
        fun reloadApp() {
            if (!isTrustedCaller()) return
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                servedOtdShell = false
                mainFrameError = false
                errorLayout.visibility = View.GONE
                webView.visibility = View.VISIBLE
                webView.loadUrl(OtdUrlRouter.TARGET_TWEETDECK_URL)
            }
        }

        @JavascriptInterface
        fun signOut() {
            if (!isTrustedCaller()) return
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    clearSessionAndRelogin(R.string.session_cleared)
                }
            }
        }

        @JavascriptInterface
        fun getAppInfoJson(): String {
            if (!isTrustedCaller()) return "{}"
            val pkgInfo = try {
                packageManager.getPackageInfo(packageName, 0)
            } catch (_: Exception) {
                null
            }
            val versionName = pkgInfo?.versionName ?: BuildConfig.VERSION_NAME
            val versionCode = if (pkgInfo != null) {
                androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pkgInfo)
            } else {
                BuildConfig.VERSION_CODE.toLong()
            }
            val buildType = if (BuildConfig.DEBUG) "Debug" else "Release"
            return org.json.JSONObject().apply {
                put("versionName", versionName)
                put("versionCode", versionCode)
                put("buildType", buildType)
                put("applicationId", BuildConfig.APPLICATION_ID)
            }.toString()
        }

        @JavascriptInterface
        fun onAuthExpired() {
            if (!isTrustedCaller()) return
            if (authExpiryHandled) return
            authExpiryHandled = true
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    clearSessionAndRelogin(R.string.session_expired)
                }
            }
        }
    }

    companion object {
        private const val TAG = "OldTweetDeck"
        private const val JS_BRIDGE_NAME = "OtdAndroidBridge"
        private const val BG_DARK_COLOR = 0xFF15202B.toInt()
    }
}

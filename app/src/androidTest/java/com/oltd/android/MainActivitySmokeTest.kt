package com.oltd.android

import android.view.View
import android.webkit.WebView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented smoke test verifying MainActivity launch, WebView initialization,
 * security settings, and activity lifecycle recreation.
 * Run on a connected Android device or emulator via: ./gradlew connectedDebugAndroidTest
 */
@RunWith(AndroidJUnit4::class)
class MainActivitySmokeTest {

    @Test
    fun mainActivity_launchesWithSecureWebViewAndSurvivesRecreation() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val webView = activity.findViewById<WebView>(R.id.webView)
                val errorLayout = activity.findViewById<View>(R.id.errorLayout)

                assertNotNull("WebView should be present", webView)
                assertEquals("WebView should be visible on launch", View.VISIBLE, webView.visibility)
                assertEquals("Error layout should be hidden on launch", View.GONE, errorLayout.visibility)
                assertTrue("JavaScript must be enabled", webView.settings.javaScriptEnabled)
                assertTrue("DOM storage must be enabled", webView.settings.domStorageEnabled)
            }

            // Verify activity survives configuration / lifecycle recreation without crashing
            scenario.recreate()
            scenario.onActivity { activity ->
                val webView = activity.findViewById<WebView>(R.id.webView)
                assertNotNull("WebView should remain present after recreate", webView)
            }
        }
    }
}

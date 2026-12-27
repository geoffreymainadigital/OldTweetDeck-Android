package com.oltd.android

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ColumnPersistenceAssetTest {

    private fun readAsset(name: String): String {
        val candidates = listOf(
            File("src/main/assets/$name"),
            File("app/src/main/assets/$name")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Asset $name not found in expected paths")
        return file.readText()
    }

    @Test
    fun interceptionInitializesFeedsAndColumnsAsEmptyObjects() {
        val js = readAsset("interception.js")
        assertTrue(js.contains("let feeds = {};"))
        assertTrue(js.contains("let columns = {};"))
        assertFalse(js.contains("let feeds;\n"))
        assertFalse(js.contains("let columns;\n"))
    }

    @Test
    fun interceptionHandlesMalformedAndLiteralUndefinedStorage() {
        val js = readAsset("interception.js")
        assertTrue(js.contains("""localStorage.OTDfeeds !== "undefined""""))
        assertTrue(js.contains("""localStorage.OTDcolumns !== "undefined""""))
        assertTrue(js.contains("""if(!columns || typeof columns !== "object")"""))
        assertTrue(js.contains("""if(!feeds || typeof feeds !== "object")"""))
    }

    @Test
    fun bundleSuppressesFocusOnlyForNonHomeDefaultColumns() {
        val js = readAsset("bundle.js")
        assertTrue(js.contains("P.addColumnToUI = function (t, r)"))
        assertTrue(js.contains("r || (0, l.default)(P.showColumn, n)"))
        assertTrue(js.contains("""P.addColumnToUI(i, "home" !== t);"""))
    }

    @Test
    fun aboutPageLinksPublicSourceCodeAndIssueTracker() {
        val js = readAsset("android-ui.js")
        assertFalse(js.contains("Private repository"))
        assertTrue(js.contains("https://github.com/geoffreymainadigital/OldTweetDeck-Android"))
        assertTrue(js.contains("github.com/geoffreymainadigital/OldTweetDeck-Android"))
        assertTrue(js.contains("https://github.com/geoffreymainadigital/OldTweetDeck-Android/issues"))
        assertTrue(js.contains("Report a Bug"))
        assertTrue(js.contains("Report issues or request improvements"))
    }
}

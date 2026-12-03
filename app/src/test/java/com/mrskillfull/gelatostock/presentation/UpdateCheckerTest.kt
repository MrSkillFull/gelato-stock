package com.mrskillfull.gelatostock.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UpdateCheckerTest {
    @Test
    fun parsesDottedAndMixedCaseApkName() {
        val release = parseReleaseJson(releaseJson("GelatoStock-v1.2.0.apk"))
        assertEquals("1.2.0", release.version)
        assertEquals("https://example.test/app.apk", release.apkUrl)
    }

    @Test
    fun parsesHyphenatedVersionApkName() {
        val release = parseReleaseJson(releaseJson("gelatostock-v1-2-0.apk"))
        assertEquals("https://example.test/app.apk", release.apkUrl)
    }

    @Test
    fun fallsBackToFirstApkAsset() {
        val release = parseReleaseJson(releaseJson("release-final.apk"))
        assertEquals("https://example.test/app.apk", release.apkUrl)
    }

    @Test
    fun failsWhenReleaseHasNoApk() {
        val error = assertThrows(IllegalStateException::class.java) {
            parseReleaseJson(releaseJson("release.zip"))
        }
        assertEquals("APK não encontrado nos assets da release.", error.message)
    }

    @Test
    fun comparesVersionsAndAcceptsPrefixAndSeparators() {
        assertEquals(1, compareVersions("1.2.0", "1.1.0"))
        assertEquals(0, compareVersions("v1.2.0", "1.2.0"))
        assertEquals(0, compareVersions("1-2-0", "1.2.0"))
    }

    private fun releaseJson(assetName: String) = """
        {
          "tag_name": "v1.2.0",
          "body": "Release notes",
          "assets": [{
            "name": "$assetName",
            "browser_download_url": "https://example.test/app.apk"
          }]
        }
    """.trimIndent()
}

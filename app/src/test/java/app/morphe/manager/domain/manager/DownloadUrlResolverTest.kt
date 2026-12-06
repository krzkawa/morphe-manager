/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-manager
 */

package app.morphe.manager.domain.manager

import java.net.URLEncoder
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DownloadUrlResolverTest {
    @Test
    fun `a redirect chain ending at a version-less search is searched with the version pinned`() {
        assertEquals(
            webSearchUrl("com.spotify.music", "20.01.14"),
            finalUrl(
                "https://www.google.com/search?q=%22com.spotify.music%22+nodpi",
                "com.spotify.music",
                "20.01.14"
            )
        )
    }

    @Test
    fun `the manager's search pins the version and the mirrors`() {
        assertEquals(
            "https://google.com/search?q=${URLEncoder.encode(
                "\"com.spotify.music\" \"20.01.14\" nodpi " +
                    "(site:apkmirror.com OR site:uptodown.com OR site:apkpure.com OR site:apkcube.com OR site:apkcombo.com)",
                "UTF-8"
            )}&udm=14",
            webSearchUrl("com.spotify.music", "20.01.14")
        )
    }

    @Test
    fun `the manager's search without a version searches the same mirrors`() {
        val url = webSearchUrl("com.spotify.music", null)
        assertTrue(url.contains("%22com.spotify.music%22"))
        assertTrue(url.contains("nodpi"))
        assertTrue(url.contains("site%3Aapkmirror.com"))
        assertTrue(url.endsWith("&udm=14"))
    }

    @Test
    fun `a page that already names the build is passed through`() {
        val apkmirror =
            "https://www.apkmirror.com/apk/spotify/spotify/spotify-10-1-0-675787-release/spotify-10-1-0-675787-android-apk-download/"
        assertEquals(apkmirror, finalUrl(apkmirror, "com.spotify.music", "20.01.14"))
        val uptodown = "https://boost.en.uptodown.com/android/download/123-x"
        assertEquals(uptodown, finalUrl(uptodown, "com.spotify.music", "20.01.14"))
    }

    @Test
    fun `an Uptodown page that lost its build is searched with the version pinned`() {
        assertEquals(
            webSearchUrl("com.spotify.music", "20.01.14"),
            finalUrl("https://boost.en.uptodown.com/android/download/123", "com.spotify.music", "20.01.14")
        )
    }

    @Test
    fun `a destination that is not a URL is passed through`() {
        val url = "not a url"
        assertEquals(url, finalUrl(url, "com.spotify.music", "20.01.14"))
    }
}
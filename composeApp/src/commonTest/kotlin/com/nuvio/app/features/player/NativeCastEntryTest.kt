package com.nuvio.app.features.player
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
class NativeCastEntryTest {
    @Test fun directVideoTypes() {
        assertEquals("video/mp4", nativeCastMime("https://example.org/sample.mp4", false, false, false))
        assertEquals("application/x-mpegURL", nativeCastMime("http://192.168.1.20/demo.m3u8", false, false, false))
    }
    @Test fun unsupportedOrPrivateSources() {
        for (url in listOf("file:///sample.mp4","http://127.0.0.1/demo.mp4","https://user:secret@example.org/demo.mp4","https://example.org/demo.mp4?token=secret","https://example.org/demo.mkv"))
            assertNull(nativeCastMime(url,false,false,false))
        assertNull(nativeCastMime("https://example.org/demo.mp4",true,false,false))
        assertNull(nativeCastMime("https://example.org/demo.mp4",false,true,false))
        assertNull(nativeCastMime("https://example.org/demo.mp4",false,false,true))
    }
}

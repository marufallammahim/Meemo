package com.marufallammahim.meemo.actions.media

import android.media.AudioManager
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaActionExecutorsTest {
    @Test
    fun `resolves stream names independently of the device locale`() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))

            assertEquals(AudioManager.STREAM_RING, resolveAudioStream("ring"))
            assertEquals(AudioManager.STREAM_ALARM, resolveAudioStream("alarm"))
            assertEquals(AudioManager.STREAM_MUSIC, resolveAudioStream("music"))
        } finally {
            Locale.setDefault(originalLocale)
        }
    }

    @Test
    fun `formats action names independently of the device locale`() {
        val originalLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))

            assertEquals("previous", formatMediaActionName("PREVIOUS"))
            assertEquals("mute", formatMediaActionName("MUTE"))
        } finally {
            Locale.setDefault(originalLocale)
        }
    }
}

package com.marufallammahim.meemo.core.error

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeemoErrorRecoveryActionTest {

    @Test
    fun `shows only recovery actions handled by the assistant screen`() {
        assertTrue(MeemoError.BrowserNotFound.hasSupportedRecoveryAction())
        assertTrue(MeemoError.TtsUnavailable("Bengali").hasSupportedRecoveryAction())
        assertTrue(
            MeemoError.PermissionDenied(
                permissionName = "android.permission.RECORD_AUDIO",
                rationaleEn = "Microphone permission is required.",
                rationaleBn = "মাইক্রোফোনের অনুমতি প্রয়োজন।"
            ).hasSupportedRecoveryAction()
        )

        assertFalse(
            MeemoError.PermissionDenied(
                permissionName = "android.permission.CAMERA",
                rationaleEn = "Camera permission is required.",
                rationaleBn = "ক্যামেরার অনুমতি প্রয়োজন।"
            ).hasSupportedRecoveryAction()
        )
        assertFalse(MeemoError.SpeechUnavailable("Network error").hasSupportedRecoveryAction())
        assertFalse(MeemoError.InternalFailure("test").hasSupportedRecoveryAction())
        assertFalse(MeemoError.UnrecognizedCommand("unknown").hasSupportedRecoveryAction())
        assertFalse(MeemoError.AiProviderFailure("offline").hasSupportedRecoveryAction())
    }

    @Test
    fun `routes missing TTS voices to text to speech settings`() {
        assertEquals(
            RecoveryActionType.OPEN_TTS_SETTINGS,
            MeemoError.TtsUnavailable("Bengali").recoveryAction
        )
    }
}

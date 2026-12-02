package com.marufallammahim.meemo.voice

/**
 * Limits automatic speech-language switching to the two languages supported by Meemo's
 * bilingual mode and only requests the platform feature on Android 14 and newer.
 */
internal object RecognitionLanguageSwitchPolicy {
    private const val MINIMUM_API_LEVEL = 34
    private const val ENGLISH_LANGUAGE_TAG = "en-US"
    private const val BENGALI_LANGUAGE_TAG = "bn-BD"

    fun allowedLanguages(enabled: Boolean, sdkInt: Int): List<String> =
        if (enabled && sdkInt >= MINIMUM_API_LEVEL) {
            listOf(ENGLISH_LANGUAGE_TAG, BENGALI_LANGUAGE_TAG)
        } else {
            emptyList()
        }
}

package com.marufallammahim.meemo.apps

import android.content.Context
import com.marufallammahim.meemo.domain.model.InstalledAppInfo
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.Normalizer
import java.util.Locale

class PackageResolverTest {

    private val resolver = PackageResolver(mockk<Context>(relaxed = true))

    @Test
    fun `matches app names consistently under Turkish default locale`() {
        val previousLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            val apps = listOf(
                InstalledAppInfo("com.example.istanbul", "Istanbul")
            )

            val result = resolver.resolveAppByName("istanbul", apps)

            assertEquals(
                AppResolutionResult.ExactOrSingleMatch(apps.single()),
                result
            )
        } finally {
            Locale.setDefault(previousLocale)
        }
    }

    @Test
    fun `matches app label tokens separated by repeated whitespace and punctuation`() {
        val app = InstalledAppInfo("com.example.music", "My   Music_Player")
        val result = resolver.resolveAppByName("music", listOf(app))

        assertEquals(AppResolutionResult.ExactOrSingleMatch(app), result)
    }

    @Test
    fun `matches an incomplete word token without requiring a label prefix`() {
        val app = InstalledAppInfo("com.google.android.apps.photos", "Google Photos")

        val result = resolver.resolveAppByName("pho", listOf(app))

        assertEquals(AppResolutionResult.ExactOrSingleMatch(app), result)
    }

    @Test
    fun `returns ambiguous candidates for a shared token prefix`() {
        val apps = listOf(
            InstalledAppInfo("com.google.android.apps.photos", "Google Photos"),
            InstalledAppInfo("com.example.photoeditor", "Photo Editor")
        )

        val result = resolver.resolveAppByName("pho", apps)

        assertEquals(AppResolutionResult.AmbiguousMatches(apps), result)
    }

    @Test
    fun `does not expand a one character query across word tokens`() {
        val app = InstalledAppInfo("com.google.android.apps.maps", "Google Maps")

        val result = resolver.resolveAppByName("m", listOf(app))

        assertEquals(AppResolutionResult.NotFound, result)
    }

    @Test
    fun `matches canonically equivalent Bengali app labels and queries`() {
        val composedLabel = "মিমো"
        val decomposedText = Normalizer.normalize(composedLabel, Normalizer.Form.NFD)
        val composedApp = InstalledAppInfo("com.example.meemo", composedLabel)
        val decomposedApp = InstalledAppInfo("com.example.meemo.decomposed", decomposedText)

        assertEquals(
            AppResolutionResult.ExactOrSingleMatch(composedApp),
            resolver.resolveAppByName(decomposedText, listOf(composedApp))
        )
        assertEquals(
            AppResolutionResult.ExactOrSingleMatch(decomposedApp),
            resolver.resolveAppByName(composedLabel, listOf(decomposedApp))
        )
    }
}

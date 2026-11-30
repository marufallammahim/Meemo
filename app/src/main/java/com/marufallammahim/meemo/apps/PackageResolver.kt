package com.marufallammahim.meemo.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.marufallammahim.meemo.domain.model.InstalledAppInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AppResolutionResult {
    data class ExactOrSingleMatch(val app: InstalledAppInfo) : AppResolutionResult
    data class AmbiguousMatches(val candidates: List<InstalledAppInfo>) : AppResolutionResult
    data object NotFound : AppResolutionResult
}

/**
 * Dynamically discovers installed launchable applications via PackageManager
 * and ranks candidates using exact, prefix, and token matching.
 * Never hardcodes Chrome, YouTube, or WhatsApp as the only choices.
 */
@Singleton
class PackageResolver @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getLaunchableApps(): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(mainIntent, 0)
        }

        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isEmpty()) return@mapNotNull null
                InstalledAppInfo(
                    packageName = pkg,
                    appLabel = label,
                    isBrowser = false,
                    isLaunchable = true
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appLabel.lowercase(Locale.ROOT) }
    }

    fun resolveAppByName(
        query: String,
        installedApps: List<InstalledAppInfo> = getLaunchableApps()
    ): AppResolutionResult {
        val cleanQuery = normalizeForMatching(query)
        if (cleanQuery.isEmpty() || installedApps.isEmpty()) {
            return AppResolutionResult.NotFound
        }

        // 1. Exact label or package match
        val exactMatches = installedApps.filter {
            normalizeForMatching(it.appLabel) == cleanQuery ||
                normalizeForMatching(it.packageName) == cleanQuery
        }
        if (exactMatches.size == 1) {
            return AppResolutionResult.ExactOrSingleMatch(exactMatches.first())
        }
        if (exactMatches.size > 1) {
            return AppResolutionResult.AmbiguousMatches(exactMatches)
        }

        // 2. Prefix match on the label or a word-token prefix.
        val prefixMatches = installedApps.filter { app ->
            val labelLower = normalizeForMatching(app.appLabel)
            val matchesLabelPrefix = labelLower.startsWith(cleanQuery)
            val matchesTokenPrefix = cleanQuery.length >= MIN_TOKEN_PREFIX_LENGTH &&
                labelLower.split(tokenSeparator).any { token -> token.startsWith(cleanQuery) }
            matchesLabelPrefix || matchesTokenPrefix
        }
        if (prefixMatches.size == 1) {
            return AppResolutionResult.ExactOrSingleMatch(prefixMatches.first())
        }
        if (prefixMatches.size > 1) {
            return AppResolutionResult.AmbiguousMatches(prefixMatches.take(MAX_AMBIGUOUS_CANDIDATES))
        }

        // 3. Substring match (minimum 3 characters to avoid noisy single-letter matches)
        if (cleanQuery.length >= MIN_SUBSTRING_LENGTH) {
            val substringMatches = installedApps.filter { app ->
                normalizeForMatching(app.appLabel).contains(cleanQuery)
            }
            if (substringMatches.size == 1) {
                return AppResolutionResult.ExactOrSingleMatch(substringMatches.first())
            }
            if (substringMatches.size > 1) {
                return AppResolutionResult.AmbiguousMatches(substringMatches.take(MAX_AMBIGUOUS_CANDIDATES))
            }
        }

        return AppResolutionResult.NotFound
    }

    private companion object {
        const val MIN_TOKEN_PREFIX_LENGTH = 2
        const val MIN_SUBSTRING_LENGTH = 3
        const val MAX_AMBIGUOUS_CANDIDATES = 6
        val tokenSeparator = Regex("[\\s_-]+")

        fun normalizeForMatching(value: String): String =
            Normalizer.normalize(value.trim(), Normalizer.Form.NFC).lowercase(Locale.ROOT)
    }
}

package com.base.repository.usage

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.base.model.domain.model.AppCategory

/**
 * App categorization via [PackageManager]: first trust `ApplicationInfo.category` (set by
 * developers), then fall back to a hand-curated map of ~40 popular apps. Launchers and system
 * UI are excluded from all metrics. Android 11+ package visibility is handled by the
 * `<queries>` block in the app manifest.
 */
object AppCategories {

    private val knownApps: Map<String, AppCategory> = mapOf(
        // SOCIAL
        "com.instagram.android" to AppCategory.SOCIAL,
        "com.twitter.android" to AppCategory.SOCIAL,
        "com.zhiliaoapp.musically" to AppCategory.SOCIAL,  // TikTok
        "com.ss.android.ugc.trill" to AppCategory.SOCIAL,  // TikTok (some regions)
        "com.snapchat.android" to AppCategory.SOCIAL,
        "com.reddit.frontpage" to AppCategory.SOCIAL,
        "com.facebook.katana" to AppCategory.SOCIAL,
        "com.pinterest" to AppCategory.SOCIAL,
        "com.linkedin.android" to AppCategory.SOCIAL,
        "com.tumblr" to AppCategory.SOCIAL,
        "com.bereal.ft" to AppCategory.SOCIAL,
        // VIDEO
        "com.google.android.youtube" to AppCategory.VIDEO,
        "com.netflix.mediaclient" to AppCategory.VIDEO,
        "com.amazon.avod.thirdpartyclient" to AppCategory.VIDEO,  // Prime Video
        "com.disney.disneyplus" to AppCategory.VIDEO,
        "tv.twitch.android.app" to AppCategory.VIDEO,
        "com.hulu.plus" to AppCategory.VIDEO,
        "com.hbo.hbonow" to AppCategory.VIDEO,
        "com.google.android.videos" to AppCategory.VIDEO,
        // MESSAGING
        "com.whatsapp" to AppCategory.MESSAGING,
        "org.telegram.messenger" to AppCategory.MESSAGING,
        "org.thoughtcrime.securesms" to AppCategory.MESSAGING,  // Signal
        "com.facebook.orca" to AppCategory.MESSAGING,  // Messenger
        "com.discord" to AppCategory.MESSAGING,
        "com.google.android.apps.messaging" to AppCategory.MESSAGING,
        "com.microsoft.teams" to AppCategory.MESSAGING,
        "com.Slack" to AppCategory.MESSAGING,
        "jp.naver.line.android" to AppCategory.MESSAGING,
        "com.viber.voip" to AppCategory.MESSAGING,
        // NEWS
        "com.google.android.apps.magazines" to AppCategory.NEWS,  // Google News
        "flipboard.app" to AppCategory.NEWS,
        "com.nytimes.android" to AppCategory.NEWS,
        "com.guardian" to AppCategory.NEWS,
        "bbc.mobile.news.ww" to AppCategory.NEWS,
        "com.cnn.mobile.android.phone" to AppCategory.NEWS,
        // GAMES
        "com.supercell.clashofclans" to AppCategory.GAMES,
        "com.king.candycrushsaga" to AppCategory.GAMES,
        "com.roblox.client" to AppCategory.GAMES,
        "com.mojang.minecraftpe" to AppCategory.GAMES,
        "com.nianticlabs.pokemongo" to AppCategory.GAMES,
        // PRODUCTIVITY
        "com.google.android.gm" to AppCategory.PRODUCTIVITY,  // Gmail
        "com.microsoft.office.outlook" to AppCategory.PRODUCTIVITY,
        "com.google.android.calendar" to AppCategory.PRODUCTIVITY,
        "com.google.android.apps.docs" to AppCategory.PRODUCTIVITY,
        "com.notion.id" to AppCategory.PRODUCTIVITY,
        "com.todoist" to AppCategory.PRODUCTIVITY,
        "com.android.chrome" to AppCategory.OTHER,
        "org.mozilla.firefox" to AppCategory.OTHER,
        "com.spotify.music" to AppCategory.OTHER,
        "com.audible.application" to AppCategory.OTHER,
        "com.google.android.apps.maps" to AppCategory.OTHER,
    )

    private val excludedPrefixes = listOf(
        "com.android.systemui",
        "com.android.settings",
        "com.google.android.apps.nexuslauncher",
        "com.google.android.setupwizard",
        "com.android.launcher",
        "com.samsung.android.app.launcher",
        "com.miui.home",
        "com.sec.android.app.launcher",
        "com.base.app",  // don't count ourselves
    )

    fun isExcluded(context: Context, packageName: String): Boolean {
        if (excludedPrefixes.any { packageName.startsWith(it) }) return true
        return isLauncher(context, packageName)
    }

    private var launcherPackages: Set<String>? = null

    private fun isLauncher(context: Context, packageName: String): Boolean {
        val launchers = launcherPackages ?: run {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .map { it.activityInfo.packageName }
                .toSet()
            launcherPackages = resolved
            resolved
        }
        return packageName in launchers
    }

    fun categoryOf(context: Context, packageName: String): AppCategory {
        knownApps[packageName]?.let { return it }
        return try {
            val info = context.packageManager.getApplicationInfo(packageName, 0)
            when (info.category) {
                ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_VIDEO -> AppCategory.VIDEO
                ApplicationInfo.CATEGORY_NEWS -> AppCategory.NEWS
                ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
                else -> AppCategory.OTHER
            }
        } catch (e: PackageManager.NameNotFoundException) {
            AppCategory.OTHER
        }
    }

    fun labelOf(context: Context, packageName: String): String {
        return try {
            val info = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(info).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            // Uninstalled since the event was recorded — use the last path segment.
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}

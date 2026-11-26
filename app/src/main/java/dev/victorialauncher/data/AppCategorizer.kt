// SPDX-License-Identifier: GPL-3.0-or-later
package dev.victorialauncher.data

import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Logical categories used to automatically organize installed apps and declutter the launcher.
 */
enum class AppCategory(
    val displayName: String,
    val icon: ImageVector,
    val sortOrder: Int,
) {
    COMMUNICATION("Communication", Icons.Rounded.Chat, 0),
    SOCIAL("Social", Icons.Rounded.Groups, 1),
    MEDIA("Media", Icons.Rounded.PlayCircle, 2),
    TOOLS("Tools", Icons.Rounded.Build, 3),
    PRODUCTIVITY("Productivity", Icons.Rounded.Work, 4),
    PHOTOGRAPHY("Photography", Icons.Rounded.CameraAlt, 5),
    GAMES("Games", Icons.Rounded.SportsEsports, 6),
    FINANCE("Finance", Icons.Rounded.AccountBalance, 7),
    SHOPPING("Shopping", Icons.Rounded.ShoppingBag, 8),
    NAVIGATION("Travel & Maps", Icons.Rounded.Explore, 9),
    HEALTH("Health", Icons.Rounded.Favorite, 10),
    NEWS("News & Reading", Icons.Rounded.Newspaper, 11),
    OTHER("Other", Icons.Rounded.Apps, 12);

    companion object {
        fun fromNameOrNull(name: String?): AppCategory? =
            name?.let { runCatching { valueOf(it) }.getOrNull() }
    }
}

/**
 * Classifies apps using Android's system ApplicationInfo.category combined with package and label
 * heuristics for broad accuracy across OEMs and third-party apps.
 */
object AppCategorizer {

    fun classify(
        packageName: String,
        label: String,
        systemCategory: Int = ApplicationInfo.CATEGORY_UNDEFINED,
    ): AppCategory {
        val pkg = packageName.lowercase()
        val name = label.lowercase()

        // Communication (messaging, phone, mail)
        if (pkg.containsAny(
                "whatsapp", "telegram", "signal", "messenger", "viber", "discord", "slack",
                "teams", "dialer", "telecom", "contacts", "messaging", "mms", "sms", "gmail",
                "mail", "outlook", "protonmail", "skype", "zoom", "meet", "line.android",
                "wechat", "kakaotalk", "imo.", "phone",
            ) || name.containsAny("phone", "messages", "contacts", "mail", "whatsapp", "telegram", "discord")
        ) {
            return AppCategory.COMMUNICATION
        }

        // Social
        if (pkg.containsAny(
                "instagram", "facebook", "twitter", "x.android", "reddit", "tiktok", "musically",
                "snapchat", "linkedin", "pinterest", "threads", "bluesky", "bsky", "mastodon",
                "tumblr", "quora", "bumble", "tinder", "hinge", "bereal",
            )
        ) {
            return AppCategory.SOCIAL
        }

        // Photography & Gallery
        if (pkg.containsAny(
                "camera", "gallery", "photos", "snapseed", "lightroom", "vsco", "photoshop",
                "pixlr", "canva", "picsart", "gcam", "opencamera",
            ) || name.containsAny("camera", "gallery", "photos")
        ) {
            return AppCategory.PHOTOGRAPHY
        }

        // Media (audio, video, streaming)
        if (pkg.containsAny(
                "spotify", "youtube", "netflix", "primevideo", "disney", "hulu", "twitch",
                "soundcloud", "music", "vlc", "mxtech", "plex", "jellyfin", "podcast", "audible",
                "deezer", "tidal", "pandora", "shazam", "bandcamp", "vimeo", "crunchyroll",
                "hotstar", "jiosaavn", "gaana", "wynk", "radio", "player", "video", "audio",
            )
        ) {
            return AppCategory.MEDIA
        }

        // Games
        if (pkg.containsAny(
                "supercell", "mojang", "minecraft", "roblox", "pubg", "garena", "epicgames",
                "activision", "ea.gp", "gameloft", "zynga", "king.candy", "niantic", "mihoyo",
                "hoyoverse", "riotgames", "chess", "lichess", "sudoku", "solitaire", "game",
            )
        ) {
            return AppCategory.GAMES
        }

        // Finance
        if (pkg.containsAny(
                "bank", "pay", "wallet", "venmo", "cashapp", "paypal", "stripe", "wise",
                "revolut", "chase", "citi", "hsbc", "barclays", "phonepe", "paytm", "gpay",
                "robinhood", "coinbase", "binance", "splitwise", "ynab", "mint", "credit",
                "finance", "invest", "trading", "stock",
            )
        ) {
            return AppCategory.FINANCE
        }

        // Shopping
        if (pkg.containsAny(
                "amazon", "ebay", "flipkart", "myntra", "walmart", "target", "etsy", "shopify",
                "shein", "aliexpress", "temu", "ikea", "instacart", "doordash", "ubereats",
                "zomato", "swiggy", "grubhub", "blinkit", "zepto", "shop", "store", "market",
            )
        ) {
            return AppCategory.SHOPPING
        }

        // Travel & Navigation
        if (pkg.containsAny(
                "maps", "waze", "uber", "lyft", "ola", "grab", "airbnb", "booking", "expedia",
                "tripadvisor", "flight", "airline", "transit", "moovit", "citymapper", "komoot",
                "alltrails", "osmand", "navigation", "gps", "weather",
            )
        ) {
            return AppCategory.NAVIGATION
        }

        // Health & Fitness
        if (pkg.containsAny(
                "fitness", "health", "strava", "garmin", "fitbit", "myfitnesspal", "nike",
                "adidas", "peloton", "calm", "headspace", "sleep", "meditation", "workout",
                "step", "pedometer", "flo.", "clue",
            )
        ) {
            return AppCategory.HEALTH
        }

        // News & Reading
        if (pkg.containsAny(
                "kindle", "audible", "books", "reader", "news", "nytimes", "bbc", "guardian",
                "medium", "substack", "pocket", "feedly", "inoreader", "wikipedia", "goodreads",
                "wattpad", "webtoon", "comic", "manga", "pdf",
            )
        ) {
            return AppCategory.NEWS
        }

        // Productivity & Browsers
        if (pkg.containsAny(
                "docs", "sheets", "slides", "drive", "dropbox", "onedrive", "notion", "obsidian",
                "evernote", "todoist", "ticktick", "trello", "asana", "jira", "calendar", "notes",
                "keep", "office", "word", "excel", "powerpoint", "onenote", "acrobat", "chrome",
                "firefox", "brave", "opera", "vivaldi", "edge", "browser", "duckduckgo", "translate",
                "github", "termux", "code", "anki", "duolingo",
            ) || name.containsAny("calendar", "notes", "drive", "docs", "chrome", "browser")
        ) {
            return AppCategory.PRODUCTIVITY
        }

        // Tools & Utilities
        if (pkg.containsAny(
                "calculator", "clock", "deskclock", "alarm", "timer", "settings", "files",
                "filemanager", "explorer", "compass", "flashlight", "torch", "recorder",
                "authenticator", "bitwarden", "keepass", "1password", "vpn", "wireguard",
                "tailscale", "adb", "launcher", "keyboard", "inputmethod", "scanner", "qr",
                "wellbeing", "backup", "cleaner", "battery", "wifi", "bluetooth", "print",
                "vending", "play", "download", "documentsui",
            ) || name.containsAny("calculator", "clock", "settings", "files", "recorder", "compass")
        ) {
            return AppCategory.TOOLS
        }

        // Fall back to Android's declared ApplicationInfo.category (API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return when (systemCategory) {
                ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO -> AppCategory.MEDIA
                ApplicationInfo.CATEGORY_IMAGE -> AppCategory.PHOTOGRAPHY
                ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_NEWS -> AppCategory.NEWS
                ApplicationInfo.CATEGORY_MAPS -> AppCategory.NAVIGATION
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_ACCESSIBILITY -> AppCategory.TOOLS
                else -> AppCategory.OTHER
            }
        }

        return AppCategory.OTHER
    }

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { this.contains(it) }
}

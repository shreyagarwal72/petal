package com.petal.browser.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.petal.browser.R

/**
 * Registry of user-customizable toolbar button actions for the Petal Merge Bar.
 *
 * Each action defines its stable persistence ID, user-facing label, primary icon,
 * and capability flags (badges, long-press, availability).
 */
enum class BarAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val isAvailable: Boolean = true,
    val supportsBadge: Boolean = false,
    val supportsLongPress: Boolean = false
) {
    TABS(
        id = "TABS",
        label = "Tabs",
        icon = Icons.Filled.FilterNone,
        isAvailable = true,
        supportsBadge = true,
        supportsLongPress = true
    ),
    NEW_TAB(
        id = "NEW_TAB",
        label = "New tab",
        icon = Icons.Filled.Add,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    HOME(
        id = "HOME",
        label = "Home",
        icon = Icons.Filled.Home,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    SEARCH(
        id = "SEARCH",
        label = "Search",
        icon = Icons.Filled.Search,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    BACK(
        id = "BACK",
        label = "Back",
        icon = Icons.Filled.ArrowBack,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = true
    ),
    FORWARD(
        id = "FORWARD",
        label = "Forward",
        icon = Icons.Filled.ArrowForward,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    RELOAD(
        id = "RELOAD",
        label = "Reload",
        icon = Icons.Filled.Refresh,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = true
    ),
    SHARE(
        id = "SHARE",
        label = "Share",
        icon = Icons.Filled.Share,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    BOOKMARK(
        id = "BOOKMARK",
        label = "Bookmark",
        icon = Icons.Filled.BookmarkBorder,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = true
    ),
    AI(
        id = "AI",
        label = "Petal AI",
        icon = Icons.Filled.AutoAwesome,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    AI_RESEARCH(
        id = "AI_RESEARCH",
        label = "AI Research",
        icon = Icons.Filled.AutoAwesome,
        isAvailable = false, // Legacy alias migrated to AI in fromId(); hidden from picker to prevent duplicate selection.
        supportsBadge = false,
        supportsLongPress = false
    ),
    READER(
        id = "READER",
        label = "Reader View",
        icon = Icons.Filled.MenuBook,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    DOWNLOADS(
        id = "DOWNLOADS",
        label = "Downloads",
        icon = Icons.Filled.Download,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    FIND_IN_PAGE(
        id = "FIND_IN_PAGE",
        label = "Find in page",
        icon = Icons.Filled.FindInPage,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    HISTORY(
        id = "HISTORY",
        label = "History",
        icon = Icons.Filled.History,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = false
    ),
    MENU(
        id = "MENU",
        label = "Menu",
        icon = Icons.Filled.MoreVert,
        isAvailable = true,
        supportsBadge = false,
        supportsLongPress = true
    );

    // Localized label; the English [label] above is only the fallback for non-Compose callers.
    @get:androidx.annotation.StringRes
    val labelRes: Int
        get() = when (this) {
            AI -> R.string.bar_ai
            TABS -> R.string.bar_tabs
            NEW_TAB -> R.string.bar_new_tab
            HOME -> R.string.bar_home
            SEARCH -> R.string.bar_search
            BACK -> R.string.bar_back
            FORWARD -> R.string.bar_forward
            RELOAD -> R.string.bar_reload
            SHARE -> R.string.bar_share
            BOOKMARK -> R.string.bar_bookmark
            AI_RESEARCH -> R.string.bar_ai_research
            READER -> R.string.bar_reader_view
            DOWNLOADS -> R.string.bar_downloads
            FIND_IN_PAGE -> R.string.bar_find_in_page
            HISTORY -> R.string.bar_history
            MENU -> R.string.bar_menu
        }

    companion object {
        fun fromId(rawId: String?): BarAction? {
            if (rawId.isNullOrBlank()) return null
            val clean = rawId.trim().uppercase()
            if (clean == "AI_RESEARCH") return AI
            return entries.firstOrNull { it.id.equals(clean, ignoreCase = true) }
        }

        // Parses a comma-separated ID string into a list of [BarAction]. Drops unknown IDs, duplicate items (keeps first), and filters by [isAvailable].
        fun parseActionList(csv: String?): List<BarAction> {
            if (csv.isNullOrBlank()) return emptyList()
            val seen = mutableSetOf<BarAction>()
            val result = mutableListOf<BarAction>()
            for (token in csv.split(",")) {
                val action = fromId(token)
                if (action != null && action.isAvailable && seen.add(action)) {
                    result.add(action)
                }
            }
            return result
        }

        // Serializes a list of [BarAction] into a comma-separated string.
        fun serializeActionList(actions: List<BarAction>): String {
            return actions.joinToString(",") { it.id }
        }
    }
}

@Composable
fun BarAction.localizedLabel(): String = stringResource(labelRes)

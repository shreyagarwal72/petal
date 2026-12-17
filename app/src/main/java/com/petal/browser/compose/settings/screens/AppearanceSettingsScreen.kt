package com.petal.browser.compose.settings.screens

import com.petal.browser.ui.components.PetalSpring

import com.petal.browser.ui.theme.ExpressiveButtonShape
import com.petal.browser.ui.icons.imagetoolbox.AutoAwesome
import com.petal.browser.ui.icons.imagetoolbox.HyperOS
import com.petal.browser.ui.icons.imagetoolbox.ImageToolboxIcons
import com.petal.browser.ui.icons.imagetoolbox.ToggleOn
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import com.petal.browser.ui.containment.PetalSettingsSection
import com.petal.browser.ui.containment.liquidGlassChrome
import com.petal.browser.ui.theme.layout.UiExperience
import com.petal.browser.ui.theme.layout.PetalLayoutState
import com.petal.browser.ui.theme.layout.PetalLayoutSettings
import com.petal.browser.ui.theme.layout.PetalSwitchType
import com.petal.browser.ui.theme.layout.PetalSliderType
import com.petal.browser.ui.theme.layout.PetalShapeType
import com.petal.browser.ui.theme.layout.PetalContainmentShapeChoice
import com.petal.browser.ui.theme.layout.PetalBadgeShape
import com.petal.browser.ui.theme.layout.rememberPetalLayoutSettings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.preference.PreferenceManager
import androidx.appcompat.app.AppCompatDelegate
import com.petal.browser.unit.PetalAndroidUtils
import com.petal.browser.unit.PetalLanguages
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import com.petal.browser.ui.theme.trackRevealOrigin
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import com.petal.browser.ui.kit.Card
import com.petal.browser.ui.kit.TextField
import com.petal.browser.ui.kit.IconButton
import com.petal.browser.ui.kit.TextButton
import com.petal.browser.ui.kit.FilledTonalButton
import com.petal.browser.ui.kit.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.petal.browser.compose.settings.viewmodel.AppearanceSettingsViewModel
import com.petal.browser.ui.components.*
import com.petal.browser.ui.theme.*
import com.petal.browser.unit.PetalHighRefreshRateManager
import com.petal.browser.widget.PetalSearchWidgetProvider
import androidx.compose.ui.res.stringResource
import com.petal.browser.R
import androidx.compose.runtime.saveable.rememberSaveable
import com.petal.browser.ui.theme.ThemeReveal
import androidx.compose.ui.graphics.vector.ImageVector
import com.petal.browser.ui.glass.LocalPetalGlassWallpaper
import com.petal.browser.ui.glass.rememberPetalGlassWallpaper

/**
 * The pages behind the Appearance hub, grouped as they are listed on it. Each one is a real sub-page
 * ([com.petal.browser.predictive.PetalSubPageHost]) with its own predictive back gesture.
 */
enum class AppearanceSubPage(val group: String, val title: String, val subtitle: String, val icon: ImageVector) {
    THEME_COLORS("Look", "Color & theme", "Mode, palettes, Material You & AMOLED", Icons.Rounded.Palette),
    TYPOGRAPHY("Look", "Typography", "Fonts, variable axes & accents", Icons.Rounded.FontDownload),
    SHAPES("Look", "Shapes", "Corners, containment, buttons & icons", Icons.Rounded.Category),
    GLASS_BLUR("Look", "Glass & blur", "Liquid Glass and background blur", Icons.Rounded.BlurOn),
    TOOLBARS("Interface", "Toolbars & tabs", "Tab bar, header & selection toolbar", Icons.Rounded.SpaceBar),
    CONTROLS("Interface", "Controls", "Switches, sliders, scrolling & refresh", Icons.Rounded.Tune),
    MOTION_PERFORMANCE("Interface", "Motion & performance", "Refresh rate, motion blur & ambient shapes", Icons.Rounded.Speed),
    WIDGETS("App", "Home screen widgets", "Customize each Petal widget", Icons.Rounded.Widgets),
    LANGUAGE("App", "App language", "Display language and website language", Icons.Rounded.Translate);

    companion object {
        // True for ids that live on the nested Custom colors page (reached through Color & theme).
        fun isAdvancedColorsId(id: String?): Boolean {
            val k = id?.trim()?.lowercase().orEmpty()
            return k.contains("advanced_color") || k.contains("mix") || k.contains("custom_palette")
        }

        /** Maps a settings-search / featured-carousel highlight id to the page that holds it. */
        fun forHighlightId(id: String?): AppearanceSubPage? {
            val k = id?.trim()?.lowercase().orEmpty()
            if (k.isEmpty()) return null
            fun has(vararg parts: String) = parts.any { k.contains(it) }
            return when {
                isAdvancedColorsId(k) -> THEME_COLORS
                has("motion", "refresh_rate", "appearance_refresh", "morph", "expressive_shapes") &&
                    !has("pull") -> MOTION_PERFORMANCE
                has("glass", "blur") -> GLASS_BLUR
                has("layout_controls", "switch", "slider_type", "fling", "pull") -> CONTROLS
                has("containment", "button_shape", "shape", "corner") -> SHAPES
                has("layout", "tab_bar", "selection_toolbar", "header") -> TOOLBARS
                has("font", "typograph") -> TYPOGRAPHY
                has("widget") -> WIDGETS
                has("language") -> LANGUAGE
                has("theme", "amoled", "color", "palette") -> THEME_COLORS
                else -> null
            }
        }
    }
}

@Composable
fun AppearanceSettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    targetHighlightItemId: String? = null,
    onNavigateToAppIcon: () -> Unit = {},
    viewModel: AppearanceSettingsViewModel = hiltViewModel()
) {
    val reveal = rememberThemeReveal()
    val wallpaper = LocalPetalGlassWallpaper.current ?: rememberPetalGlassWallpaper()

    // A deep link opens straight into its page. The highlight is dropped once that page is closed.
    var highlight by rememberSaveable(targetHighlightItemId) { mutableStateOf(targetHighlightItemId) }
    var subPage by rememberSaveable(targetHighlightItemId) {
        mutableStateOf(AppearanceSubPage.forHighlightId(targetHighlightItemId))
    }
    // The page still drawn while it slides out after [subPage] has been cleared.
    var shownPage by rememberSaveable { mutableStateOf(subPage) }
    SideEffect { if (subPage != null) shownPage = subPage }
    val close: () -> Unit = {
        subPage = null
        highlight = null
    }

    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val colorStyle by viewModel.colorStyle.collectAsStateWithLifecycle()
    val dynamicColor by viewModel.dynamicColor.collectAsStateWithLifecycle()
    val appFont by viewModel.appFont.collectAsStateWithLifecycle()
    val liquidGlassEnabled by viewModel.liquidGlassEnabled.collectAsStateWithLifecycle()
    val floatingTabBar by viewModel.floatingTabBar.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()

    val modeLabel = when (themeConfig) {
        ThemeConfig.FOLLOW_SYSTEM -> "System"
        ThemeConfig.LIGHT -> "Light"
        ThemeConfig.DARK -> "Dark"
    }
    val accentLabel = if (dynamicColor) "Material You" else colorStyle.label

    fun summary(page: AppearanceSubPage): String = when (page) {
        AppearanceSubPage.THEME_COLORS -> "$modeLabel · $accentLabel"
        AppearanceSubPage.TYPOGRAPHY -> appFont.label
        AppearanceSubPage.GLASS_BLUR -> if (liquidGlassEnabled) "Liquid Glass on" else "Liquid Glass off"
        AppearanceSubPage.TOOLBARS -> if (floatingTabBar) "Floating tab bar" else "Docked tab bar"
        AppearanceSubPage.LANGUAGE -> PetalLanguages.findLanguage(appLanguage).displayLabel
        else -> page.subtitle
    }

    CompositionLocalProvider(LocalPetalGlassWallpaper provides wallpaper) {
        Box(modifier = modifier.fillMaxSize().trackRevealOrigin(reveal)) {
            com.petal.browser.predictive.PetalSubPageHost(
                visible = subPage != null,
                onBack = close,
                subPage = {
                    when (subPage ?: shownPage) {
                        AppearanceSubPage.THEME_COLORS -> AppearanceThemePage(
                            reveal = reveal,
                            onBack = close,
                            startOnAdvanced = AppearanceSubPage.isAdvancedColorsId(highlight),
                            targetHighlightItemId = highlight
                        )
                        AppearanceSubPage.TYPOGRAPHY -> AppearanceTypographyPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.SHAPES -> AppearanceShapesPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.GLASS_BLUR -> AppearanceGlassPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.TOOLBARS -> AppearanceToolbarsPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.CONTROLS -> AppearanceControlsPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.MOTION_PERFORMANCE -> AppearanceMotionPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.WIDGETS -> AppearanceWidgetsPage(onBack = close, targetHighlightItemId = highlight)
                        AppearanceSubPage.LANGUAGE -> AppearanceLanguagePage(onBack = close, targetHighlightItemId = highlight)
                        null -> Unit
                    }
                },
                parent = {
                    AppearanceSubPageScaffold(
                        title = "Appearance",
                        subtitle = "Look, interface and app identity",
                        pageSeed = "appearance_settings",
                        onBack = onNavigateBack
                    ) {
                        AppearancePreviewCard(
                            headline = "$modeLabel theme",
                            detail = "$accentLabel · ${appFont.label}",
                            onClick = { subPage = AppearanceSubPage.THEME_COLORS }
                        )
                        AppearanceSubPage.entries.groupBy { it.group }.forEach { (group, pages) ->
                            val extra = if (group == "App") 1 else 0
                            PetalSettingsSection(title = group) {
                                if (extra == 1) {
                                    com.petal.browser.ui.containment.PetalGroupNavigationRow(
                                        title = "App icon & intro",
                                        subtitle = "Launcher icon and launch animation",
                                        position = com.petal.browser.ui.containment.petalGroupPositionFor(0, pages.size + extra),
                                        onClick = onNavigateToAppIcon,
                                        leadingIcon = { Icon(Icons.Rounded.Apps, contentDescription = null) }
                                    )
                                }
                                pages.forEachIndexed { index, page ->
                                    com.petal.browser.ui.containment.PetalGroupNavigationRow(
                                        title = page.title,
                                        subtitle = summary(page),
                                        position = com.petal.browser.ui.containment.petalGroupPositionFor(index + extra, pages.size + extra),
                                        onClick = { subPage = page },
                                        leadingIcon = { Icon(page.icon, contentDescription = null) }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

/** A live sample of the current color scheme and type; it redraws as soon as the theme changes. */
@Composable
private fun AppearancePreviewCard(headline: String, detail: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    com.petal.browser.ui.containment.PetalHeroCard(
        modifier = Modifier.clip(RoundedCornerShape(28.dp)).clickable(onClick = onClick)
    ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text(headline, style = PetalText.cardTitle, color = scheme.onSurface, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text(detail, style = PetalText.cardBody, color = scheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(scheme.primary, scheme.secondary, scheme.tertiary, scheme.primaryContainer, scheme.surfaceContainerHighest)
                    .forEach { color ->
                        Box(Modifier.weight(1f).height(32.dp).clip(RoundedCornerShape(12.dp)).background(color))
                    }
            }
        }
    }
}

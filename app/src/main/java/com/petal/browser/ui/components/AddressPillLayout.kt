package com.petal.browser.ui.components

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width decisions for the address pill's fixed slots, pure so they can be unit tested. */
object AddressPillLayout {

    /** Width of the security indicator slot for the current URL display mode and scheme. */
    @JvmStatic
    fun securityWidth(mode: UrlDisplayMode, isHttp: Boolean, isHttps: Boolean, isPunycode: Boolean): Dp = when {
        mode == UrlDisplayMode.DOMAIN_ONLY -> if (isHttp || isPunycode) 20.dp else 0.dp
        isHttp -> if (isPunycode) 88.dp else 72.dp
        isHttps -> if (isPunycode) 34.dp else 18.dp
        else -> 0.dp
    }

    @JvmStatic
    fun faviconSlotWidth(pillWidth: Dp): Dp = if (pillWidth < 260.dp) 40.dp else 48.dp

    @JvmStatic
    fun chipSlotWidth(pillWidth: Dp): Dp = if (pillWidth < 300.dp) 40.dp else 44.dp
}

/**
 * The URL as shown in the pill. Only the real host is bold; text before an '@' is login info and
 * stays muted; punycode hosts keep their raw xn-- form, tinted as an error. [parts] null means no
 * page, so the search hint is shown instead.
 */
fun buildPillUrlText(
    parts: UrlDisplayParts?,
    mode: UrlDisplayMode,
    colors: ColorScheme,
    hint: String,
    isPunycode: Boolean
): AnnotatedString = buildAnnotatedString {
    if (parts == null) {
        withStyle(SpanStyle(color = colors.onSurfaceVariant, fontWeight = FontWeight.Normal)) { append(hint) }
        return@buildAnnotatedString
    }
    val muted = SpanStyle(color = colors.onSurfaceVariant.copy(alpha = 0.7f), fontWeight = FontWeight.Normal)
    if (mode == UrlDisplayMode.FULL && parts.userInfo.isNotEmpty()) {
        withStyle(muted) { append(parts.userInfo) }
    }
    withStyle(
        SpanStyle(
            color = if (isPunycode) colors.error else colors.onSurface,
            fontWeight = FontWeight.SemiBold
        )
    ) { append(parts.host) }
    if (mode == UrlDisplayMode.FULL && parts.rest.isNotEmpty()) {
        withStyle(muted) { append(parts.rest) }
    }
}

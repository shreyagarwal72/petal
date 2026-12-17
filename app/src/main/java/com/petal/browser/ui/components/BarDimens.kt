package com.petal.browser.ui.components

import androidx.compose.ui.unit.dp

/**
 * Spacing and size tokens shared by the address bar, merged bar and minimized pill, so the three
 * stay visually in step and nobody hand-types 12/6/4/2dp again.
 */
object BarDimens {
    // Horizontal gap between a floating / top bar and the screen edge.
    val FloatingSideMargin = 12.dp
    // Gap under a floating bottom bar when a bottom nav is shown / not shown.
    val FloatingBottomGapWithNav = 6.dp
    val FloatingBottomGap = 4.dp
    // Gap above the nav-bar inset under a floating merged bar.
    val FloatingBottomInsetGap = 8.dp
    // Inner padding of the bar content.
    val ContentTopPadding = 2.dp
    val ContentBottomPadding = 2.dp
    val RowHorizontalPadding = 4.dp
    val ItemGap = 2.dp
    // Extra space under a docked bottom bar that has no nav below it, on top of the nav inset.
    val DockedBottomExtra = 4.dp
    // Narrow screens switch to tighter buttons below this bar width.
    val TightBarWidth = 360.dp
    val ButtonWidthTight = 40.dp
    val ButtonWidth = 48.dp

    // Minimized pill.
    val PillHeight = 40.dp
    val PillTouchTarget = 48.dp
    val PillCornerRadius = 20.dp
    val PillTouchCornerRadius = 24.dp
    val PillSideMargin = 16.dp
    val PillTopGap = 6.dp
    val PillVerticalGap = 4.dp
    val PillBottomGap = 8.dp
    // Vertical drag needed on the pill to expand the toolbar.
    val PillExpandDrag = 10.dp
}

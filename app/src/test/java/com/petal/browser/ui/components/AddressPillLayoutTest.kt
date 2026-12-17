package com.petal.browser.ui.components

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class AddressPillLayoutTest {
    @Test fun domainOnly_showsSlotOnlyForHttpOrPunycode() {
        assertEquals(0.dp, AddressPillLayout.securityWidth(UrlDisplayMode.DOMAIN_ONLY, false, true, false))
        assertEquals(20.dp, AddressPillLayout.securityWidth(UrlDisplayMode.DOMAIN_ONLY, true, false, false))
        assertEquals(20.dp, AddressPillLayout.securityWidth(UrlDisplayMode.DOMAIN_ONLY, false, true, true))
    }

    @Test fun fullMode_widthsByScheme() {
        assertEquals(72.dp, AddressPillLayout.securityWidth(UrlDisplayMode.FULL, true, false, false))
        assertEquals(88.dp, AddressPillLayout.securityWidth(UrlDisplayMode.FULL, true, false, true))
        assertEquals(18.dp, AddressPillLayout.securityWidth(UrlDisplayMode.FULL, false, true, false))
        assertEquals(34.dp, AddressPillLayout.securityWidth(UrlDisplayMode.FULL, false, true, true))
        assertEquals(0.dp, AddressPillLayout.securityWidth(UrlDisplayMode.FULL, false, false, false))
    }

    @Test fun slotWidthsShrinkOnNarrowPills() {
        assertEquals(40.dp, AddressPillLayout.faviconSlotWidth(259.dp))
        assertEquals(48.dp, AddressPillLayout.faviconSlotWidth(260.dp))
        assertEquals(40.dp, AddressPillLayout.chipSlotWidth(299.dp))
        assertEquals(44.dp, AddressPillLayout.chipSlotWidth(300.dp))
    }
}

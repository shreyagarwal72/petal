package com.petal.browser.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressPillGestureSpecTest {
    @Test fun swipeUp_needsTravelBeyondThresholdUpwards() {
        assertTrue(AddressPillGestureSpec.isSwipeUp(-49f, 48f))
        assertFalse(AddressPillGestureSpec.isSwipeUp(-48f, 48f))
        assertFalse(AddressPillGestureSpec.isSwipeUp(60f, 48f))
    }

    @Test fun tabSwipe_rightIsPrevious_leftIsNext() {
        assertEquals(-1, AddressPillGestureSpec.tabSwipe(91f, 90f))
        assertEquals(1, AddressPillGestureSpec.tabSwipe(-91f, 90f))
        assertEquals(0, AddressPillGestureSpec.tabSwipe(90f, 90f))
        assertEquals(0, AddressPillGestureSpec.tabSwipe(-10f, 90f))
    }
}

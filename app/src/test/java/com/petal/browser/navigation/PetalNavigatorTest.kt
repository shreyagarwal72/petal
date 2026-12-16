package com.petal.browser.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PetalNavigatorTest {
    @Test
    fun pushThenPopReturnsToPreviousScreen() {
        val nav = PetalNavigator()
        nav.push(PetalScreen.HISTORY)
        nav.push(PetalScreen.DELETE_DATA)
        assertEquals(PetalScreen.DELETE_DATA, nav.pop())
        assertEquals(PetalScreen.HISTORY, nav.top)
    }

    @Test
    fun pushingAnOpenScreenMovesItToTheTop() {
        val nav = PetalNavigator()
        nav.push(PetalScreen.SETTINGS)
        nav.push(PetalScreen.HISTORY)
        nav.push(PetalScreen.SETTINGS)
        assertEquals(listOf(PetalScreen.HISTORY, PetalScreen.SETTINGS), nav.stack.value)
    }

    @Test
    fun popOnEmptyStackDoesNothing() {
        assertNull(PetalNavigator().pop())
    }

    @Test
    fun listenerSeesEveryRealChangeOnly() {
        val seen = mutableListOf<List<PetalScreen>>()
        val nav = PetalNavigator { seen += it }
        nav.clear()
        nav.push(PetalScreen.BOOKMARKS)
        nav.push(PetalScreen.BOOKMARKS)
        nav.remove(PetalScreen.HISTORY)
        nav.clear()
        assertEquals(listOf(listOf(PetalScreen.BOOKMARKS), emptyList()), seen)
    }
}

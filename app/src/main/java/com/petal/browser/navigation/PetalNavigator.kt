package com.petal.browser.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Full screens that sit above the browser page. */
enum class PetalScreen {
    SETTINGS, BOOKMARKS, HISTORY, DOWNLOADS, EXTENSIONS, ACCOUNT, DELETE_DATA, SAFE_LOCKER,
}

/**
 * The single back stack. The browser page is the implicit root and is never in the list.
 * Main-thread only. [onChange] runs synchronously so mirrored state is never stale.
 */
class PetalNavigator(private val onChange: (List<PetalScreen>) -> Unit = {}) {
    private val _stack = MutableStateFlow<List<PetalScreen>>(emptyList())
    val stack: StateFlow<List<PetalScreen>> = _stack.asStateFlow()

    val top: PetalScreen? get() = _stack.value.lastOrNull()
    val isEmpty: Boolean get() = _stack.value.isEmpty()

    operator fun contains(screen: PetalScreen): Boolean = screen in _stack.value

    /** Puts [screen] on top. A screen already in the stack is moved, never duplicated. */
    fun push(screen: PetalScreen) = set(_stack.value - screen + screen)

    fun remove(screen: PetalScreen) = set(_stack.value - screen)

    fun pop(): PetalScreen? {
        val last = top ?: return null
        set(_stack.value.dropLast(1))
        return last
    }

    fun clear() = set(emptyList())

    private fun set(next: List<PetalScreen>) {
        if (next == _stack.value) return
        _stack.value = next
        onChange(next)
    }
}

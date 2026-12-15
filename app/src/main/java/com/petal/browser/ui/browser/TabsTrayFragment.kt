package com.petal.browser.ui.browser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.petal.browser.R

/**
 * Thin Fenix-style Fragment hosting Petal's Compose Tab Switcher.
 */
class TabsTrayFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            // Hosts Petal's Compose TabGridSwitcher
        }
    }

    fun openSelectedTab() {
        findNavController().navigate(R.id.action_tabs_to_browser)
    }
}

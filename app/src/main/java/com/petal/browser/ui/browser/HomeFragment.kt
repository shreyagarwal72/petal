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
 * Thin Fenix-style Fragment hosting Petal's Compose Home screen.
 */
class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            // Hosted by MainActivity's existing Compose Home wiring;
            // navigate to BrowserFragment via findNavController().navigate(R.id.action_home_to_browser)
        }
    }

    fun openBrowser() {
        findNavController().navigate(R.id.action_home_to_browser)
    }

    fun openTabsTray() {
        findNavController().navigate(R.id.action_home_to_tabs)
    }

    fun openSettings() {
        findNavController().navigate(R.id.action_home_to_settings)
    }
}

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
import com.petal.browser.compose.home.PetalHomeScreen
import com.petal.browser.compose.theme.PetalExpressiveTheme
import com.petal.browser.engine.gecko.PetalEngineStore
import mozilla.components.feature.session.SessionUseCases
import mozilla.components.feature.tabs.TabsUseCases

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
            PetalExpressiveTheme {
                val ctx = requireContext()
                val store = PetalEngineStore.getStore(ctx)
                val sessionUseCases = SessionUseCases(store)
                val tabsUseCases = TabsUseCases(store)

                PetalHomeScreen(
                    onSearch = { query ->
                        sessionUseCases.loadUrl(query)
                        openBrowser()
                    },
                    onOpenShortcutUrl = { url ->
                        sessionUseCases.loadUrl(url)
                        openBrowser()
                    },
                    onNewTabAction = {
                        tabsUseCases.addTab("about:blank")
                        openBrowser()
                    },
                    onOpenTabSwitcher = {
                        openTabsTray()
                    }
                )
            }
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

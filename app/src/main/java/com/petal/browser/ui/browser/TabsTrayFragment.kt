package com.petal.browser.ui.browser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.petal.browser.R
import com.petal.browser.compose.tabs.PetalTabGridSwitcher
import com.petal.browser.compose.tabs.PetalTabItem
import com.petal.browser.compose.theme.PetalExpressiveTheme
import com.petal.browser.engine.gecko.PetalEngineStore
import mozilla.components.feature.tabs.TabsUseCases
import mozilla.components.lib.state.ext.flowScoped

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
            PetalExpressiveTheme {
                val ctx = requireContext()
                val store = PetalEngineStore.getStore(ctx)
                val tabsUseCases = TabsUseCases(store)
                val browserState by store.flowScoped(viewLifecycleOwner).collectAsState(initial = store.state)
                val tabItems = browserState.tabs.map { tab ->
                    PetalTabItem(
                        id = tab.id,
                        title = tab.content.title.ifBlank { tab.content.url },
                        url = tab.content.url,
                        isPrivate = tab.content.private,
                        isSelected = tab.id == browserState.selectedTabId
                    )
                }

                PetalTabGridSwitcher(
                    tabs = tabItems,
                    onTabSelect = { tab ->
                        tabsUseCases.selectTab(tab.id)
                        openSelectedTab()
                    },
                    onTabClose = { tab ->
                        tabsUseCases.removeTab(tab.id)
                    },
                    onNewTab = { isPrivate ->
                        tabsUseCases.addTab("about:blank", private = isPrivate)
                        openSelectedTab()
                    },
                    onCloseAllTabs = { isPrivate ->
                        if (isPrivate) {
                            tabsUseCases.removePrivateTabs()
                        } else {
                            tabsUseCases.removeAllTabs()
                        }
                    },
                    onBack = {
                        findNavController().popBackStack()
                    }
                )
            }
        }
    }

    fun openSelectedTab() {
        findNavController().navigate(R.id.action_tabs_to_browser)
    }
}

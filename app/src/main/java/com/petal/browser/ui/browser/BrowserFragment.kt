package com.petal.browser.ui.browser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.petal.browser.R
import com.petal.browser.engine.gecko.PetalEngineStore
import mozilla.components.browser.engine.gecko.GeckoEngineView
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.browser.toolbar.BrowserToolbar
import mozilla.components.feature.contextmenu.ContextMenuCandidate
import mozilla.components.feature.contextmenu.ContextMenuFeature
import mozilla.components.feature.contextmenu.ContextMenuUseCases
import mozilla.components.feature.findinpage.FindInPageFeature
import mozilla.components.feature.findinpage.view.FindInPageBar
import mozilla.components.feature.media.fullscreen.MediaSessionFullscreenFeature
import mozilla.components.feature.session.FullScreenFeature
import mozilla.components.feature.session.SessionFeature
import mozilla.components.feature.session.SessionUseCases
import mozilla.components.feature.session.SwipeRefreshFeature
import mozilla.components.feature.tabs.TabsUseCases
import mozilla.components.feature.toolbar.ToolbarFeature
import mozilla.components.support.base.feature.UserInteractionHandler
import mozilla.components.support.base.feature.ViewBoundFeatureWrapper

/**
 * Official Mozilla Android Components-backed browser fragment hosting [GeckoEngineView],
 * [BrowserToolbar], [SwipeRefreshLayout], and the AC web feature suite.
 */
class BrowserFragment : Fragment(), UserInteractionHandler {

    private val sessionFeature = ViewBoundFeatureWrapper<SessionFeature>()
    private val toolbarFeature = ViewBoundFeatureWrapper<ToolbarFeature>()
    private val swipeRefreshFeature = ViewBoundFeatureWrapper<SwipeRefreshFeature>()
    private val contextMenuFeature = ViewBoundFeatureWrapper<ContextMenuFeature>()
    private val findInPageFeature = ViewBoundFeatureWrapper<FindInPageFeature>()
    private val fullScreenFeature = ViewBoundFeatureWrapper<FullScreenFeature>()
    private val mediaFullscreenFeature = ViewBoundFeatureWrapper<MediaSessionFullscreenFeature>()

    private lateinit var store: BrowserStore
    private lateinit var sessionUseCases: SessionUseCases
    private lateinit var tabsUseCases: TabsUseCases

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_browser, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        store = PetalEngineStore.getStore(context)
        sessionUseCases = SessionUseCases(store)
        tabsUseCases = TabsUseCases(store)

        val engineView = view.findViewById<GeckoEngineView>(R.id.engineView)
        val toolbar = view.findViewById<BrowserToolbar>(R.id.browserToolbar)
        val swipeRefresh = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        val findInPageBar = view.findViewById<FindInPageBar>(R.id.findInPageBar)

        sessionFeature.set(
            feature = SessionFeature(
                store = store,
                goBackUseCase = sessionUseCases.goBack,
                goForwardUseCase = sessionUseCases.goForward,
                engineView = engineView
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        toolbarFeature.set(
            feature = ToolbarFeature(
                toolbar = toolbar,
                store = store,
                loadUrlUseCase = sessionUseCases.loadUrl
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        toolbar.display.onUrlClicked = {
            findNavController().navigate(R.id.action_browser_to_home)
            false
        }

        toolbar.addBrowserAction(
            BrowserToolbar.Button(
                imageDrawable = ContextCompat.getDrawable(
                    context,
                    android.R.drawable.ic_menu_agenda
                )!!,
                contentDescription = "Tabs",
                listener = {
                    findNavController().navigate(R.id.action_browser_to_tabs)
                }
            )
        )

        toolbar.addBrowserAction(
            BrowserToolbar.Button(
                imageDrawable = ContextCompat.getDrawable(
                    context,
                    android.R.drawable.ic_menu_preferences
                )!!,
                contentDescription = "Settings",
                listener = {
                    findNavController().navigate(R.id.action_browser_to_settings)
                }
            )
        )

        swipeRefreshFeature.set(
            feature = SwipeRefreshFeature(
                store = store,
                reloadUrlUseCase = sessionUseCases.reload,
                swipeRefreshLayout = swipeRefresh
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        contextMenuFeature.set(
            feature = ContextMenuFeature(
                fragmentManager = parentFragmentManager,
                store = store,
                candidates = ContextMenuCandidate.defaultCandidates(
                    context = context,
                    tabsUseCases = tabsUseCases,
                    contextMenuUseCases = ContextMenuUseCases(store),
                    snackBarParentView = view,
                    downloadsLocation = {
                        android.os.Environment.getExternalStoragePublicDirectory(
                            android.os.Environment.DIRECTORY_DOWNLOADS
                        ).absolutePath
                    }
                ),
                engineView = engineView,
                useCases = ContextMenuUseCases(store)
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        findInPageFeature.set(
            feature = FindInPageFeature(
                store = store,
                view = findInPageBar,
                engineView = engineView,
                onClose = { findInPageBar.visibility = View.GONE }
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        fullScreenFeature.set(
            feature = FullScreenFeature(
                store = store,
                sessionUseCases = sessionUseCases,
                fullScreenChanged = { inFullScreen ->
                    toolbar.visibility = if (inFullScreen) View.GONE else View.VISIBLE
                }
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        mediaFullscreenFeature.set(
            feature = MediaSessionFullscreenFeature(
                activity = requireActivity(),
                store = store,
                tabId = null
            ),
            owner = viewLifecycleOwner,
            view = view
        )
    }

    override fun onBackPressed(): Boolean {
        return findInPageFeature.onBackPressed() ||
            fullScreenFeature.onBackPressed() ||
            sessionFeature.onBackPressed() ||
            toolbarFeature.onBackPressed()
    }
}

package com.petal.browser.ui.browser

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.petal.browser.R
import com.petal.browser.download.PetalMozillaDownloadService
import com.petal.browser.engine.gecko.PetalEngineStore
import mozilla.components.browser.state.store.BrowserStore
import mozilla.components.browser.toolbar.BrowserToolbar
import mozilla.components.concept.engine.EngineView
import mozilla.components.feature.contextmenu.ContextMenuCandidate
import mozilla.components.feature.contextmenu.ContextMenuFeature
import mozilla.components.feature.downloads.DownloadsFeature
import mozilla.components.feature.downloads.manager.FetchDownloadManager
import mozilla.components.feature.findinpage.FindInPageFeature
import mozilla.components.feature.findinpage.view.FindInPageBar
import mozilla.components.feature.media.fullscreen.MediaSessionFullscreenFeature
import mozilla.components.feature.prompts.PromptFeature
import mozilla.components.feature.readerview.ReaderViewFeature
import mozilla.components.feature.session.FullScreenFeature
import mozilla.components.feature.session.SessionFeature
import mozilla.components.feature.session.SessionUseCases
import mozilla.components.feature.session.SwipeRefreshFeature
import mozilla.components.feature.sitepermissions.SitePermissionsFeature
import mozilla.components.feature.tabs.TabsUseCases
import mozilla.components.feature.toolbar.ToolbarFeature
import mozilla.components.support.base.feature.UserInteractionHandler
import mozilla.components.support.base.feature.ViewBoundFeatureWrapper

/**
 * Official Mozilla Android Components-backed browser fragment hosting [EngineView],
 * [BrowserToolbar], [SwipeRefreshLayout], and the full AC web feature suite.
 */
class BrowserFragment : Fragment(), UserInteractionHandler {

    private val sessionFeature = ViewBoundFeatureWrapper<SessionFeature>()
    private val toolbarFeature = ViewBoundFeatureWrapper<ToolbarFeature>()
    private val swipeRefreshFeature = ViewBoundFeatureWrapper<SwipeRefreshFeature>()
    private val contextMenuFeature = ViewBoundFeatureWrapper<ContextMenuFeature>()
    private val promptFeature = ViewBoundFeatureWrapper<PromptFeature>()
    private val sitePermissionsFeature = ViewBoundFeatureWrapper<SitePermissionsFeature>()
    private val downloadsFeature = ViewBoundFeatureWrapper<DownloadsFeature>()
    private val findInPageFeature = ViewBoundFeatureWrapper<FindInPageFeature>()
    private val fullScreenFeature = ViewBoundFeatureWrapper<FullScreenFeature>()
    private val readerViewFeature = ViewBoundFeatureWrapper<ReaderViewFeature>()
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
        val engine = PetalEngineStore.getEngine(context)
        sessionUseCases = SessionUseCases(store)
        tabsUseCases = TabsUseCases(store)

        val engineView = view.findViewById<EngineView>(R.id.engineView)
        val toolbar = view.findViewById<BrowserToolbar>(R.id.browserToolbar)
        val swipeRefresh = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefresh)
        val findInPageBar = view.findViewById<FindInPageBar>(R.id.findInPageBar)

        sessionFeature.set(
            feature = SessionFeature(
                store = store,
                goBackUseCase = sessionUseCases.goBack,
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
            // Open Petal's Omnibox / Home search
            androidx.navigation.fragment.findNavController(this)
                .navigate(R.id.action_browser_to_home)
            false
        }

        toolbar.display.addBrowserAction(
            mozilla.components.browser.toolbar.BrowserToolbar.Button(
                imageDrawable = androidx.core.content.ContextCompat.getDrawable(
                    context,
                    android.R.drawable.ic_menu_agenda
                )!!,
                contentDescription = "Tabs",
                listener = {
                    androidx.navigation.fragment.findNavController(this)
                        .navigate(R.id.action_browser_to_tabs)
                }
            )
        )

        toolbar.display.addBrowserAction(
            mozilla.components.browser.toolbar.BrowserToolbar.Button(
                imageDrawable = androidx.core.content.ContextCompat.getDrawable(
                    context,
                    android.R.drawable.ic_menu_preferences
                )!!,
                contentDescription = "Settings",
                listener = {
                    androidx.navigation.fragment.findNavController(this)
                        .navigate(R.id.action_browser_to_settings)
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
                    contextMenuUseCases = mozilla.components.feature.contextmenu.ContextMenuUseCases(store),
                    snackBarParentView = view
                ),
                engineView = engineView,
                useCases = mozilla.components.feature.contextmenu.ContextMenuUseCases(store)
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        promptFeature.set(
            feature = PromptFeature(
                fragment = this,
                store = store,
                fragmentManager = parentFragmentManager,
                onNeedToRequestPermissions = { permissions ->
                    requestPermissions(permissions, REQUEST_CODE_PROMPT_PERMISSIONS)
                }
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        sitePermissionsFeature.set(
            feature = SitePermissionsFeature(
                context = context,
                fragmentManager = parentFragmentManager,
                onNeedToRequestPermissions = { permissions ->
                    requestPermissions(permissions, REQUEST_CODE_SITE_PERMISSIONS)
                },
                onShouldShowRequestPermissionRationale = { permission ->
                    shouldShowRequestPermissionRationale(permission)
                },
                store = store
            ),
            owner = viewLifecycleOwner,
            view = view
        )

        downloadsFeature.set(
            feature = DownloadsFeature(
                applicationContext = context.applicationContext,
                store = store,
                useCases = mozilla.components.feature.downloads.DownloadsUseCases(store),
                fragmentManager = childFragmentManager,
                downloadManager = FetchDownloadManager(
                    context.applicationContext,
                    store,
                    PetalMozillaDownloadService::class
                ),
                onNeedToRequestPermissions = { permissions ->
                    requestPermissions(permissions, REQUEST_CODE_DOWNLOAD_PERMISSIONS)
                }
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

        readerViewFeature.set(
            feature = ReaderViewFeature(
                context = context,
                engine = engine,
                store = store,
                view = view.findViewById(R.id.browserCoordinator)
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
            readerViewFeature.onBackPressed() ||
            sessionFeature.onBackPressed() ||
            toolbarFeature.onBackPressed()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        promptFeature.withFeature { it.onActivityResult(requestCode, data, resultCode) }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        @Suppress("DEPRECATION")
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CODE_PROMPT_PERMISSIONS ->
                promptFeature.withFeature { it.onPermissionsResult(permissions, grantResults) }
            REQUEST_CODE_SITE_PERMISSIONS ->
                sitePermissionsFeature.withFeature { it.onPermissionsResult(permissions, grantResults) }
            REQUEST_CODE_DOWNLOAD_PERMISSIONS ->
                downloadsFeature.withFeature { it.onPermissionsResult(permissions, grantResults) }
        }
    }

    companion object {
        private const val REQUEST_CODE_PROMPT_PERMISSIONS = 1
        private const val REQUEST_CODE_SITE_PERMISSIONS = 2
        private const val REQUEST_CODE_DOWNLOAD_PERMISSIONS = 3
    }
}

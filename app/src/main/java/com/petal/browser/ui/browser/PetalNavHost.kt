package com.petal.browser.ui.browser

import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentContainerView
import androidx.navigation.fragment.NavHostFragment
import com.petal.browser.R

/**
 * Hosts the Fenix-style [NavHostFragment] inside [MainActivity]'s Compose root.
 */
@Composable
fun PetalNavHostContainer(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            val containerId = View.generateViewId()
            FragmentContainerView(context).apply {
                id = containerId
                post {
                    val fm = (context as? FragmentActivity)?.supportFragmentManager
                    if (fm != null && isAttachedToWindow && fm.findFragmentById(containerId) == null) {
                        val navHost = NavHostFragment.create(R.navigation.nav_graph)
                        fm.beginTransaction()
                            .replace(containerId, navHost)
                            .setPrimaryNavigationFragment(navHost)
                            .commitNowAllowingStateLoss()
                    }
                }
            }
        }
    )
}

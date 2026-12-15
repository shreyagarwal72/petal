package com.petal.browser.ui.browser

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.petal.browser.compose.settings.PetalSettingsScreen
import com.petal.browser.compose.theme.PetalExpressiveTheme

/**
 * Thin Fenix-style Fragment hosting Petal's Compose Settings screen.
 */
class SettingsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            PetalExpressiveTheme {
                PetalSettingsScreen(
                    onBackPress = {
                        findNavController().popBackStack()
                    }
                )
            }
        }
    }
}

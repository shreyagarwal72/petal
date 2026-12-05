package com.petal.browser.ui.glass

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GlassPrefsTest {
    @Test
    fun changingContainmentsPrefUpdatesState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sp = PreferenceManager.getDefaultSharedPreferences(context)
        sp.edit()
            .putBoolean("sp_liquid_glass_enabled", true)
            .putBoolean("sp_liquid_glass_containments", false)
            .commit()

        GlassPrefs.init(context)
        assertFalse(GlassPrefs.state.containments)

        sp.edit()
            .putBoolean("sp_liquid_glass_containments", true)
            .commit()

        assertTrue(GlassPrefs.state.containments)
    }
}

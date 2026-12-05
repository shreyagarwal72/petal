package com.petal.browser.ui.glass

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.preference.PreferenceManager
import com.petal.browser.ui.containment.defaultGlassComponentValue
import com.petal.browser.ui.containment.isLiquidGlassMaster

enum class GlassTier(val storageKey: String, val label: String) {
    FULL("full", "Full"),
    BALANCED("balanced", "Balanced"),
    PERFORMANCE("performance", "Performance");

    companion object {
        fun fromKey(key: String?): GlassTier? = entries.firstOrNull { it.storageKey == key }
    }
}

@Immutable
data class GlassPrefsState(
    val masterEnabled: Boolean = false,
    val rawLiquidGlassEnabled: Boolean = false,
    val addressBar: Boolean = false,
    val bottomNav: Boolean = false,
    val containments: Boolean = false,
    val themeGlass: Boolean = false,
    val alpha: Float = 0.70f,
    val sheen: Float = 0.60f,
    val derivedOpacity: Float = 1f,
    val derivedBaseEdge: Float = 1f,
    val tier: GlassTier = GlassTier.BALANCED
) {
    fun isEnabled(componentKey: String): Boolean = when (componentKey) {
        "sp_liquid_glass_address_bar" -> addressBar
        "sp_liquid_glass_bottom_nav" -> bottomNav
        "sp_liquid_glass_containments" -> containments
        else -> masterEnabled
    }
}

object LocalGlassPrefs {
    val current: GlassPrefsState
        @Composable
        get() = GlassPrefs.state
}

/**
 * Single app-level state holder for Liquid Glass preferences.
 * Registers one strong-referenced SharedPreferences listener and exposes
 * immutable [GlassPrefsState] via [LocalGlassPrefs] so composables never
 * read SharedPreferences or register listeners during composition.
 */
object GlassPrefs {
    private val RELEVANT_KEYS = setOf(
        "sp_ui_experience",
        "sp_liquid_glass_unlocked",
        "sp_liquid_glass_enabled",
        "sp_liquid_glass_address_bar",
        "sp_liquid_glass_bottom_nav",
        "sp_liquid_glass_containments",
        "sp_liquid_glass_alpha",
        "sp_liquid_glass_sheen",
        "sp_liquid_glass_tier"
    )

    var state by mutableStateOf(GlassPrefsState())
        private set

    @Volatile
    private var initialized = false

    private var listener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    @JvmStatic
    fun init(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val appContext = context.applicationContext
            val sp = PreferenceManager.getDefaultSharedPreferences(appContext)
            initWithPreferences(appContext, sp)
            initialized = true
        }
    }

    @androidx.annotation.VisibleForTesting
    internal fun initWithPreferences(context: Context?, sp: SharedPreferences) {
        state = readState(context, sp)
        val l = SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, key ->
            if (key == null || key in RELEVANT_KEYS) {
                state = readState(context, sharedPrefs)
            }
        }
        listener = l
        sp.registerOnSharedPreferenceChangeListener(l)
    }

    private fun readState(context: Context?, sp: SharedPreferences): GlassPrefsState {
        val master = isLiquidGlassMaster(sp)
        val rawEnabled = sp.getBoolean("sp_liquid_glass_enabled", false)
        val addrBar = master && sp.getBoolean(
            "sp_liquid_glass_address_bar",
            context?.let { defaultGlassComponentValue(it, "sp_liquid_glass_address_bar") } ?: false
        )
        val btmNav = master && sp.getBoolean(
            "sp_liquid_glass_bottom_nav",
            context?.let { defaultGlassComponentValue(it, "sp_liquid_glass_bottom_nav") } ?: false
        )
        val containments = master && sp.getBoolean(
            "sp_liquid_glass_containments",
            context?.let { defaultGlassComponentValue(it, "sp_liquid_glass_containments") } ?: false
        )
        val themeGlass = addrBar || btmNav || containments
        val alpha = sp.getFloat("sp_liquid_glass_alpha", 0.70f).coerceIn(0.10f, 0.95f)
        val sheen = sp.getFloat("sp_liquid_glass_sheen", 0.60f).coerceIn(0f, 1f)
        val derivedOpacity = if (themeGlass) (0.25f + alpha * 1.05f) else 1f
        val derivedBaseEdge = if (themeGlass) (sheen / 0.60f) else 1f
        val savedTier = GlassTier.fromKey(sp.getString("sp_liquid_glass_tier", null))
        val tier = savedTier ?: context?.let { defaultTierForDevice(it) } ?: GlassTier.BALANCED
        return GlassPrefsState(
            masterEnabled = master,
            rawLiquidGlassEnabled = rawEnabled,
            addressBar = addrBar,
            bottomNav = btmNav,
            containments = containments,
            themeGlass = themeGlass,
            alpha = alpha,
            sheen = sheen,
            derivedOpacity = derivedOpacity,
            derivedBaseEdge = derivedBaseEdge,
            tier = tier
        )
    }

    fun defaultTierForDevice(context: Context): GlassTier {
        if (com.petal.browser.motion.MotionGate.isLowEndDevice(context)) {
            return GlassTier.PERFORMANCE
        }
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? android.app.ActivityManager
        val memInfo = android.app.ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024L * 1024L * 1024L)
        val highPerf = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
            android.os.Build.VERSION.MEDIA_PERFORMANCE_CLASS >= 31
        return if (totalRamGb >= 10L || highPerf) GlassTier.FULL else GlassTier.BALANCED
    }
}

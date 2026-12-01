/*
 * PetalFilterSubscriptionManager.kt
 * Filter List Subscription & Custom Choice Manager for Petal Browser (Cromite-style).
 * Manages curated lists (EasyList, EasyPrivacy, Fanboy, uBlock, Peter Lowe) and user custom URLs.
 */

package com.petal.browser.browser

import android.content.Context
import androidx.preference.PreferenceManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PetalFilterSubscription(
    val id: String,
    val name: String,
    val description: String,
    val url: String,
    val isEnabled: Boolean,
    val isCustom: Boolean,
    val rulesCount: Int = 0,
    val lastUpdatedMs: Long = 0L,
    val etag: String? = null
)

object PetalFilterSubscriptionManager {

    private const val PREF_KEY_SUBSCRIPTIONS = "sp_adblock_subscriptions_v2"
    private const val PREF_KEY_CUSTOM_RULES = "sp_adblock_custom_user_rules"
    private const val RULES_DIR_NAME = "adblock_rules"

    private val isUpdating = AtomicBoolean(false)
    private val compiledRulesCache = ConcurrentHashMap.newKeySet<String>()

    val DEFAULT_SUBSCRIPTIONS = listOf(
        PetalFilterSubscription(
            id = "easylist",
            name = "EasyList",
            description = "Primary filter list blocking web banners, popups, and display ads.",
            url = "https://easylist.to/easylist/easylist.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "easyprivacy",
            name = "EasyPrivacy",
            description = "Defends your privacy by blocking tracking scripts, web beacons, and telemetry.",
            url = "https://easylist.to/easylist/easyprivacy.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_filters",
            name = "uBlock Origin Filters",
            description = "Core network and cosmetic filters maintained by uBlock Origin community.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/filters.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_privacy",
            name = "uBlock Origin Privacy",
            description = "Targeted tracker, analytics, and telemetry blocking rules from uBlock Origin.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/privacy.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_unbreak",
            name = "uBlock Origin Unbreak",
            description = "Crucial site fixes preventing legitimate web features and logins from breaking.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/unbreak.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_badware",
            name = "uBlock Origin Badware",
            description = "Blocks malware domains, phishing vectors, and malicious ad redirection.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/badware.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_quick_fixes",
            name = "uBlock Origin Quick Fixes",
            description = "Rapid response rules addressing new anti-adblock scripts and popunder circulations.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/quick-fixes.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_unbreak",
            name = "Brave Unbreak",
            description = "Official Brave Shields compatibility fixes and exceptions from Brave Software.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-unbreak.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_specific",
            name = "Brave Specific Filters",
            description = "Specialized filter list designed specifically for Brave Shields adblock-rust.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-specific.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_firstparty",
            name = "Brave First-Party Protections",
            description = "Brave Shields advanced rules blocking first-party advertising scripts and telemetry.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-firstparty.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_cookie_specific",
            name = "Brave Cookie Specific",
            description = "Brave Shields dedicated cookie consent dialog and banner dismissal filters.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-cookie-specific.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_social",
            name = "Brave Social",
            description = "Hides embedded social widgets, like buttons, and tracking plugins.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-social.txt",
            isEnabled = false,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_cname",
            name = "Brave CNAME Uncloaking",
            description = "Blocks cloaked third-party trackers disguised as first-party subdomains.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-firstparty-cname.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_firstparty_regional",
            name = "Brave First-Party Regional",
            description = "Brave Shields first-party rules for region-specific sites.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-firstparty-regional.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_android",
            name = "Brave Android-Specific Rules",
            description = "Brave rules that only apply to the Android browser.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-android-specific.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "brave_sugarcoat",
            name = "Brave SugarCoat Rules",
            description = "Brave rules that replace tracking scripts with safe stand-ins so pages keep working.",
            url = "https://raw.githubusercontent.com/brave/adblock-lists/master/brave-lists/brave-sugarcoat.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_resource_abuse",
            name = "uBlock Origin Resource Abuse",
            description = "Blocks cryptominers and scripts that abuse your device's resources.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/resource-abuse.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "urlhaus",
            name = "URLhaus Malicious URL Blocklist",
            description = "Blocks URLs that are known to spread malware.",
            url = "https://malware-filter.gitlab.io/malware-filter/urlhaus-filter-agh-online.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "ubo_cookies",
            name = "uBlock Origin Cookie Notices",
            description = "Hides cookie consent pop-ups.",
            url = "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/annoyances-cookies.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "fanboy_cookie",
            name = "EasyList Cookie Notices",
            description = "Fanboy's list that hides cookie consent pop-ups.",
            url = "https://secure.fanboy.co.nz/fanboy-cookiemonster_ubo.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "fanboy_mobile_promo",
            name = "Mobile App Promo Blocker",
            description = "Hides banners that push you to install a website's mobile app.",
            url = "https://secure.fanboy.co.nz/fanboy-mobile-notifications.txt",
            isEnabled = true,
            isCustom = false
        ),
        PetalFilterSubscription(
            id = "peter_lowe",
            name = "Peter Lowe's Ad & Tracker List",
            description = "Lightweight, highly optimized list targeting known ad & tracking servers.",
            url = "https://pgl.yoyo.org/adservers/serverlist.php?hostformat=hosts&showintro=0&mimetype=plaintext",
            isEnabled = true,
            isCustom = false
        )
    )

    /**
     * Lists that Brave only applies to third-party requests. Every other list (including custom
     * ones) also protects first-party requests in Standard mode, like Brave's
     * `first_party_protections` flag in its list catalog.
     */
    private val THIRD_PARTY_ONLY_IDS = setOf("ubo_cookies", "fanboy_cookie", "fanboy_mobile_promo", "brave_cookie_specific")

    internal fun isFirstPartyProtected(id: String): Boolean = id !in THIRD_PARTY_ONLY_IDS

    /** One list's text, handed to the ad-block engine. */
    data class CompiledRuleList(val text: String, val hosts: Boolean, val firstParty: Boolean)

    fun getSubscriptions(context: Context): List<PetalFilterSubscription> {
        val sp = PreferenceManager.getDefaultSharedPreferences(context.applicationContext ?: context)
        val raw = sp.getString(PREF_KEY_SUBSCRIPTIONS, null) ?: return DEFAULT_SUBSCRIPTIONS

        return try {
            val jsonArray = JSONArray(raw)
            val list = mutableListOf<PetalFilterSubscription>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.getString("id")
                var url = obj.getString("url")
                // Migrate stale brave-resources 404 URLs to active brave-lists repo
                if (url.contains("brave/adblock-resources/master/filter_lists/")) {
                    url = url.replace("brave/adblock-resources/master/filter_lists/", "brave/adblock-lists/master/brave-lists/")
                }
                list.add(
                    PetalFilterSubscription(
                        id = id,
                        name = obj.getString("name"),
                        description = obj.optString("description", ""),
                        url = url,
                        isEnabled = obj.optBoolean("isEnabled", true),
                        isCustom = obj.optBoolean("isCustom", false),
                        rulesCount = obj.optInt("rulesCount", 0),
                        lastUpdatedMs = obj.optLong("lastUpdatedMs", 0L),
                        etag = obj.optString("etag").takeIf { it.isNotEmpty() }
                    )
                )
            }
            // Auto-heal: Ensure all official Brave and uBlock lists are included
            var modified = false
            for (defaultSub in DEFAULT_SUBSCRIPTIONS) {
                if (list.none { it.id == defaultSub.id }) {
                    list.add(defaultSub)
                    modified = true
                }
            }
            if (modified) {
                saveSubscriptions(context, list)
            }
            if (list.isEmpty()) DEFAULT_SUBSCRIPTIONS else list
        } catch (_: Exception) {
            DEFAULT_SUBSCRIPTIONS
        }
    }

    fun saveSubscriptions(context: Context, subscriptions: List<PetalFilterSubscription>) {
        val sp = PreferenceManager.getDefaultSharedPreferences(context.applicationContext ?: context)
        val jsonArray = JSONArray()
        for (sub in subscriptions) {
            val obj = JSONObject().apply {
                put("id", sub.id)
                put("name", sub.name)
                put("description", sub.description)
                put("url", sub.url)
                put("isEnabled", sub.isEnabled)
                put("isCustom", sub.isCustom)
                put("rulesCount", sub.rulesCount)
                put("lastUpdatedMs", sub.lastUpdatedMs)
                sub.etag?.let { put("etag", it) }
            }
            jsonArray.put(obj)
        }
        sp.edit().putString(PREF_KEY_SUBSCRIPTIONS, jsonArray.toString()).apply()
    }

    fun toggleSubscription(context: Context, id: String, isEnabled: Boolean) {
        val current = getSubscriptions(context).toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index != -1) {
            current[index] = current[index].copy(isEnabled = isEnabled)
            saveSubscriptions(context, current)
            reloadActiveRules(context)
        }
    }

    fun addCustomSubscription(context: Context, name: String, url: String): Result<PetalFilterSubscription> {
        val trimmedUrl = url.trim()
        if (!trimmedUrl.startsWith("http://", ignoreCase = true) && !trimmedUrl.startsWith("https://", ignoreCase = true)) {
            return Result.failure(IllegalArgumentException("URL must start with http:// or https://"))
        }

        val current = getSubscriptions(context).toMutableList()
        if (current.any { it.url.equals(trimmedUrl, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("Subscription URL already exists"))
        }

        val customSub = PetalFilterSubscription(
            id = "custom_" + System.currentTimeMillis(),
            name = name.ifBlank { "Custom Filter List" },
            description = "User-added custom filter subscription: $trimmedUrl",
            url = trimmedUrl,
            isEnabled = true,
            isCustom = true,
            lastUpdatedMs = 0L
        )

        current.add(customSub)
        saveSubscriptions(context, current)
        return Result.success(customSub)
    }

    fun removeCustomSubscription(context: Context, id: String) {
        val current = getSubscriptions(context).toMutableList()
        current.removeAll { it.id == id && it.isCustom }
        saveSubscriptions(context, current)

        // Delete cache file
        val rulesDir = getRulesDir(context)
        File(rulesDir, "$id.txt").delete()
        File(rulesDir, "$id.txt.includes").delete()
        reloadActiveRules(context)
    }

    fun getCustomUserRules(context: Context): String {
        val sp = PreferenceManager.getDefaultSharedPreferences(context.applicationContext ?: context)
        return sp.getString(PREF_KEY_CUSTOM_RULES, "") ?: ""
    }

    fun saveCustomUserRules(context: Context, rules: String) {
        val sp = PreferenceManager.getDefaultSharedPreferences(context.applicationContext ?: context)
        sp.edit().putString(PREF_KEY_CUSTOM_RULES, rules).apply()
        reloadActiveRules(context)
    }

    private fun getRulesDir(context: Context): File {
        val dir = File(context.filesDir, RULES_DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun updateAllSubscriptions(
        context: Context,
        force: Boolean = false,
        onProgress: ((completed: Int, total: Int, currentName: String) -> Unit)? = null
    ): Int = withContext(Dispatchers.IO) {
        if (!isUpdating.compareAndSet(false, true)) return@withContext 0

        val current = getSubscriptions(context).toMutableList()
        val rulesDir = getRulesDir(context)
        var updatedCount = 0
        var anyListChanged = false

        try {
            for ((index, sub) in current.withIndex()) {
                onProgress?.invoke(index, current.size, sub.name)
                if (!sub.isEnabled && !force) continue

                val cachedFile = File(rulesDir, "${sub.id}.txt")
                val fetched = fetchAndCacheList(sub.url, cachedFile, if (force) null else sub.etag)

                if (fetched.ruleCount > 0) {
                    current[index] = sub.copy(
                        rulesCount = fetched.ruleCount,
                        lastUpdatedMs = System.currentTimeMillis(),
                        etag = fetched.etag ?: sub.etag
                    )
                    updatedCount++
                    if (fetched.changed) anyListChanged = true
                } else if (cachedFile.exists()) {
                    current[index] = sub.copy(
                        rulesCount = countRulesInFile(cachedFile),
                        lastUpdatedMs = System.currentTimeMillis()
                    )
                }
            }
            saveSubscriptions(context, current)
            // Rebuilding the engine is expensive, so only do it when a list really changed.
            if (anyListChanged) reloadActiveRules(context)
        } finally {
            isUpdating.set(false)
            onProgress?.invoke(current.size, current.size, "Done")
        }

        updatedCount
    }

    /** True when at least one enabled list has never been downloaded (fresh install or new default). */
    fun hasMissingDownloads(context: Context): Boolean {
        val rulesDir = getRulesDir(context)
        return getSubscriptions(context).any { it.isEnabled && !File(rulesDir, "${it.id}.txt").exists() }
    }

    internal data class FetchResult(val etag: String?, val ruleCount: Int, val changed: Boolean)

    private enum class StreamStatus { OK, NOT_MODIFIED, FAILED }

    private class StreamResult(val status: StreamStatus, val etag: String? = null)

    private const val MAX_INCLUDE_DEPTH = 2
    private const val MAX_INCLUDES_PER_LIST = 24

    /**
     * True for lines the engine must see. Comments are dropped. Cosmetic and scriptlet rules that
     * begin with '#' ("##.ad-banner", "#@#.ad", "#?#...", "#$#...") are kept: the old filter threw
     * away every line starting with '#', which silently removed all generic cosmetic rules.
     */
    internal fun shouldKeepListLine(trimmed: String): Boolean {
        if (trimmed.isEmpty() || trimmed.startsWith("!")) return false
        if (trimmed.startsWith("#")) {
            if (trimmed.all { it == '#' } || trimmed.startsWith("# ")) return false
            return trimmed.startsWith("##") || trimmed.startsWith("#@") || trimmed.startsWith("#?") ||
                trimmed.startsWith("#$") || trimmed.startsWith("#%")
        }
        return true
    }

    /** "!#include filters-2026.txt" -> "filters-2026.txt"; null for any other line. */
    internal fun parseIncludeTarget(trimmed: String): String? {
        if (!trimmed.startsWith("!#include")) return null
        val target = trimmed.removePrefix("!#include").trim()
        return target.ifEmpty { null }
    }

    private fun streamList(
        urlString: String,
        conditionalEtag: String?,
        onLine: (String) -> Unit,
        onInclude: (String) -> Unit
    ): StreamResult {
        val connection = URI(urlString).toURL().openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile; PetalBrowser/1.0)")
            conditionalEtag?.let { connection.setRequestProperty("If-None-Match", it) }
            connection.connect()
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) return StreamResult(StreamStatus.NOT_MODIFIED, conditionalEtag)
            if (code != HttpURLConnection.HTTP_OK) return StreamResult(StreamStatus.FAILED)
            val newEtag = connection.getHeaderField("ETag")
            connection.inputStream.bufferedReader().use { reader ->
                reader.forEachLine { line ->
                    val trimmed = line.trim()
                    val include = parseIncludeTarget(trimmed)
                    if (include != null) {
                        onInclude(include)
                    } else if (shouldKeepListLine(trimmed)) {
                        onLine(trimmed)
                    }
                }
            }
            return StreamResult(StreamStatus.OK, newEtag)
        } finally {
            connection.disconnect()
        }
    }

    private fun sameContent(a: File, b: File): Boolean {
        if (!a.exists() || !b.exists() || a.length() != b.length()) return false
        return try {
            fun digest(f: File): ByteArray {
                val md = java.security.MessageDigest.getInstance("SHA-256")
                f.inputStream().use { input ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        md.update(buf, 0, n)
                    }
                }
                return md.digest()
            }
            digest(a).contentEquals(digest(b))
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Downloads one list into [outputFile], resolving `!#include` lines the way uBlock Origin's
     * own lists use them (filters.txt is mostly a set of includes). If any part fails, the old
     * cached copy is kept untouched.
     */
    private fun fetchAndCacheList(urlString: String, outputFile: File, etag: String?): FetchResult {
        val includesMarker = File(outputFile.parentFile, outputFile.name + ".includes")
        val tempFile = File(outputFile.parentFile, "${outputFile.name}.tmp")
        return try {
            // A list with includes cannot use a conditional request: an included file can change
            // while the main file's ETag stays the same.
            val conditionalEtag = if (includesMarker.exists()) null else etag
            var lines = 0
            var includeCount = 0
            var includeFailed = false
            val visited = HashSet<String>()
            visited.add(urlString)
            var mainResult: StreamResult? = null

            tempFile.bufferedWriter().use { writer ->
                val onLine: (String) -> Unit = { line ->
                    writer.write(line)
                    writer.newLine()
                    lines++
                }
                fun fetchOne(url: String, conditional: String?, depth: Int): StreamResult {
                    val pending = ArrayList<String>()
                    val result = streamList(url, conditional, onLine) { pending.add(it) }
                    if (result.status != StreamStatus.OK) return result
                    for (target in pending) {
                        if (depth >= MAX_INCLUDE_DEPTH || includeCount >= MAX_INCLUDES_PER_LIST) continue
                        val resolved = runCatching { URI(url).resolve(target).toString() }.getOrNull() ?: continue
                        if (!resolved.startsWith("http", ignoreCase = true) || !visited.add(resolved)) continue
                        includeCount++
                        val included = fetchOne(resolved, null, depth + 1)
                        if (included.status != StreamStatus.OK) {
                            includeFailed = true
                            return result
                        }
                    }
                    return result
                }
                mainResult = fetchOne(urlString, conditionalEtag, 0)
            }

            val main = mainResult
            if (main == null || main.status == StreamStatus.NOT_MODIFIED) {
                tempFile.delete()
                return FetchResult(etag, countRulesInFile(outputFile), false)
            }
            if (main.status != StreamStatus.OK || includeFailed || lines == 0 || tempFile.length() == 0L) {
                tempFile.delete()
                return FetchResult(null, 0, false)
            }
            if (sameContent(tempFile, outputFile)) {
                tempFile.delete()
                return FetchResult(main.etag, lines, false)
            }
            if (outputFile.exists()) outputFile.delete()
            if (!tempFile.renameTo(outputFile)) {
                tempFile.delete()
                return FetchResult(null, 0, false)
            }
            if (includeCount > 0) includesMarker.writeText("1") else includesMarker.delete()
            FetchResult(main.etag, lines, true)
        } catch (_: Exception) {
            tempFile.delete()
            FetchResult(null, 0, false)
        }
    }

    private fun countRulesInFile(file: File): Int {
        if (!file.exists()) return 0
        var count = 0
        try {
            file.forEachLine { line ->
                if (line.isNotBlank()) count++
            }
        } catch (_: Exception) {}
        return count
    }

    /**
     * Bumped on every rules change. The engine builder echoes it back when saving its cache, so a
     * slow build that finishes after the lists changed can never overwrite the invalidated cache.
     */
    private val rulesGeneration = java.util.concurrent.atomic.AtomicLong(0L)

    fun getRulesGeneration(): Long = rulesGeneration.get()

    /**
     * @param invalidateEngineBlob pass false on app start: the cached engine still matches the
     * lists on disk, and deleting it there forced a full rebuild on every launch.
     */
    fun reloadActiveRules(context: Context, invalidateEngineBlob: Boolean = true) {
        val rulesDir = getRulesDir(context)
        val activeSubscriptions = getSubscriptions(context).filter { it.isEnabled }
        val newSet = HashSet<String>()

        for (sub in activeSubscriptions) {
            val file = File(rulesDir, "${sub.id}.txt")
            if (file.exists()) {
                try {
                    file.forEachLine { line -> parseRuleToDomain(line)?.let { newSet.add(it) } }
                } catch (_: Exception) {}
            }
        }

        // Add custom user rules
        val customRules = getCustomUserRules(context)
        if (customRules.isNotBlank()) {
            customRules.lineSequence().forEach { line ->
                parseRuleToDomain(line)?.let { newSet.add(it) }
            }
        }

        // Out-of-the-box fallback: load bundled asset rules if no subscriptions have downloaded files yet
        if (newSet.isEmpty()) {
            try {
                context.assets.open("petal_default_rules.txt").bufferedReader().useLines { lines ->
                    lines.forEach { line -> parseRuleToDomain(line)?.let { newSet.add(it) } }
                }
            } catch (_: Exception) {}
        }

        compiledRulesCache.clear()
        compiledRulesCache.addAll(newSet)
        if (invalidateEngineBlob) {
            rulesGeneration.incrementAndGet()
            invalidateCachedEngineBlob(context)
            runCatching { com.petal.browser.extensions.PetalBuiltInExtensionManager.pushBlockerRulesReload(context.applicationContext) }
        }
    }

    const val ENGINE_BLOB_FILE = "adblock_engine.blob"
    const val FIRST_PARTY_ENGINE_BLOB_FILE = "adblock_engine_fp.blob"

    private fun readBlobBase64(file: File): String? {
        if (!file.exists() || file.length() == 0L) return null
        return try {
            android.util.Base64.encodeToString(file.readBytes(), android.util.Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    fun getCachedEngineBlobBase64(context: Context): String? =
        readBlobBase64(File(context.filesDir, ENGINE_BLOB_FILE))

    fun getCachedFirstPartyEngineBlobBase64(context: Context): String? =
        readBlobBase64(File(context.filesDir, FIRST_PARTY_ENGINE_BLOB_FILE))

    /**
     * Saves the engine cache built by the extension.
     * @return false when the lists changed since [generation] was handed out (the blob is stale).
     */
    fun saveCachedEngineBlobBase64(
        context: Context,
        base64: String,
        firstPartyBase64: String? = null,
        generation: Long = rulesGeneration.get()
    ): Boolean {
        if (generation != rulesGeneration.get()) return false
        return try {
            File(context.filesDir, ENGINE_BLOB_FILE)
                .writeBytes(android.util.Base64.decode(base64, android.util.Base64.DEFAULT))
            val fpFile = File(context.filesDir, FIRST_PARTY_ENGINE_BLOB_FILE)
            if (firstPartyBase64.isNullOrEmpty()) {
                fpFile.delete()
            } else {
                fpFile.writeBytes(android.util.Base64.decode(firstPartyBase64, android.util.Base64.DEFAULT))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun invalidateCachedEngineBlob(context: Context) {
        try {
            File(context.filesDir, ENGINE_BLOB_FILE).delete()
            File(context.filesDir, FIRST_PARTY_ENGINE_BLOB_FILE).delete()
        } catch (_: Exception) {}
    }

    /** True when some enabled list must be skipped for first-party requests in Standard mode. */
    fun needsDistinctFirstPartyEngine(context: Context): Boolean =
        getSubscriptions(context).any { it.isEnabled && !isFirstPartyProtected(it.id) }

    private val HOSTS_LINE_REGEX = Regex("^(0\\.0\\.0\\.0|127\\.0\\.0\\.1)\\s+\\S+")

    /** Peter Lowe's list and similar are hosts files; the engine needs to be told the format. */
    internal fun looksLikeHostsFile(text: String): Boolean {
        var sampled = 0
        var hostsLines = 0
        for (line in text.lineSequence()) {
            val t = line.trim()
            if (t.isEmpty() || t.startsWith("#") || t.startsWith("!")) continue
            sampled++
            if (HOSTS_LINE_REGEX.containsMatchIn(t)) hostsLines++
            if (sampled >= 200) break
        }
        return hostsLines >= 5 && hostsLines * 10 >= sampled * 8
    }

    /** Every enabled list as the engine should receive it, with its format and first-party flag. */
    fun getCompiledRuleLists(context: Context): List<CompiledRuleList> {
        val rulesDir = getRulesDir(context)
        val result = ArrayList<CompiledRuleList>()

        for (sub in getSubscriptions(context).filter { it.isEnabled }) {
            val file = File(rulesDir, "${sub.id}.txt")
            if (!file.exists()) continue
            try {
                val text = file.readText()
                result.add(CompiledRuleList(text, looksLikeHostsFile(text), isFirstPartyProtected(sub.id)))
            } catch (_: Exception) {}
        }
        val custom = getCustomUserRules(context)
        if (custom.isNotBlank()) {
            result.add(CompiledRuleList(custom, false, true))
        }
        if (result.isEmpty()) {
            for (asset in listOf("petal_default_rules.txt", "uassets_advanced_filters.txt")) {
                try {
                    context.assets.open(asset).bufferedReader().use {
                        result.add(CompiledRuleList(it.readText(), false, true))
                    }
                } catch (_: Exception) {}
            }
        }
        return result
    }

    fun getLastUpdatedVersion(context: Context): Long {
        return getSubscriptions(context).maxOfOrNull { it.lastUpdatedMs } ?: 0L
    }

    private val DOMAIN_REGEX = Regex("^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+$")

    // Request-type / party options that do not narrow a rule to specific sites.
    private val SAFE_RULE_OPTIONS = setOf(
        "third-party", "3p", "important", "all", "script", "image", "xmlhttprequest", "xhr",
        "subdocument", "media", "ping", "other", "font", "stylesheet", "popup"
    )

    /**
     * Reduces one filter-list line to a blockable host, or null when the line cannot be
     * honoured at domain granularity. Handles hosts files, bare domains and Adblock-style
     * `||domain^` network rules (including the common `$third-party,script` option tails,
     * which the previous parser left attached to the domain so those rules never matched).
     * Exception rules (`@@`), cosmetic rules (`##`, `#@#`, ...) and path/regex rules are skipped.
     */
    internal fun parseRuleToDomain(raw: String): String? {
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith("!") || line.startsWith("#") || line.startsWith("[")) return null
        if (line.startsWith("@@")) return null
        if (line.contains("##") || line.contains("#@#") || line.contains("#?#") || line.contains("#$#")) return null

        // hosts-file format: "0.0.0.0 example.com"
        val ws = line.indexOfFirst { it.isWhitespace() }
        if (ws > 0) {
            val first = line.substring(0, ws)
            val second = line.substring(ws).trim().takeWhile { !it.isWhitespace() }.lowercase()
            return if ((first == "0.0.0.0" || first == "127.0.0.1") && DOMAIN_REGEX.matches(second)) second else null
        }

        var rule = line
        val dollar = rule.lastIndexOf('$')
        if (dollar >= 0) {
            val options = rule.substring(dollar + 1).split(',').map { it.trim().lowercase() }
            if (options.any { it !in SAFE_RULE_OPTIONS }) return null
            rule = rule.substring(0, dollar)
        }

        if (rule.startsWith("||")) rule = rule.substring(2)
        rule = rule.removeSuffix("^").removeSuffix(".")
        val candidate = rule.lowercase()
        return if (DOMAIN_REGEX.matches(candidate)) candidate else null
    }

    // True when [url] refers to the same list as an existing subscription.
    private fun sameListUrl(a: String, b: String): Boolean =
        a.trim().trimEnd('/').equals(b.trim().trimEnd('/'), ignoreCase = true)

    fun findSubscriptionByUrl(context: Context, url: String): PetalFilterSubscription? =
        getSubscriptions(context).firstOrNull { sameListUrl(it.url, url) }

    /**
     * Returns the subscription for [url], adding it (enabled) when it is not there yet.
     * Lets other catalogs (the Browser Store) share this manager as the single source of
     * truth instead of keeping a parallel, unread preference.
     */
    fun ensureSubscription(
        context: Context,
        id: String,
        name: String,
        description: String,
        url: String
    ): PetalFilterSubscription {
        findSubscriptionByUrl(context, url)?.let { return it }
        val current = getSubscriptions(context).toMutableList()
        val sub = PetalFilterSubscription(
            id = id,
            name = name,
            description = description,
            url = url,
            isEnabled = false,
            isCustom = false
        )
        current.add(sub)
        saveSubscriptions(context, current)
        return sub
    }

    /**
     * Downloads a single list (the one the user just enabled) and reloads the active rule set.
     * Returns the number of rules cached, or -1 if another update is already running.
     */
    suspend fun updateSubscription(context: Context, id: String): Int = withContext(Dispatchers.IO) {
        if (!isUpdating.compareAndSet(false, true)) return@withContext -1
        try {
            val current = getSubscriptions(context).toMutableList()
            val index = current.indexOfFirst { it.id == id }
            if (index == -1) return@withContext 0
            val sub = current[index]
            val cachedFile = File(getRulesDir(context), "${sub.id}.txt")
            // A missing cache file must not be satisfied by a 304 from a stale ETag.
            val etag = if (cachedFile.exists()) sub.etag else null
            val (newEtag, ruleCount) = fetchAndCacheList(sub.url, cachedFile, etag)
            val total = if (ruleCount > 0) ruleCount else countRulesInFile(cachedFile)
            if (total > 0) {
                current[index] = sub.copy(
                    rulesCount = total,
                    lastUpdatedMs = System.currentTimeMillis(),
                    etag = newEtag ?: sub.etag
                )
                saveSubscriptions(context, current)
            }
            reloadActiveRules(context)
            total
        } finally {
            isUpdating.set(false)
        }
    }

    fun isDomainInActiveSubscriptions(domain: String): Boolean {
        if (domain.isBlank() || compiledRulesCache.isEmpty()) return false
        val clean = domain.lowercase().removePrefix("www.")
        if (compiledRulesCache.contains(clean)) return true
        // Walk the parent domains (a.b.com -> b.com -> com) with O(1) set lookups instead of
        // scanning every rule on every request.
        var dot = clean.indexOf('.')
        while (dot >= 0 && dot < clean.length - 1) {
            if (compiledRulesCache.contains(clean.substring(dot + 1))) return true
            dot = clean.indexOf('.', dot + 1)
        }
        return false
    }
}

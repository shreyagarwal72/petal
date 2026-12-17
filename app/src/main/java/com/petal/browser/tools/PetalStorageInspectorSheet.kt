package com.petal.browser.tools

import androidx.compose.animation.AnimatedVisibility
import com.petal.browser.ui.theme.PetalText
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import com.petal.browser.ui.kit.TextField
import com.petal.browser.ui.kit.IconButton
import com.petal.browser.ui.kit.FilledTonalButton
import com.petal.browser.ui.kit.Button
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.petal.browser.R
import com.petal.browser.haptics.PetalHapticEngine
import com.petal.browser.ui.containment.PetalGroupListRow
import com.petal.browser.ui.containment.PetalSheet
import com.petal.browser.ui.containment.petalGroupPositionFor

/**
 * StorageItem
 * Represents an inspected Cookie or WebStorage key-value item.
 */
data class StorageItem(
    val key: String,
    val value: String,
    val domain: String = "",
    val path: String = "/",
    val isSecure: Boolean = false,
    val isHttpOnly: Boolean = false
)

enum class StorageType(val label: String) {
    COOKIES("Cookies"),
    LOCAL_STORAGE("localStorage"),
    SESSION_STORAGE("sessionStorage")
}

/**
 * PetalStorageInspectorSheet
 * Material 3 Expressive Site Data & Cookie Inspector.
 * Lets users inspect, copy, filter, and purge cookies and local storage
 * per site directly from mobile.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetalStorageInspectorSheet(
    domain: String,
    onExecuteJavascript: (String, (String?) -> Unit) -> Unit,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedType by remember { mutableStateOf(StorageType.COOKIES) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val cookieItems = remember { mutableStateListOf<StorageItem>() }
    val localStorageItems = remember { mutableStateListOf<StorageItem>() }
    val sessionStorageItems = remember { mutableStateListOf<StorageItem>() }

    fun refreshData() {
        isLoading = true
        cookieItems.clear()
        localStorageItems.clear()
        sessionStorageItems.clear()

        // 1. Fetch document.cookie
        onExecuteJavascript("document.cookie") { result ->
            val unquoted = result?.trim('"', '\'') ?: ""
            if (unquoted.isNotBlank() && unquoted != "null") {
                val pairs = unquoted.split(';')
                pairs.forEach { pair ->
                    val eq = pair.indexOf('=')
                    if (eq > 0) {
                        val k = pair.substring(0, eq).trim()
                        val v = pair.substring(eq + 1).trim()
                        cookieItems.add(StorageItem(key = k, value = v, domain = domain))
                    }
                }
            }
        }

        // 2. Fetch localStorage
        onExecuteJavascript("JSON.stringify(Object.entries(localStorage));") { result ->
            try {
                val decoded = org.json.JSONTokener(result ?: "[]").nextValue()
                val jsonArr = when (decoded) {
                    is org.json.JSONArray -> decoded
                    is String -> org.json.JSONArray(decoded)
                    else -> org.json.JSONArray("[]")
                }
                for (i in 0 until jsonArr.length()) {
                    val entry = jsonArr.getJSONArray(i)
                    localStorageItems.add(StorageItem(key = entry.getString(0), value = entry.getString(1)))
                }
            } catch (_: Exception) {}
        }

        // 3. Fetch sessionStorage
        onExecuteJavascript("JSON.stringify(Object.entries(sessionStorage));") { result ->
            try {
                val decoded = org.json.JSONTokener(result ?: "[]").nextValue()
                val jsonArr = when (decoded) {
                    is org.json.JSONArray -> decoded
                    is String -> org.json.JSONArray(decoded)
                    else -> org.json.JSONArray("[]")
                }
                for (i in 0 until jsonArr.length()) {
                    val entry = jsonArr.getJSONArray(i)
                    sessionStorageItems.add(StorageItem(key = entry.getString(0), value = entry.getString(1)))
                }
            } catch (_: Exception) {}
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    val activeList = when (selectedType) {
        StorageType.COOKIES -> cookieItems
        StorageType.LOCAL_STORAGE -> localStorageItems
        StorageType.SESSION_STORAGE -> sessionStorageItems
    }

    val filteredList = remember(activeList.size, searchQuery, selectedType) {
        if (searchQuery.isBlank()) activeList else activeList.filter {
            it.key.contains(searchQuery, ignoreCase = true) || it.value.contains(searchQuery, ignoreCase = true)
        }
    }

    PetalSheet(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Site Storage & Cookies",
                        style = PetalText.sheetTitle
                    )
                    Text(
                        text = domain,
                        style = PetalText.pageSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                FilledTonalButton(
                    onClick = {
                        refreshData()
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh")
                }
            }

            Spacer(Modifier.height(14.dp))

            // Storage Tabs (Cookies, localStorage, sessionStorage)
            PrimaryTabRow(
                selectedTabIndex = selectedType.ordinal,
                containerColor = androidx.compose.ui.graphics.Color.Transparent
            ) {
                StorageType.values().forEach { type ->
                    Tab(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        text = {
                            val count = when (type) {
                                StorageType.COOKIES -> cookieItems.size
                                StorageType.LOCAL_STORAGE -> localStorageItems.size
                                StorageType.SESSION_STORAGE -> sessionStorageItems.size
                            }
                            Text("${type.label} ($count)", style = PetalText.tabLabel)
                        }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Filter Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Filter ${selectedType.label}…") },
                leadingIcon = { Icon(Icons.Rounded.FilterList, null, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Rounded.Clear, stringResource(R.string.ui_clear)) }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            // Storage items list
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLoading) "Reading storage data…" else "No entries found in ${selectedType.label}",
                        style = PetalText.emptyState,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(filteredList, key = { _, item -> "${selectedType.name}_${item.key}" }) { index, item ->
                        PetalGroupListRow(
                            position = petalGroupPositionFor(index, filteredList.size),
                            onClick = {
                                clipboardManager.setText(AnnotatedString("${item.key}=${item.value}"))
                            },
                            leading = {
                                Box(
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (selectedType == StorageType.COOKIES) Icons.Rounded.Cookie else Icons.Rounded.Storage,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            content = {
                                Text(item.key, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                Text(item.value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis, fontFamily = FontFamily.Monospace)
                            },
                            trailing = {
                                IconButton(
                                    onClick = {
                                        // Purge item using proper JS string quoting
                                        val quotedKey = org.json.JSONObject.quote(item.key)
                                        when (selectedType) {
                                            StorageType.COOKIES -> {
                                                onExecuteJavascript("document.cookie = $quotedKey + '=; expires=Thu, 01 Jan 1970 00:00:00 UTC; path=/;';") {
                                                    refreshData()
                                                }
                                            }
                                            StorageType.LOCAL_STORAGE -> {
                                                onExecuteJavascript("localStorage.removeItem($quotedKey);") {
                                                    refreshData()
                                                }
                                            }
                                            StorageType.SESSION_STORAGE -> {
                                                onExecuteJavascript("sessionStorage.removeItem($quotedKey);") {
                                                    refreshData()
                                                }
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Purge All For Site Button (DOM storage + Gecko HTTP cache/IndexedDB/HttpOnly cookies)
            Button(
                onClick = {
                    com.petal.browser.unit.PetalCacheManager.clearSiteData(
                        context = context,
                        host = domain,
                        includeCookies = true,
                        includePermissions = false
                    )
                    onExecuteJavascript("""
                        (function() {
                            try { localStorage.clear(); } catch (e) {}
                            try { sessionStorage.clear(); } catch (e) {}
                            var cookies = document.cookie.split(";");
                            for (var i = 0; i < cookies.length; i++) {
                                var cookie = cookies[i];
                                var eqPos = cookie.indexOf("=");
                                var name = eqPos > -1 ? cookie.substr(0, eqPos).trim() : cookie.trim();
                                document.cookie = name + "=;expires=Thu, 01 Jan 1970 00:00:00 GMT;path=/";
                            }
                        })();
                    """.trimIndent()) {
                        refreshData()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            ) {
                Icon(Icons.Rounded.DeleteForever, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Clear All Site Data (${domain})", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }
    }
}

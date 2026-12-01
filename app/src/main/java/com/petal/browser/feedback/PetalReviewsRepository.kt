// SPDX-License-Identifier: GPL-3.0-or-later
package com.petal.browser.feedback

import android.content.Context
import com.petal.browser.BuildConfig
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.Instant

/**
 * Ratings & reviews backed by Firebase (free Spark plan) over plain REST, so the app
 * needs no Firebase SDK or google-services plugin. Shares the `reviews` collection with
 * the website (site/reviews.js). Each install signs in anonymously and owns the
 * single document reviews/{uid}. Access rules live in /firebase/firestore.rules.
 */
data class PetalReview(
    val id: String,
    val rating: Int,
    val name: String,
    val text: String,
    val source: String,
    val appVersion: String,
    val updatedAt: Instant?,
)

data class PetalReviewSummary(val count: Int, val average: Double, val perStar: Map<Int, Int>)

class PetalReviewsException(message: String) : Exception(message)

class PetalReviewsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("petal_reviews", Context.MODE_PRIVATE)
    private val apiKey = BuildConfig.FIREBASE_API_KEY
    private val projectId = BuildConfig.FIREBASE_PROJECT_ID
    private val docsBase get() = "https://firestore.googleapis.com/v1/projects/$projectId/databases/(default)/documents"

    private var idToken: String? = null
    private var tokenExpiry: Long = 0
    val isConfigured: Boolean get() = apiKey.isNotBlank() && projectId.isNotBlank()
    val uid: String? get() = prefs.getString(KEY_UID, null)

    // ---------------- Auth (anonymous) ----------------

    private suspend fun token(): String {
        idToken?.let { if (System.currentTimeMillis() < tokenExpiry) return it }
        val refresh = prefs.getString(KEY_REFRESH, null)
        val json = if (refresh != null) {
            runCatching {
                http(
                    "POST", "https://securetoken.googleapis.com/v1/token?key=$apiKey",
                    "grant_type=refresh_token&refresh_token=" + URLEncoder.encode(refresh, "UTF-8"),
                    contentType = "application/x-www-form-urlencoded",
                ).also {
                    it.addProperty("idToken", it["id_token"].asString)
                    it.addProperty("refreshToken", it["refresh_token"].asString)
                    it.addProperty("localId", it["user_id"].asString)
                    it.addProperty("expiresIn", it["expires_in"].asString)
                }
            }.getOrNull()
        } else null
        val auth = json ?: http(
            "POST", "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$apiKey",
            """{"returnSecureToken":true}""",
        )
        prefs.edit()
            .putString(KEY_REFRESH, auth["refreshToken"].asString)
            .putString(KEY_UID, auth["localId"].asString)
            .apply()
        val t = auth["idToken"].asString
        idToken = t
        tokenExpiry = System.currentTimeMillis() + (auth["expiresIn"].asString.toLong() - 60) * 1000
        return t
    }

    // ---------------- Reads ----------------

    suspend fun summary(): PetalReviewSummary = withContext(Dispatchers.IO) {
        fun agg(star: Int?): JsonObject {
            val sq = JsonObject().apply {
                add("from", JsonArray().apply { add(JsonObject().apply { addProperty("collectionId", "reviews") }) })
                if (star != null) add("where", JsonParser.parseString(
                    """{"fieldFilter":{"field":{"fieldPath":"rating"},"op":"EQUAL","value":{"integerValue":"$star"}}}"""))
            }
            val aggs = if (star == null)
                """[{"alias":"n","count":{}},{"alias":"avg","avg":{"field":{"fieldPath":"rating"}}}]"""
            else """[{"alias":"n","count":{}}]"""
            val body = JsonObject().apply {
                add("structuredAggregationQuery", JsonObject().apply {
                    add("structuredQuery", sq); add("aggregations", JsonParser.parseString(aggs))
                })
            }
            val arr = httpRaw("POST", "$docsBase:runAggregationQuery", body.toString()).let { JsonParser.parseString(it).asJsonArray }
            return arr[0].asJsonObject["result"].asJsonObject["aggregateFields"].asJsonObject
        }
        val all = agg(null)
        val n = all["n"].asJsonObject["integerValue"].asString.toInt()
        val avg = all["avg"]?.asJsonObject?.get("doubleValue")?.asDouble ?: 0.0
        val per = (1..5).associateWith { s -> agg(s)["n"].asJsonObject["integerValue"].asString.toInt() }
        PetalReviewSummary(n, avg, per)
    }

    /** Returns a page of reviews (newest first) plus the cursor for the next page. */
    suspend fun list(pageSize: Int = 20, after: Instant? = null): List<PetalReview> = withContext(Dispatchers.IO) {
        val q = StringBuilder("""{"structuredQuery":{"from":[{"collectionId":"reviews"}],""")
        q.append(""""orderBy":[{"field":{"fieldPath":"updatedAt"},"direction":"DESCENDING"}],""")
        if (after != null) q.append(""""startAt":{"values":[{"timestampValue":"$after"}],"before":false},""")
        q.append(""""limit":$pageSize}}""")
        val arr = JsonParser.parseString(httpRaw("POST", "$docsBase:runQuery", q.toString())).asJsonArray
        arr.mapNotNull { it.asJsonObject["document"]?.asJsonObject?.let(::parse) }
    }

    suspend fun myReview(): PetalReview? = withContext(Dispatchers.IO) {
        val t = token()
        try { parse(http("GET", "$docsBase/reviews/${uid}", null, t)) }
        catch (e: PetalReviewsException) { if (e.message == "404") null else throw e }
    }

    // ---------------- Writes ----------------

    suspend fun save(rating: Int, name: String, text: String, isUpdate: Boolean) = withContext(Dispatchers.IO) {
        val t = token()
        val fields = JsonObject().apply {
            add("rating", JsonObject().apply { addProperty("integerValue", rating.coerceIn(1, 5).toString()) })
            add("name", str(name.trim().take(40)))
            add("text", str(text.trim().take(1000)))
            add("source", str("app"))
            add("appVersion", str(BuildConfig.VERSION_NAME.take(20)))
        }
        val transforms = JsonArray().apply {
            add(JsonParser.parseString("""{"fieldPath":"updatedAt","setToServerValue":"REQUEST_TIME"}"""))
            if (!isUpdate) add(JsonParser.parseString("""{"fieldPath":"createdAt","setToServerValue":"REQUEST_TIME"}"""))
        }
        val write = JsonObject().apply {
            add("update", JsonObject().apply {
                addProperty("name", "projects/$projectId/databases/(default)/documents/reviews/$uid"); add("fields", fields)
            })
            if (isUpdate) {
                add("updateMask", JsonParser.parseString("""{"fieldPaths":["rating","name","text","source","appVersion"]}"""))
                add("currentDocument", JsonParser.parseString("""{"exists":true}"""))
            } else add("currentDocument", JsonParser.parseString("""{"exists":false}"""))
            add("updateTransforms", transforms)
        }
        val body = JsonObject().apply { add("writes", JsonArray().apply { add(write) }) }
        http("POST", "$docsBase:commit", body.toString(), t)
        Unit
    }

    suspend fun delete() = withContext(Dispatchers.IO) {
        val t = token()
        httpRaw("DELETE", "$docsBase/reviews/$uid", null, t)
        Unit
    }

    // ---------------- Helpers ----------------

    private fun str(v: String) = JsonObject().apply { addProperty("stringValue", v) }

    private fun parse(doc: JsonObject): PetalReview? {
        val f = doc["fields"]?.asJsonObject ?: return null
        fun s(k: String) = f[k]?.asJsonObject?.get("stringValue")?.asString ?: ""
        return PetalReview(
            id = doc["name"].asString.substringAfterLast('/'),
            rating = f["rating"]?.asJsonObject?.get("integerValue")?.asString?.toIntOrNull() ?: return null,
            name = s("name"), text = s("text"), source = s("source"), appVersion = s("appVersion"),
            updatedAt = f["updatedAt"]?.asJsonObject?.get("timestampValue")?.asString?.let { runCatching { Instant.parse(it) }.getOrNull() },
        )
    }

    private fun http(method: String, url: String, body: String?, bearer: String? = null, contentType: String = "application/json"): JsonObject =
        JsonParser.parseString(httpRaw(method, url, body, bearer, contentType).ifBlank { "{}" }).asJsonObject

    private fun httpRaw(method: String, url: String, body: String?, bearer: String? = null, contentType: String = "application/json"): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15_000; c.readTimeout = 15_000
        bearer?.let { c.setRequestProperty("Authorization", "Bearer $it") }
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", contentType)
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        if (code !in 200..299) {
            c.errorStream?.close()
            throw PetalReviewsException(code.toString())
        }
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    companion object {
        private const val KEY_REFRESH = "refresh_token"
        private const val KEY_UID = "uid"
    }
}

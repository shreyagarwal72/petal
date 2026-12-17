package com.petal.browser.feedback

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Reviews
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.petal.browser.ui.components.PetalSpring
import com.petal.browser.ui.containment.PetalSheet
import com.petal.browser.ui.containment.PetalSheetCard
import com.petal.browser.ui.containment.PetalSheetHeader
import com.petal.browser.ui.containment.PetalSheetSectionLabel
import com.petal.browser.ui.containment.isLiquidGlassEnabled
import com.petal.browser.ui.containment.petalGroupSurfaceColor
import com.petal.browser.ui.containment.petalSheetSurface
import com.petal.browser.ui.kit.Button
import com.petal.browser.ui.kit.TextButton
import com.petal.browser.ui.kit.TextField
import com.petal.browser.ui.theme.ExpressiveButtonShape
import com.petal.browser.ui.theme.PetalText
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Public ratings & reviews, shared with the website's /reviews page (Firebase, free Spark plan).
 * Anyone can read; each install posts one review anonymously and can edit or delete it.
 * Rules live in /firebase/firestore.rules.
 */
@Composable
fun PetalReviewsSheet(
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { PetalReviewsRepository(context) }
    val cs = MaterialTheme.colorScheme
    val isGlass = isLiquidGlassEnabled("sp_liquid_glass_containments")

    var summary by remember { mutableStateOf<PetalReviewSummary?>(null) }
    val reviews = remember { mutableStateListOf<PetalReview>() }
    var mine by remember { mutableStateOf<PetalReview?>(null) }
    var rating by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var canLoadMore by remember { mutableStateOf(false) }

    suspend fun refresh() {
        error = null
        try {
            summary = repo.summary()
            val page = repo.list()
            reviews.clear(); reviews.addAll(page); canLoadMore = page.size == 20
            mine = repo.myReview()
            mine?.let { rating = it.rating; name = it.name; text = it.text }
        } catch (_: Exception) {
            error = "Couldn't reach the reviews server. Check your connection."
        }
        loading = false
    }

    LaunchedEffect(Unit) { if (repo.isConfigured) refresh() else loading = false }

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = if (isGlass) petalGroupSurfaceColor() else cs.surfaceContainerHigh,
        unfocusedContainerColor = if (isGlass) petalGroupSurfaceColor() else cs.surfaceContainerHigh,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

    PetalSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PetalSheetHeader(
                title = "Ratings & reviews",
                subtitle = "Shared with my-petal-browser.vercel.app/reviews",
                leading = {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(ExpressiveButtonShape)
                            .background(cs.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Reviews, contentDescription = null, tint = cs.onPrimaryContainer, modifier = Modifier.size(28.dp))
                    }
                },
            )

            if (!repo.isConfigured) {
                PetalSheetCard(color = cs.errorContainer, contentPadding = PaddingValues(16.dp)) {
                    Text("Reviews aren't set up in this build yet.", style = PetalText.rowSubtitle, color = cs.onErrorContainer)
                }
                return@Column
            }

            error?.let { msg ->
                PetalSheetCard(color = cs.errorContainer, contentPadding = PaddingValues(16.dp)) {
                    Text(msg, style = PetalText.rowSubtitle, color = cs.onErrorContainer)
                    TextButton(onClick = { scope.launch { loading = true; refresh() } }) { Text("Retry", style = PetalText.button) }
                }
            }

            // Summary
            PetalSheetCard(color = cs.primaryContainer, contentPadding = PaddingValues(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(104.dp)) {
                        val s = summary
                        Text(
                            text = if (s == null || s.count == 0) "–" else "%.1f".format(s.average),
                            style = PetalText.pageTitle,
                            color = cs.onPrimaryContainer,
                        )
                        Text(
                            text = when {
                                loading -> "Loading…"
                                (s?.count ?: 0) == 1 -> "1 review"
                                else -> "${s?.count ?: 0} reviews"
                            },
                            style = PetalText.caption,
                            color = cs.onPrimaryContainer,
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (5 downTo 1).forEach { star ->
                            val s = summary
                            val c = s?.perStar?.get(star) ?: 0
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("$star", style = PetalText.badge, color = cs.onPrimaryContainer)
                                LinearProgressIndicator(
                                    progress = { if (s == null || s.count == 0) 0f else c.toFloat() / s.count },
                                    modifier = Modifier.weight(1f).height(8.dp),
                                    color = cs.primary,
                                    trackColor = cs.onPrimaryContainer.copy(alpha = 0.15f),
                                )
                            }
                        }
                    }
                }
            }

            // Your review
            PetalSheetCard(color = cs.surfaceContainerHighest, contentPadding = PaddingValues(14.dp)) {
                PetalSheetSectionLabel(if (mine != null) "Your review" else "Rate Petal", modifier = Modifier.padding(0.dp))
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { star ->
                        val active = star <= rating
                        val bg by animateColorAsState(
                            if (active) cs.primaryContainer else cs.surfaceContainerHigh,
                            PetalSpring.quick(), label = "rv_star_$star",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .petalSheetSurface(
                                    shape = ExpressiveButtonShape,
                                    color = bg,
                                    onClick = { rating = star },
                                    role = Role.Button,
                                    sheen = if (active) 0.55f else 0.25f,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (active) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$star stars",
                                tint = if (active) cs.primary else cs.onSurfaceVariant,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = name,
                    onValueChange = { name = it.take(40) },
                    label = { Text("Name (optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    glass = false,
                )
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = text,
                    onValueChange = { text = it.take(1000) },
                    label = { Text("Review") },
                    placeholder = { Text("What do you like? What should improve?") },
                    supportingText = { Text("${text.length}/1000") },
                    minLines = 3,
                    maxLines = 6,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    glass = false,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !busy && rating > 0,
                        onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    repo.save(rating, name, text, isUpdate = mine != null)
                                    onMessage(if (mine != null) "Review updated" else "Thanks for your review!")
                                    refresh()
                                } catch (e: PetalReviewsException) {
                                    onMessage(
                                        when {
                                            e.message != "403" -> "Couldn't save review"
                                            mine != null -> "Wait 30 seconds between edits"
                                            else -> "Almost there! Wait a minute and try again"
                                        },
                                    )
                                } catch (_: Exception) {
                                    onMessage("Couldn't save review")
                                }
                                busy = false
                            }
                        },
                    ) { Text(if (mine != null) "Update" else "Post review", style = PetalText.button) }
                    if (mine != null) {
                        TextButton(
                            enabled = !busy,
                            onClick = {
                                scope.launch {
                                    busy = true
                                    try {
                                        repo.delete()
                                        mine = null; rating = 0; name = ""; text = ""
                                        onMessage("Review deleted")
                                        refresh()
                                    } catch (_: Exception) {
                                        onMessage("Couldn't delete review")
                                    }
                                    busy = false
                                }
                            },
                        ) { Text("Delete", style = PetalText.button) }
                    }
                }
                Text(
                    "No account needed. Reviews are public and also appear on Petal's website.",
                    style = PetalText.caption,
                    color = cs.onSurfaceVariant,
                )
            }

            // Latest reviews
            PetalSheetSectionLabel("Latest reviews", modifier = Modifier.padding(top = 4.dp))
            if (!loading && reviews.isEmpty() && error == null) {
                Text("No reviews yet. Be the first!", style = PetalText.emptyState, color = cs.onSurfaceVariant)
            }
            reviews.forEach { r ->
                ReviewCard(
                    review = r,
                    isMine = r.id == repo.uid,
                    onReport = {
                        val body = "Review ID: ${r.id}\nRating: ${r.rating}\nName: ${r.name}\n\n${r.text}\n\nReason:"
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                            putExtra(Intent.EXTRA_EMAIL, arrayOf(PetalFeedbackManager.SUPPORT_EMAIL))
                            putExtra(Intent.EXTRA_SUBJECT, "Report Petal review")
                            putExtra(Intent.EXTRA_TEXT, body)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }.onFailure { onMessage("No email app found") }
                    },
                )
            }
            if (canLoadMore) {
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        scope.launch {
                            runCatching { repo.list(after = reviews.lastOrNull()?.updatedAt) }.onSuccess { page ->
                                reviews.addAll(page.filter { n -> reviews.none { o -> o.id == n.id } })
                                canLoadMore = page.size == 20
                            }
                        }
                    },
                ) { Text("Load more", style = PetalText.button) }
            }
        }
    }
}

private val reviewDateFmt = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withZone(ZoneId.systemDefault())

@Composable
private fun ReviewCard(review: PetalReview, isMine: Boolean, onReport: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    PetalSheetCard(
        color = if (isMine) cs.secondaryContainer else cs.surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = review.name.ifBlank { "Anonymous" } + if (isMine) " (you)" else "",
                style = PetalText.listItemTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "★".repeat(review.rating) + "☆".repeat(5 - review.rating),
                style = PetalText.badge,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = listOfNotNull(
                if (review.source == "app") "From the app" else "From the web",
                review.appVersion.takeIf { it.isNotBlank() }?.let { "v$it" },
                review.updatedAt?.let { reviewDateFmt.format(it) },
            ).joinToString(" · "),
            style = PetalText.listItemMeta,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (review.text.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = review.text,
                style = PetalText.cardBody,
                maxLines = 12,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!isMine) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Box(
                    modifier = Modifier
                        .petalSheetSurface(shape = CircleShape, color = Color.Transparent, onClick = onReport, sheen = 0f)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Text("Report", style = PetalText.caption, color = cs.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

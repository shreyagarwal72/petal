/*
 * Copyright (C) 2026 Petal Browser
 * Adapted from Zenith (https://github.com/1372Slash/Zenith), licensed under GPL-3.0.
 */
package com.petal.browser.account

import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import com.petal.browser.R
import com.petal.browser.ui.kit.PetalIcons
import com.petal.browser.ui.theme.PetalText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private val ProfileHeroSunTopOffset = 136.dp
private const val PROFILE_SUN_SCALE = 1.48f
private const val PROFILE_SUN_VALLEY_RATIO = 0.44f
private const val PROFILE_HERO_CONTENT_RISE = 0.85f
private val ProfileHeroContentPadding = 24.dp
private val ProfileHeroContentGap = 12.dp
private const val PROFILE_SUN_ROTATION_MILLIS = 36000

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetalProfileHero(
    userName: String,
    userBio: String,
    avatarUri: String?,
    bannerUri: String?,
    level: Int,
    levelTitle: String,
    isEditing: Boolean,
    onToggleEdit: () -> Unit,
    onEditName: () -> Unit,
    onEditBio: () -> Unit,
    onAvatarClick: () -> Unit,
    onBannerClick: () -> Unit,
    onDeleteAvatar: () -> Unit,
    onDeleteBanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    val animScale = remember(context) {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        } catch (_: Exception) {
            1f
        }
    }
    val rotationEnabled = isResumed && animScale > 0f

    val backgroundColor = MaterialTheme.colorScheme.background
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val sunTop = statusBarTop + ProfileHeroSunTopOffset

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val sunSize = maxWidth * PROFILE_SUN_SCALE
        val contentHalfWidth = (maxWidth / 2f) - ProfileHeroContentPadding
        val valleyRadius = sunSize * PROFILE_SUN_VALLEY_RATIO
        val arcDrop = sqrt(
            (valleyRadius.value * valleyRadius.value -
                contentHalfWidth.value * contentHalfWidth.value).coerceAtLeast(0f)
        )
        val contentTop =
            (sunTop + (sunSize / 2f - arcDrop.dp + ProfileHeroContentGap) * PROFILE_HERO_CONTENT_RISE - 26.dp)
                .coerceAtLeast(0.dp)
        val bannerHeight = sunTop + sunSize / 2f

        val infiniteTransition = rememberInfiniteTransition(label = "profileSunRotation")
        val sunAngle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = PROFILE_SUN_ROTATION_MILLIS,
                    easing = LinearEasing
                )
            ),
            label = "profileSunAngle"
        )
        val rotation = if (rotationEnabled) sunAngle else 0f

        // Banner background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .clickable(enabled = isEditing, onClick = onBannerClick)
        ) {
            if (!bannerUri.isNullOrBlank()) {
                Image(
                    painter = rememberAsyncImagePainter(Uri.parse(bannerUri)),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                )
            }

            // Rotating sun cutout in background color
            Canvas(
                modifier = Modifier
                    .size(sunSize)
                    .align(Alignment.TopCenter)
                    .offset(y = sunTop)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f
                val innerR = outerR * 0.88f
                val rays = 16
                val path = Path()
                for (i in 0 until rays * 2) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = (i * PI / rays).toFloat()
                    val x = center.x + r * cos(angle)
                    val y = center.y + r * sin(angle)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                rotate(degrees = rotation, pivot = center) {
                    drawPath(path = path, color = backgroundColor)
                }
            }

            // Edit toggle button in top-right
            FilledTonalIconButton(
                onClick = onToggleEdit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = statusBarTop + 12.dp, end = 16.dp)
                    .size(40.dp),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                )
            ) {
                Icon(
                    imageVector = if (isEditing) PetalIcons.Check else PetalIcons.Edit,
                    contentDescription = stringResource(R.string.profile_edit_toggle),
                    modifier = Modifier.size(PetalIcons.SizeSm)
                )
            }

            // Banner edit controls
            this@BoxWithConstraints.AnimatedVisibility(
                visible = isEditing,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = statusBarTop + 12.dp, start = 16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalIconButton(
                        onClick = onBannerClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = PetalIcons.AddPhotoAlternate,
                            contentDescription = stringResource(R.string.profile_edit_banner),
                            modifier = Modifier.size(PetalIcons.SizeSm)
                        )
                    }
                    if (!bannerUri.isNullOrBlank()) {
                        FilledTonalIconButton(
                            onClick = onDeleteBanner,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = PetalIcons.Delete,
                                contentDescription = stringResource(R.string.profile_remove_banner),
                                modifier = Modifier.size(PetalIcons.SizeSm)
                            )
                        }
                    }
                }
            }
        }

        // Foreground identity content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = contentTop, start = ProfileHeroContentPadding, end = ProfileHeroContentPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .clickable(enabled = isEditing, onClick = onAvatarClick),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 2.dp
                ) {
                    if (!avatarUri.isNullOrBlank()) {
                        Image(
                            painter = rememberAsyncImagePainter(Uri.parse(avatarUri)),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PetalIcons.Person,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (isEditing) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalIconButton(
                            onClick = onAvatarClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = PetalIcons.Edit,
                                contentDescription = stringResource(R.string.profile_edit_avatar),
                                modifier = Modifier.size(PetalIcons.SizeXs)
                            )
                        }
                        if (!avatarUri.isNullOrBlank()) {
                            FilledTonalIconButton(
                                onClick = onDeleteAvatar,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = PetalIcons.Delete,
                                    contentDescription = stringResource(R.string.profile_remove_avatar),
                                    modifier = Modifier.size(PetalIcons.SizeXs)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = userName.ifBlank { stringResource(R.string.profile_default_name) },
                    style = PetalText.pageTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isEditing) {
                    Spacer(Modifier.width(6.dp))
                    FilledTonalIconButton(
                        onClick = onEditName,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = PetalIcons.Edit,
                            contentDescription = stringResource(R.string.profile_edit_name),
                            modifier = Modifier.size(PetalIcons.SizeXs)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.profile_level_chip, level),
                        style = PetalText.badge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                if (levelTitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = levelTitle,
                            style = PetalText.badge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (userBio.isNotBlank() || isEditing) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = userBio.ifBlank { stringResource(R.string.profile_bio_empty) },
                        style = PetalText.pageSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isEditing) {
                        Spacer(Modifier.width(6.dp))
                        FilledTonalIconButton(
                            onClick = onEditBio,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = PetalIcons.Edit,
                                contentDescription = stringResource(R.string.profile_edit_bio),
                                modifier = Modifier.size(PetalIcons.SizeXs)
                            )
                        }
                    }
                }
            }
        }
    }
}

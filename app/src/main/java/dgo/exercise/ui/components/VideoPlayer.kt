package dgo.exercise.ui.components

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame
import androidx.media3.ui.compose.material3.buttons.MuteButton
import androidx.media3.ui.compose.material3.buttons.PlayPauseButton
import androidx.media3.ui.compose.material3.buttons.SeekBackButton
import androidx.media3.ui.compose.material3.buttons.SeekForwardButton
import androidx.media3.ui.compose.material3.indicator.PositionAndDurationText
import androidx.media3.ui.compose.material3.indicator.ProgressSlider
import dgo.exercise.Clip
import dgo.exercise.state.PreviewStatus

@kotlin.OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreviewPanel(
    status: PreviewStatus,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
        shape = RoundedCornerShape(32.dp),
        color = when (status) {
            is PreviewStatus.Failed -> colors.errorContainer
            is PreviewStatus.Ready -> colors.inverseSurface
            else -> colors.primaryContainer
        }
    ) {
        AnimatedContent(
            targetState = status,
            transitionSpec = {
                (fadeIn(effectsSpec) + scaleIn(spatialSpec, initialScale = 0.92f)) togetherWith
                    fadeOut(effectsSpec)
            },
            contentAlignment = Alignment.Center,
            label = "preview"
        ) { current ->
            when (current) {
                PreviewStatus.Idle -> Message("Choose a preview")

                is PreviewStatus.Checking -> Message("Getting ${current.clip.title}") {
                    LoadingIndicator(modifier = Modifier.size(56.dp))
                }

                is PreviewStatus.Ready -> VideoPlayer(current.clip, Modifier.fillMaxSize())

                is PreviewStatus.Failed -> Message("Could not load ${current.clip.title}") {
                    Button(onClick = onRetry) { Text("Try again") }
                }
            }
        }
    }
}

@Composable
private fun Message(text: String, extra: @Composable () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        extra()
    }
}

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(
    clip: Clip,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rawUri = remember(clip.video) {
        "android.resource://${context.packageName}/${clip.video}"
    }

    val player = remember(clip.id, rawUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(rawUri))
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    LifecycleStartEffect(player) {
        onStopOrDispose { player.pause() }
    }

    var showControls by remember { mutableStateOf(true) }

    Box(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) { showControls = !showControls }
    ) {
        // Video surface
        ContentFrame(
            player = player,
            modifier = Modifier.fillMaxSize()
        )

        // Interactive Material 3 Expressive overlay controls
        if (showControls) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
                    .padding(12.dp)
            ) {
                // Top bar: Clip title + Mute button
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = clip.title,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    FilledTonalIconButton(
                        onClick = {},
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                        )
                    ) {
                        MuteButton(player = player)
                    }
                }

                // Center playback controls: Seek Back, Play/Pause, Seek Forward
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f)
                    ) {
                        SeekBackButton(player = player)
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        PlayPauseButton(
                            player = player,
                            modifier = Modifier.size(56.dp)
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f)
                    ) {
                        SeekForwardButton(player = player)
                    }
                }

                // Bottom bar: Scrubbable ProgressSlider + Position/Duration
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    ProgressSlider(
                        player = player,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        PositionAndDurationText(player = player)
                    }
                }
            }
        }
    }
}

@kotlin.OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Preview
@Composable
private fun VideoPlayerPreview() {
    MaterialExpressiveTheme {
        PreviewPanel(status = PreviewStatus.Idle, onRetry = {})
    }
}
package dgo.exercise

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dgo.exercise.recommendations.Pick
import dgo.exercise.state.PreviewStatus
import dgo.exercise.ui.components.PreviewPanel
import dgo.exercise.utils.TimeBudget
import dgo.exercise.viewmodels.MainViewModel

@Composable
fun BeforeKickOffTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> darkColorScheme()
        else -> expressiveLightColorScheme()
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BeforeKickOffTheme {
                StarterScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StarterScreen(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme

    val activeClipId = when (val s = state.status) {
        is PreviewStatus.Checking -> s.clip.id
        is PreviewStatus.Ready -> s.clip.id
        is PreviewStatus.Failed -> s.clip.id
        PreviewStatus.Idle -> null
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.surface
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Expressive Hero Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "MATCH DAY WARM-UP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = colors.primary
                    )
                    Text(
                        text = "Before kick-off",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = colors.tertiaryContainer
                ) {
                    Text(
                        text = "${state.budget.duration} min",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onTertiaryContainer
                    )
                }
            }

            // 2. Time Budget Switch (top-level so Asha can switch immediately)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
            ) {
                TimeBudget.entries.forEachIndexed { index, timeBudget ->
                    val shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        TimeBudget.entries.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    }

                    ToggleButton(
                        checked = timeBudget == state.budget,
                        onCheckedChange = { if (it) viewModel.setBudget(timeBudget) },
                        modifier = Modifier.weight(1f),
                        shapes = shapes
                    ) {
                        Text(
                            text = "${timeBudget.duration} min left",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. Video Preview — expands smoothly once Asha taps a pick
            AnimatedVisibility(
                visible = state.status !is PreviewStatus.Idle,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                PreviewPanel(
                    status = state.status,
                    onRetry = {
                        (state.status as? PreviewStatus.Failed)?.let { viewModel.select(it.clip) }
                    }
                )
            }

            // 4. Ranked Picks (or Empty State)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Picks for you",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.recommendations.size} clips",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant
                    )
                }

                if (state.recommendations.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No clips fit your remaining time right now.",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant
                        )
                    }
                } else {
                    state.recommendations.forEachIndexed { index, pick ->
                        ExpressiveClipCard(
                            pick = pick,
                            isTopPick = index == 0,
                            isSelected = pick.clip.id == activeClipId,
                            onClick = { viewModel.select(pick.clip) }
                        )
                    }
                }
            }

            // 5. Gate Test Controls (kept intact, visually secondary)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gate:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurfaceVariant
                    )
                    FilterChip(
                        selected = state.slowNext,
                        onClick = { viewModel.setSlow(!state.slowNext) },
                        label = { Text("Slow next", fontWeight = FontWeight.Medium) },
                        shape = CircleShape
                    )
                    FilterChip(
                        selected = state.failNext,
                        onClick = { viewModel.setFail(!state.failNext) },
                        label = { Text("Fail next", fontWeight = FontWeight.Medium) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.errorContainer,
                            selectedLabelColor = colors.onErrorContainer
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveClipCard(
    pick: Pick,
    isTopPick: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val clip = pick.clip
    val colors = MaterialTheme.colorScheme
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.Dp>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<androidx.compose.ui.graphics.Color>()

    val cornerRadius by animateDpAsState(
        targetValue = if (isSelected) 32.dp else 20.dp,
        animationSpec = spatialSpec,
        label = "cardCorner"
    )
    val badgeCorner by animateDpAsState(
        targetValue = if (isSelected) 24.dp else 14.dp,
        animationSpec = spatialSpec,
        label = "badgeCorner"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) colors.primaryContainer else colors.surfaceContainer,
        animationSpec = effectsSpec,
        label = "cardColor"
    )
    val badgeColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.secondaryContainer,
        animationSpec = effectsSpec,
        label = "badgeColor"
    )
    val badgeTextColor by animateColorAsState(
        targetValue = if (isSelected) colors.onPrimary else colors.onSecondaryContainer,
        animationSpec = effectsSpec,
        label = "badgeTextColor"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isTopPick) {
                Text(
                    text = "TOP PICK • ${pick.reason}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) colors.onPrimaryContainer else colors.primary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(badgeCorner),
                    color = badgeColor,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = clip.id,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = badgeTextColor
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = clip.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isSelected) colors.onPrimaryContainer else colors.onSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetadataPill("${pick.minutesLeft} min left")
                        MetadataPill(clip.topic.replaceFirstChar { it.uppercase() })
                        MetadataPill(clip.language.uppercase())
                    }
                }
            }

            if (clip.watched > 0 && clip.minutes > 0) {
                LinearWavyProgressIndicator(
                    progress = { (clip.watched.toFloat() / clip.minutes).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surface
                )
            }
        }
    }
}

@Composable
private fun MetadataPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
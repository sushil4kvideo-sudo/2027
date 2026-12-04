package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccentPreset
import com.example.data.model.CardDensity
import com.example.data.model.SubjectProgressSummary
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.physicalDepth
import com.example.ui.components.pressScale
import com.example.ui.theme.LocalAppAppearance
import com.example.ui.theme.StagePracticeColor
import com.example.ui.theme.StageRevisionColor
import com.example.ui.theme.StageTheoryColor

private val GlassBlue = Color(0xFF087FF5)
private val GlassInk = Color(0xFF26354D)
private val GlassMuted = Color(0xFF697991)
private val GlassFace = Color(0xFFF0F5FF)
private val GlassShell = Color(0xFFE6EEFC)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SyllabusScreen(
    overallSummary: SubjectProgressSummary,
    subjectSummaries: List<SubjectProgressSummary>,
    syllabusYear: Int,
    accentPreset: AccentPreset,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onSubjectClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppAppearance.current
    val isCompact = appearance.cardDensity == CardDensity.COMPACT

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = 10.dp,
                vertical = if (isCompact) 7.dp else 9.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 15.dp)
        ) {
            item(key = "hero_banner") {
                StaggeredEntrance(index = 0) {
                    OverallHeroCard(
                        overallSummary = overallSummary,
                        syllabusYear = syllabusYear
                    )
                }
            }

            item(key = "subjects_header") {
                StaggeredEntrance(index = 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(width = 14.dp, height = 28.dp)
                                .physicalDepth(RoundedCornerShape(8.dp), depth = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF4F8FF),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.96f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 5.dp, height = 17.dp)
                                        .clip(CircleShape)
                                        .background(StageRevisionColor)
                                )
                            }
                        }
                        Text(
                            text = "SUBJECTS",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 3.4.sp,
                                fontSize = 22.sp
                            ),
                            color = GlassInk
                        )
                    }
                }
            }

            itemsIndexed(subjectSummaries, key = { _, item -> item.subjectId }) { index, summary ->
                StaggeredEntrance(index = index + 2) {
                    SubjectLargeCard(
                        summary = summary,
                        accentPreset = accentPreset,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        onClick = { onSubjectClick(summary.subjectId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OverallHeroCard(
    overallSummary: SubjectProgressSummary,
    syllabusYear: Int
) {
    val appearance = LocalAppAppearance.current
    val animatedProgress by animateFloatAsState(
        targetValue = overallSummary.progressFraction,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "overall_progress"
    )
    val outerShape = RoundedCornerShape(30.dp)
    val innerShape = RoundedCornerShape(25.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .physicalDepth(outerShape, depth = 8.dp),
        shape = outerShape,
        color = GlassShell.copy(alpha = 0.72f),
        border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.98f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .physicalDepth(innerShape, depth = 4.dp),
            shape = innerShape,
            color = GlassFace,
            border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.98f)),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF8FAFF).copy(alpha = 0.97f),
                                Color(0xFFEAF1FD).copy(alpha = 0.96f),
                                Color(0xFFF0F5FF).copy(alpha = 0.98f)
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = if (appearance.cardDensity == CardDensity.COMPACT) 11.dp else 13.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "NTA JEE MAIN $syllabusYear",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 1.35.sp
                            ),
                            color = GlassMuted
                        )
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = GlassBlue, fontWeight = FontWeight.ExtraBold)) {
                                    append("${overallSummary.completedChapters}/${overallSummary.totalChapters}")
                                }
                                withStyle(SpanStyle(color = GlassMuted, fontWeight = FontWeight.Bold)) {
                                    append(" CHAPTERS\nCOMPLETE")
                                }
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                lineHeight = 27.sp,
                                letterSpacing = 1.25.sp
                            ),
                            color = GlassInk
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    GlassProgressRing(
                        progress = overallSummary.progressFraction,
                        size = 82.dp
                    )
                }

                GlassProgressTrack(progress = animatedProgress)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeroStatChip(
                        label = "THEORY",
                        value = "${overallSummary.theoryDoneCount}/${overallSummary.totalChapters}",
                        color = StageTheoryColor,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatChip(
                        label = "PRACTICE",
                        value = "${overallSummary.practiceDoneCount}/${overallSummary.totalChapters}",
                        color = StagePracticeColor,
                        modifier = Modifier.weight(1f)
                    )
                    HeroStatChip(
                        label = "REVISION",
                        value = "${overallSummary.revisionDoneCount}/${overallSummary.totalChapters}",
                        color = StageRevisionColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = modifier.physicalDepth(shape, depth = 4.dp),
        color = Color(0xFFF8FAFF).copy(alpha = 0.96f),
        shape = shape,
        border = BorderStroke(1.15.dp, Color.White.copy(alpha = 0.99f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .heightIn(min = 61.dp)
                .padding(horizontal = 13.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.65.sp,
                    fontSize = 9.5.sp
                ),
                color = GlassMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    letterSpacing = (-0.5).sp
                ),
                color = color,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SubjectLargeCard(
    summary: SubjectProgressSummary,
    accentPreset: AccentPreset,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val animatedProgress by animateFloatAsState(
        targetValue = summary.progressFraction,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "subject_bar_${summary.subjectId}"
    )
    val outerShape = RoundedCornerShape(30.dp)
    val innerShape = RoundedCornerShape(25.dp)

    with(sharedTransitionScope) {
        Card(
            onClick = onClick,
            interactionSource = interactionSource,
            modifier = Modifier
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "subject_card_${summary.subjectId}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
                .pressScale(interactionSource)
                .fillMaxWidth()
                .physicalDepth(outerShape, depth = 8.dp)
                .testTag("subject_card_${summary.subjectId}"),
            shape = outerShape,
            colors = CardDefaults.cardColors(
                containerColor = GlassShell.copy(alpha = 0.72f)
            ),
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.99f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .physicalDepth(innerShape, depth = 4.dp),
                shape = innerShape,
                color = GlassFace,
                border = BorderStroke(1.1.dp, Color.White.copy(alpha = 0.99f)),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFF8FAFF).copy(alpha = 0.98f),
                                    Color(0xFFEAF1FD).copy(alpha = 0.96f),
                                    Color(0xFFF1F6FF).copy(alpha = 0.98f)
                                )
                            )
                        )
                        .padding(horizontal = 17.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = summary.subjectName.uppercase(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.7.sp
                                ),
                                color = GlassInk,
                                maxLines = 1
                            )
                            Text(
                                text = "${summary.completedChapters} OF ${summary.totalChapters} CHAPTERS COMPLETE",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.55.sp
                                ),
                                color = GlassMuted,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "THEORY ${summary.theoryDoneCount}/${summary.totalChapters}  •  PRACTICE ${summary.practiceDoneCount}/${summary.totalChapters}  •  REV ${summary.revisionDoneCount}/${summary.totalChapters}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = (-0.15).sp
                                ),
                                color = StagePracticeColor,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))
                        GlassProgressRing(
                            progress = summary.progressFraction,
                            size = 68.dp
                        )
                    }

                    GlassProgressTrack(progress = animatedProgress)
                }
            }
        }
    }
}

@Composable
private fun GlassProgressTrack(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFFB9C9DE), Color(0xFFD6E2F0), Color(0xFFCBD9EB))
                )
            )
            .border(0.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
    ) {
        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(GlassBlue)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 1.dp)
                .size(5.dp)
                .clip(CircleShape)
                .background(GlassBlue)
        )
    }
}

@Composable
private fun GlassProgressRing(
    progress: Float,
    size: androidx.compose.ui.unit.Dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "glass_ring_progress"
    )
    val label = "${(animatedProgress * 100f).toInt()}%"
    Box(
        modifier = Modifier
            .size(size)
            .physicalDepth(CircleShape, depth = 4.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFF0F5FD),
                        Color(0xFFD7E2F1)
                    )
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.98f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val inset = this.size.width * 0.19f
            val diameter = this.size.width - inset * 2f
            drawCircle(
                color = Color(0xFFC7D5E9).copy(alpha = 0.88f),
                radius = diameter * 0.5f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = GlassBlue,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(diameter, diameter),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = stroke,
                        cap = StrokeCap.Round
                    )
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                letterSpacing = (-0.5).sp
            ),
            color = GlassInk
        )
    }
}

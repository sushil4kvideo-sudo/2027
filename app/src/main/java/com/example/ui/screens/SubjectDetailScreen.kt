package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.ChapterLayout
import com.example.data.model.ChapterWithProgress
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.physicalDepth
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.ChapterHorizontalCard
import com.example.ui.components.ChapterInspectorOverlay
import com.example.ui.components.ChapterVerticalRow
import com.example.ui.components.MotionTokens
import com.example.ui.components.subjectVisualFor
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalAppAppearance
import com.example.ui.theme.PriorityAmber
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun SubjectDetailScreen(
    subjectId: String,
    allChapters: List<ChapterWithProgress>,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onSavePyqCount: (ChapterWithProgress, Int) -> Unit,
    initialChapterId: String? = null,
    modifier: Modifier = Modifier
) {
    val subjectChapters = remember(allChapters, subjectId) {
        allChapters.filter { it.subjectId == subjectId }
    }
    val visual = subjectVisualFor(subjectId)
    val appearance = LocalAppAppearance.current
    var selectedChapterId by remember(subjectId, initialChapterId) { mutableStateOf(initialChapterId) }
    var importantOnly by remember { mutableStateOf(false) }

    val selectedChapter = remember(subjectChapters, selectedChapterId) {
        selectedChapterId?.let { id -> subjectChapters.find { it.spec.id == id } }
    }

    val displayedChapters = remember(subjectChapters, importantOnly) {
        if (importantOnly) subjectChapters.filter { it.isImportant } else subjectChapters
    }

    val branches = remember(subjectId) {
        if (subjectId == "chemistry") {
            listOf("physical" to "Physical", "organic" to "Organic", "inorganic" to "Inorganic")
        } else {
            listOf("all" to "All Units")
        }
    }

    val totalCount = subjectChapters.size
    val importantCount = subjectChapters.count { it.isImportant }
    val totalPyqsSolved = subjectChapters.sumOf { it.solvedPyqCount }

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                SubjectDetailHeader(
                    subjectId = subjectId,
                    subjectName = subjectChapters.firstOrNull()?.subjectName
                        ?: subjectId.replaceFirstChar { it.uppercase() },
                    totalPyqsSolved = totalPyqsSolved,
                    totalCount = totalCount,
                    accentColor = visual.accent,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope
                )

                // All vs Important filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = !importantOnly,
                        onClick = { importantOnly = false },
                        modifier = Modifier.testTag("subject_filter_all"),
                        label = { Text("All Units ($totalCount)") }
                    )
                    FilterChip(
                        selected = importantOnly,
                        onClick = { importantOnly = true },
                        modifier = Modifier.testTag("subject_filter_important"),
                        label = { Text("Important ($importantCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = if (importantOnly) PriorityAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PriorityAmber.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                if (subjectId == "chemistry") {
                    val pagerState = rememberPagerState(pageCount = { branches.size })
                    val scope = rememberCoroutineScope()

                    PrimaryTabRow(
                        selectedTabIndex = pagerState.currentPage,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        branches.forEachIndexed { index, (branchId, branchName) ->
                            val branchList = displayedChapters.filter { it.branchId == branchId }
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                                modifier = Modifier.testTag("chemistry_tab_$branchId"),
                                text = {
                                    Text(
                                        text = "$branchName • ${branchList.sumOf { it.solvedPyqCount }} PYQs",
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f)
                    ) { page ->
                        val pageOffset = (
                            (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                            ).absoluteValue.coerceIn(0f, 1f)
                        val branchId = branches[page].first
                        val branchChapters = displayedChapters.filter { it.branchId == branchId }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val scale = 1f - (0.04f * pageOffset)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = 1f - (0.28f * pageOffset)
                                }
                        ) {
                            ChapterCollectionContent(
                                chapters = branchChapters,
                                subjectAccent = visual.accent,
                                chapterLayout = appearance.chapterLayout,
                                onChapterClick = { selectedChapterId = it.spec.id }
                            )
                        }
                    }
                } else {
                    ChapterCollectionContent(
                        chapters = displayedChapters,
                        subjectAccent = visual.accent,
                        chapterLayout = appearance.chapterLayout,
                        onChapterClick = { selectedChapterId = it.spec.id },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (selectedChapter != null) {
            PyqProgressDialog(
                chapter = selectedChapter,
                onDismiss = { selectedChapterId = null },
                onSave = { count ->
                    onSavePyqCount(selectedChapter, count)
                    selectedChapterId = null
                }
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SubjectDetailHeader(
    subjectId: String,
    subjectName: String,
    totalPyqsSolved: Int,
    totalCount: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val appearance = LocalAppAppearance.current
    with(sharedTransitionScope) {
        Surface(
            modifier = Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "subject_card_$subjectId"),
                animatedVisibilityScope = animatedVisibilityScope,
                resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
            ).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).physicalDepth(RoundedCornerShape(appearance.cardCornerRadius)),
            shape = RoundedCornerShape(appearance.cardCornerRadius),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(appearance.cardPadding), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("$subjectName PYQs", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text("$totalCount chapters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(totalPyqsSolved.toString(), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = accentColor)
                    Text("PYQs SOLVED", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PyqProgressDialog(chapter: ChapterWithProgress, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    var draftCount by remember(chapter.spec.id, chapter.solvedPyqCount) { mutableIntStateOf(chapter.solvedPyqCount) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
            Column(modifier = Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("PYQs SOLVED", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp), color = MaterialTheme.colorScheme.primary)
                Text(chapter.spec.name, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text("Set how many questions you have solved in this chapter.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(draftCount.toString(), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.primary)
                Slider(value = draftCount.toFloat(), onValueChange = { draftCount = it.roundToInt().coerceIn(0, 1000) }, valueRange = 0f..1000f)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("1000", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("CANCEL") }
                    Button(onClick = { onSave(draftCount) }) { Text("SAVE") }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ChapterCollectionContent(
    chapters: List<ChapterWithProgress>,
    subjectAccent: androidx.compose.ui.graphics.Color,
    chapterLayout: ChapterLayout,
    onChapterClick: (ChapterWithProgress) -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppAppearance.current

    if (chapterLayout == ChapterLayout.HORIZONTAL_CARDS) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "horizontal_hint") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chapters (${chapters.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Swipe & tap card to open",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "horizontal_deck") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("chapters_horizontal_row")
                ) {
                    items(chapters, key = { it.spec.id }) { chapter ->
                        ChapterHorizontalCard(
                            chapter = chapter,
                            subjectAccent = subjectAccent,
                            sharedKey = "deck_${chapter.spec.id}",
                            sharedTransitionScope = null,
                            animatedVisibilityScope = null,
                            onClick = { onChapterClick(chapter) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(180),
                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        )
                    }
                }
            }

            item(key = "all_units_label") {
                Text(
                    text = "Quick Index",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }

            items(chapters, key = { "index_${it.spec.id}" }) { chapter ->
                ChapterVerticalRow(
                    chapter = chapter,
                    subjectAccent = subjectAccent,
                    sharedKey = "index_${chapter.spec.id}",
                    sharedTransitionScope = null,
                    animatedVisibilityScope = null,
                    onClick = { onChapterClick(chapter) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .animateItem(
                            fadeInSpec = tween(220),
                            fadeOutSpec = tween(180),
                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                        )
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .testTag("chapters_vertical_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(appearance.listSpacing)
        ) {
            item(key = "vertical_hint") {
                Text(
                    text = "All Chapters (${chapters.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(chapters, key = { it.spec.id }) { chapter ->
                ChapterVerticalRow(
                    chapter = chapter,
                    subjectAccent = subjectAccent,
                    sharedKey = "vert_${chapter.spec.id}",
                    sharedTransitionScope = null,
                    animatedVisibilityScope = null,
                    onClick = { onChapterClick(chapter) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = tween(220),
                        fadeOutSpec = tween(180),
                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    )
                )
            }
        }
    }
}

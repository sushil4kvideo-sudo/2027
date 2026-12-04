package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.local.SyllabusAssetLoader
import com.example.data.repository.JeeTrackerRepository
import com.example.ui.JeeTrackerViewModel
import com.example.ui.components.MotionTokens
import com.example.ui.components.physicalDepth
import com.example.ui.screens.RevisionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.screens.TimeCounterScreen
import com.example.ui.theme.JeeTrackerTheme
import com.example.ui.theme.StageRevisionColor

object AppRoutes {
    const val SYLLABUS = "syllabus"
    const val REVISION = "revision"
    const val TIME_COUNTER = "time_counter"
    const val SUBJECT_DETAIL = "subject_detail/{subjectId}"
    const val SETTINGS = "settings"

    fun subjectDetail(subjectId: String) = "subject_detail/$subjectId"
}

private data class TopLevelTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TOP_LEVEL_TABS = listOf(
    TopLevelTab(
        route = AppRoutes.SYLLABUS,
        labelRes = R.string.nav_syllabus,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    ),
    TopLevelTab(
        route = AppRoutes.REVISION,
        labelRes = R.string.nav_revision,
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    TopLevelTab(
        route = AppRoutes.TIME_COUNTER,
        labelRes = R.string.nav_time_counter,
        selectedIcon = Icons.Rounded.Timer,
        unselectedIcon = Icons.Outlined.Timer
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = JeeTrackerRepository(
            syllabusAssetLoader = SyllabusAssetLoader(applicationContext),
            progressDao = database.chapterProgressDao(),
            settingsDataStore = SettingsDataStore(applicationContext)
        )

        setContent {
            val viewModel: JeeTrackerViewModel = viewModel(
                factory = JeeTrackerViewModel.Factory(repository)
            )
            JeeTrackerApp(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun JeeTrackerApp(viewModel: JeeTrackerViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val subjectSummaries by viewModel.subjectSummaries.collectAsStateWithLifecycle()
    val overallSummary by viewModel.overallSummary.collectAsStateWithLifecycle()
    val timeCounterState by viewModel.timeCounterState.collectAsStateWithLifecycle()

    JeeTrackerTheme(settings = settings) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val currentRoute = currentDestination?.route

        val isTopLevel = currentRoute in setOf(
            AppRoutes.SYLLABUS,
            AppRoutes.REVISION,
            AppRoutes.TIME_COUNTER
        )

        val topBarTitle = remember(currentRoute, navBackStackEntry) {
            when {
                currentRoute == AppRoutes.SETTINGS -> "Settings"
                currentRoute == AppRoutes.REVISION -> "Revision Queue"
                currentRoute == AppRoutes.TIME_COUNTER -> "Time Counter"
                currentRoute == AppRoutes.SUBJECT_DETAIL -> {
                    when (navBackStackEntry?.arguments?.getString("subjectId")) {
                        "physics" -> "Physics"
                        "chemistry" -> "Chemistry"
                        "maths" -> "Maths"
                        else -> "Subject"
                    }
                }
                else -> "JEE Tracker"
            }
        }

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE8EEFF),
                            Color(0xFFE7EDFF),
                            Color(0xFFF0F3FF)
                        )
                    )
                ),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    modifier = Modifier.height(56.dp),
                    title = {
                        AnimatedContent(
                            targetState = topBarTitle,
                            transitionSpec = {
                                fadeIn(tween(200, easing = MotionTokens.EmphasizedDecelerate)) togetherWith
                                    fadeOut(tween(150))
                            },
                            label = "topbar_title"
                        ) { title ->
                            val titleShape = RoundedCornerShape(28.dp)
                            Surface(
                                modifier = Modifier.physicalDepth(titleShape, depth = 4.dp),
                                shape = titleShape,
                                color = MaterialTheme.colorScheme.surfaceBright,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.92f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(5.dp)
                                            .height(21.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(9.dp))
                                    Text(
                                        text = title.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp,
                                            letterSpacing = 1.55.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        if (!isTopLevel) {
                            val iconShape = RoundedCornerShape(16.dp)
                            Surface(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(44.dp)
                                    .physicalDepth(iconShape, depth = 4.dp),
                                shape = iconShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f))
                            ) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.testTag("back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back),
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (currentRoute != AppRoutes.SETTINGS) {
                            val iconShape = RoundedCornerShape(16.dp)
                            Surface(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(44.dp)
                                    .physicalDepth(iconShape, depth = 4.dp),
                                shape = iconShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f))
                            ) {
                                IconButton(
                                    onClick = { navController.navigate(AppRoutes.SETTINGS) },
                                    modifier = Modifier.testTag("settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.cd_settings),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.primary
                    )
                )
            },
            bottomBar = {
                if (isTopLevel) {
                    val navigationShape = RoundedCornerShape(30.dp)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .physicalDepth(navigationShape, depth = 7.dp),
                        shape = navigationShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.92f))
                    ) {
                        val innerNavigationShape = RoundedCornerShape(25.dp)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(7.dp)
                                .physicalDepth(innerNavigationShape, depth = 3.dp),
                            shape = innerNavigationShape,
                            color = Color(0xFFEDF3FF).copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.98f)),
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                        Row(
                            modifier = Modifier.padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TOP_LEVEL_TABS.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == tab.route
                                } == true
                                val label = stringResource(tab.labelRes)
                                val iconScale by animateFloatAsState(
                                    targetValue = if (selected) 1.10f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = 0.55f,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "tab_icon_scale_${tab.route}"
                                )
                                val itemShape = RoundedCornerShape(24.dp)
                                Surface(
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .physicalDepth(itemShape, depth = if (selected) 4.dp else 2.dp)
                                        .testTag("nav_tab_${tab.route}"),
                                    shape = itemShape,
                                    color = if (selected) Color(0xFFDDF8EF) else Color(0xFFF7F9FF).copy(alpha = 0.76f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = if (selected) 0.98f else 0.72f)),
                                    tonalElevation = 0.dp,
                                    shadowElevation = 0.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = null,
                                            tint = if (selected) StageRevisionColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                        )
                                        Text(
                                            text = label.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                letterSpacing = 1.25.sp
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        ) { innerPadding ->
            SharedTransitionLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.SYLLABUS,
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = {
                        fadeIn(tween(240, easing = MotionTokens.EmphasizedDecelerate)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(240, easing = MotionTokens.EmphasizedDecelerate))
                    },
                    exitTransition = {
                        fadeOut(tween(180, easing = MotionTokens.EmphasizedAccelerate))
                    }
                ) {
                    composable(AppRoutes.SYLLABUS) {
                        SyllabusScreen(
                            overallSummary = overallSummary,
                            subjectSummaries = subjectSummaries,
                            syllabusYear = viewModel.syllabusData.syllabusYear,
                            accentPreset = settings.accentPreset,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this,
                            onSubjectClick = { subjectId ->
                                navController.navigate(AppRoutes.subjectDetail(subjectId))
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.SUBJECT_DETAIL,
                        arguments = listOf(navArgument("subjectId") { type = NavType.StringType }),
                        enterTransition = {
                            fadeIn(tween(280, easing = MotionTokens.EmphasizedDecelerate)) +
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                    animationSpec = tween(300, easing = MotionTokens.EmphasizedDecelerate),
                                    initialOffset = { it / 6 }
                                )
                        },
                        exitTransition = {
                            fadeOut(tween(200, easing = MotionTokens.EmphasizedAccelerate))
                        },
                        popEnterTransition = {
                            fadeIn(tween(240, easing = MotionTokens.EmphasizedDecelerate))
                        },
                        popExitTransition = {
                            fadeOut(tween(220, easing = MotionTokens.EmphasizedAccelerate)) +
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                                    animationSpec = tween(240, easing = MotionTokens.EmphasizedAccelerate),
                                    targetOffset = { it / 6 }
                                )
                        }
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getString("subjectId") ?: "physics"
                        SubjectDetailScreen(
                            subjectId = subjectId,
                            allChapters = chapters,
                            sharedTransitionScope = this@SharedTransitionLayout,
                            animatedVisibilityScope = this,
                            onToggleStage = { chapter, stage ->
                                viewModel.toggleChapterStage(chapter, stage)
                            }
                        )
                    }

                    composable(AppRoutes.REVISION) {
                        RevisionScreen(
                            chapters = chapters,
                            subjectSummaries = subjectSummaries,
                            onMarkRevisionDone = { chapter, done ->
                                viewModel.setRevisionDone(chapter, done)
                            },
                            onToggleStage = { chapter, stage ->
                                viewModel.toggleChapterStage(chapter, stage)
                            }
                        )
                    }

                    composable(AppRoutes.TIME_COUNTER) {
                        TimeCounterScreen(uiState = timeCounterState)
                    }

                    composable(
                        route = AppRoutes.SETTINGS,
                        enterTransition = {
                            slideIntoContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                                animationSpec = tween(280, easing = MotionTokens.EmphasizedDecelerate)
                            ) + fadeIn(tween(220))
                        },
                        popExitTransition = {
                            slideOutOfContainer(
                                towards = AnimatedContentTransitionScope.SlideDirection.End,
                                animationSpec = tween(240, easing = MotionTokens.EmphasizedAccelerate)
                            ) + fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(200))
                        }
                    ) {
                        SettingsScreen(
                            settings = settings,
                            syllabusData = viewModel.syllabusData,
                            onThemeModeChange = viewModel::setThemeMode,
                            onAmoledBlackChange = viewModel::setAmoledBlack,
                            onDynamicColorChange = viewModel::setDynamicColor,
                            onAccentPresetChange = viewModel::setAccentPreset,
                            onCornerRadiusChange = viewModel::setCardCornerRadius,
                            onFontScaleChange = viewModel::setFontScale,
                            onCardDensityChange = viewModel::setCardDensity,
                            onChapterLayoutChange = viewModel::setChapterLayout,
                            onExamDateEpochDayChange = viewModel::setExamDateEpochDay,
                            onBufferDaysChange = viewModel::setBufferDays,
                            onResetProgress = viewModel::resetAllProgress
                        )
                    }
                }
            }
        }
    }
}

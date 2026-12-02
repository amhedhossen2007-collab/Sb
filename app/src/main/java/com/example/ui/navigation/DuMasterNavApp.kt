package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.BookIndex
import com.example.data.model.StudySection
import com.example.ui.screens.BookmarksContent
import com.example.ui.screens.ChapterSelectionScreen
import com.example.ui.screens.ChapterStudyScreen
import com.example.ui.screens.HomeDashboardContent
import com.example.ui.screens.PaperSelectionScreen
import com.example.ui.screens.SearchChaptersContent
import com.example.viewmodel.BookViewModel
import com.example.viewmodel.IndexUiState

private const val ROUTE_HOME = "home"
private const val ROUTE_PAPERS = "papers/{subjectId}"
private const val ROUTE_CHAPTERS = "chapters/{paperId}"
private const val ROUTE_STUDY = "study/{chapterId}/{section}"

private data class TopTabDest(
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun DuMasterNavApp(
    viewModel: BookViewModel = viewModel()
) {
    val indexState by viewModel.indexState.collectAsStateWithLifecycle()
    val chapterState by viewModel.chapterState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    var homeTab by rememberSaveable { mutableIntStateOf(0) }

    when (val state = indexState) {
        is IndexUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is IndexUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        is IndexUiState.Success -> {
            val bookIndex: BookIndex = state.index
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME
            ) {
                composable(ROUTE_HOME) {
                    AdaptiveHomeScaffold(
                        selectedTab = homeTab,
                        onSelectTab = { homeTab = it }
                    ) { contentModifier ->
                        when (homeTab) {
                            0 -> HomeDashboardContent(
                                bookIndex = bookIndex,
                                progress = progress,
                                onSubjectClick = { subjId ->
                                    navController.navigate("papers/$subjId")
                                },
                                onResumeChapter = { chId, sec ->
                                    navController.navigate("study/$chId/${sec.name}")
                                },
                                modifier = contentModifier
                            )
                            1 -> SearchChaptersContent(
                                bookIndex = bookIndex,
                                query = searchQuery,
                                onQueryChange = viewModel::updateSearchQuery,
                                onChapterSelected = { chId, sec ->
                                    navController.navigate("study/$chId/${sec.name}")
                                },
                                modifier = contentModifier
                            )
                            else -> BookmarksContent(
                                bookIndex = bookIndex,
                                progress = progress,
                                onOpenChapter = { chId, sec ->
                                    navController.navigate("study/$chId/${sec.name}")
                                },
                                modifier = contentModifier
                            )
                        }
                    }
                }

                composable(
                    route = ROUTE_PAPERS,
                    arguments = listOf(navArgument("subjectId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val subjectId = backStackEntry.arguments?.getString("subjectId").orEmpty()
                    val subject = bookIndex.findSubject(subjectId)
                    if (subject != null) {
                        PaperSelectionScreen(
                            subject = subject,
                            progress = progress,
                            onBack = { navController.popBackStack() },
                            onNavigateHome = {
                                navController.popBackStack(ROUTE_HOME, inclusive = false)
                            },
                            onPaperClick = { paperId ->
                                navController.navigate("chapters/$paperId")
                            }
                        )
                    }
                }

                composable(
                    route = ROUTE_CHAPTERS,
                    arguments = listOf(navArgument("paperId") { type = NavType.StringType })
                ) { backStackEntry ->
                    val paperId = backStackEntry.arguments?.getString("paperId").orEmpty()
                    val paper = bookIndex.findPaper(paperId)
                    if (paper != null) {
                        ChapterSelectionScreen(
                            paper = paper,
                            progress = progress,
                            onBack = { navController.popBackStack() },
                            onNavigateHome = {
                                navController.popBackStack(ROUTE_HOME, inclusive = false)
                            },
                            onNavigateSubject = { subjId ->
                                navController.navigate("papers/$subjId") {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            },
                            onOpenChapter = { chId, sec ->
                                navController.navigate("study/$chId/${sec.name}")
                            },
                            onToggleChapterBookmark = viewModel::toggleChapterBookmark
                        )
                    }
                }

                composable(
                    route = ROUTE_STUDY,
                    arguments = listOf(
                        navArgument("chapterId") { type = NavType.StringType },
                        navArgument("section") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val chapterId = backStackEntry.arguments?.getString("chapterId").orEmpty()
                    val secName = backStackEntry.arguments?.getString("section").orEmpty()
                    val initialSec = StudySection.entries.firstOrNull { it.name == secName } ?: StudySection.THEORY
                    val (prevCh, nextCh) = viewModel.getAdjacentChapters(chapterId)

                    ChapterStudyScreen(
                        chapterId = chapterId,
                        initialSection = initialSec,
                        chapterState = chapterState,
                        progress = progress,
                        renderer = viewModel.pdfRenderer,
                        prevChapter = prevCh,
                        nextChapter = nextCh,
                        onLoadChapter = viewModel::loadChapter,
                        onBack = { navController.popBackStack() },
                        onNavigateHome = {
                            navController.popBackStack(ROUTE_HOME, inclusive = false)
                        },
                        onNavigateSubject = { subjId ->
                            navController.navigate("papers/$subjId") {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                            }
                        },
                        onNavigatePaper = { paperId ->
                            navController.navigate("chapters/$paperId") {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                            }
                        },
                        onOpenChapter = { targetChId ->
                            navController.navigate("study/$targetChId/${StudySection.THEORY.name}") {
                                popUpTo(ROUTE_STUDY) { inclusive = true }
                            }
                        },
                        onUpdateLastRead = viewModel::updateLastRead,
                        onRecordMcqAnswer = viewModel::recordMcqAnswer,
                        onResetChapterMcqs = viewModel::resetChapterMcqs,
                        onTogglePracticeMode = viewModel::setPracticeMode,
                        onToggleBookmarkItem = viewModel::toggleBookmarkItem,
                        onToggleChapterBookmark = viewModel::toggleChapterBookmark,
                        onToggleChapterCompleted = viewModel::toggleChapterCompleted
                    )
                }
            }
        }
    }
}

@Composable
private fun AdaptiveHomeScaffold(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    val tabs = listOf(
        TopTabDest(R.string.nav_home, Icons.Rounded.Home, "nav_home"),
        TopTabDest(R.string.nav_search, Icons.Rounded.Search, "nav_search"),
        TopTabDest(R.string.nav_bookmarks, Icons.Rounded.Bookmark, "nav_bookmarks")
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 680.dp

        if (useRail) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationRailItem(
                                selected = selectedTab == idx,
                                onClick = { onSelectTab(idx) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                    content(Modifier.weight(1f))
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            NavigationBarItem(
                                selected = selectedTab == idx,
                                onClick = { onSelectTab(idx) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                content(Modifier.padding(innerPadding))
            }
        }
    }
}

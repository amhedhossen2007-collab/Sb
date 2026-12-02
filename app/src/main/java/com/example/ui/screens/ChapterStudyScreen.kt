package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChapterDetail
import com.example.data.model.ChapterSummary
import com.example.data.model.QuestionTypeSection
import com.example.data.model.StudySection
import com.example.data.pdf.PdfBoxRenderer
import com.example.data.repository.UserStudyProgress
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.BreadcrumbItem
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalBookColors
import com.example.viewmodel.ChapterUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterStudyScreen(
    chapterId: String,
    initialSection: StudySection,
    chapterState: ChapterUiState,
    progress: UserStudyProgress,
    renderer: PdfBoxRenderer,
    prevChapter: ChapterSummary?,
    nextChapter: ChapterSummary?,
    onLoadChapter: (String) -> Unit,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSubject: (String) -> Unit,
    onNavigatePaper: (String) -> Unit,
    onOpenChapter: (String) -> Unit,
    onUpdateLastRead: (String, StudySection) -> Unit,
    onRecordMcqAnswer: (String, String, String) -> Unit,
    onResetChapterMcqs: (Collection<String>) -> Unit,
    onTogglePracticeMode: (Boolean) -> Unit,
    onToggleBookmarkItem: (String) -> Unit,
    onToggleChapterBookmark: (String) -> Unit,
    onToggleChapterCompleted: (String) -> Unit
) {
    var activeSection by rememberSaveable(chapterId, initialSection) { mutableStateOf(initialSection) }
    var showTocSheet by rememberSaveable { mutableStateOf(false) }

    val theoryListState = rememberLazyListState()
    val mcqListState = rememberLazyListState()
    val writtenListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(chapterId) {
        onLoadChapter(chapterId)
    }

    LaunchedEffect(chapterId, activeSection) {
        onUpdateLastRead(chapterId, activeSection)
    }

    val detail = (chapterState as? ChapterUiState.Success)?.detail?.takeIf { it.summary.id == chapterId }
    val isCompleted = chapterId in progress.completedChapters
    val isBookmarked = chapterId in progress.bookmarkedChapters

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = detail?.let { "অধ্যায় ${it.summary.chapterNumberBn}: ${it.summary.titleBn}" }
                                    ?: "লোড হচ্ছে...",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (detail != null) {
                                Text(
                                    text = detail.summary.paperNameBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("study_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                    },
                    actions = {
                        if (detail != null) {
                            IconButton(
                                onClick = { showTocSheet = true },
                                modifier = Modifier.testTag("open_type_toc_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                    contentDescription = stringResource(R.string.cd_toc)
                                )
                            }
                            IconButton(
                                onClick = { onToggleChapterCompleted(chapterId) },
                                modifier = Modifier.testTag("toggle_chapter_complete_button")
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = "সম্পন্ন চিহ্নিত করুন",
                                    tint = if (isCompleted) LocalBookColors.current.correctInk else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onToggleChapterBookmark(chapterId) },
                                modifier = Modifier.testTag("toggle_chapter_bookmark_button")
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = stringResource(R.string.cd_bookmark),
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                if (detail != null) {
                    BreadcrumbBar(
                        items = listOf(
                            BreadcrumbItem("হোম", onClick = onNavigateHome),
                            BreadcrumbItem(
                                detail.summary.subjectNameBn,
                                onClick = { onNavigateSubject(detail.summary.subjectId) }
                            ),
                            BreadcrumbItem(
                                if (detail.summary.paperNumber == 1) "১ম পত্র" else "২য় পত্র",
                                onClick = { onNavigatePaper(detail.summary.paperId) }
                            ),
                            BreadcrumbItem("অধ্যায় ${detail.summary.chapterNumberBn}")
                        )
                    )
                    SectionTabSwitcher(
                        detail = detail,
                        activeSection = activeSection,
                        onSelectSection = { activeSection = it }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                detail != null -> {
                    when (activeSection) {
                        StudySection.THEORY -> TheorySectionView(
                            detail = detail,
                            renderer = renderer,
                            listState = theoryListState,
                            onNextToMcq = {
                                activeSection = StudySection.MCQ
                                scope.launch { mcqListState.scrollToItem(0) }
                            }
                        )
                        StudySection.MCQ -> McqSectionView(
                            detail = detail,
                            progress = progress,
                            renderer = renderer,
                            listState = mcqListState,
                            onSelectOption = onRecordMcqAnswer,
                            onTogglePracticeMode = onTogglePracticeMode,
                            onResetChapterQuiz = {
                                val ids = detail.types.flatMap { it.mcqs }.map { it.id }
                                onResetChapterMcqs(ids)
                            },
                            onToggleBookmark = onToggleBookmarkItem,
                            onNextToWritten = {
                                activeSection = StudySection.WRITTEN
                                scope.launch { writtenListState.scrollToItem(0) }
                            }
                        )
                        StudySection.WRITTEN -> WrittenSectionView(
                            detail = detail,
                            progress = progress,
                            renderer = renderer,
                            listState = writtenListState,
                            prevChapter = prevChapter,
                            nextChapter = nextChapter,
                            onToggleBookmark = onToggleBookmarkItem,
                            onOpenChapter = onOpenChapter
                        )
                    }
                }
                chapterState is ChapterUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = chapterState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }

    if (showTocSheet && detail != null) {
        TypeTocBottomSheet(
            detail = detail,
            activeSection = activeSection,
            onDismiss = { showTocSheet = false },
            onJumpToType = { targetType ->
                scope.launch {
                    val idx = computeTypeScrollIndex(detail, activeSection, targetType)
                    when (activeSection) {
                        StudySection.THEORY -> theoryListState.animateScrollToItem(idx)
                        StudySection.MCQ -> mcqListState.animateScrollToItem(idx)
                        StudySection.WRITTEN -> writtenListState.animateScrollToItem(idx)
                    }
                }
            }
        )
    }
}

private fun computeTypeScrollIndex(
    detail: ChapterDetail,
    section: StudySection,
    target: QuestionTypeSection
): Int {
    var idx = when (section) {
        StudySection.THEORY -> 1 // intro banner
        StudySection.MCQ -> 1 // controls card
        StudySection.WRITTEN -> 0
    }
    for (type in detail.types) {
        if (type.id == target.id) return idx
        when (section) {
            StudySection.THEORY -> {
                idx += 1 + type.theories.size + type.diagrams.size
            }
            StudySection.MCQ -> {
                if (type.mcqs.isNotEmpty()) {
                    idx += 1 + type.mcqs.size
                }
            }
            StudySection.WRITTEN -> {
                if (type.writtens.isNotEmpty()) {
                    idx += 1 + type.writtens.size
                }
            }
        }
    }
    return 0
}

@Composable
private fun SectionTabSwitcher(
    detail: ChapterDetail,
    activeSection: StudySection,
    onSelectSection: (StudySection) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionTabPill(
            section = StudySection.THEORY,
            count = detail.summary.theoryCount,
            icon = Icons.Rounded.MenuBook,
            selected = activeSection == StudySection.THEORY,
            onClick = { onSelectSection(StudySection.THEORY) },
            modifier = Modifier.weight(1f)
        )
        SectionTabPill(
            section = StudySection.MCQ,
            count = detail.summary.mcqCount,
            icon = Icons.Rounded.Quiz,
            selected = activeSection == StudySection.MCQ,
            onClick = { onSelectSection(StudySection.MCQ) },
            modifier = Modifier.weight(1f)
        )
        SectionTabPill(
            section = StudySection.WRITTEN,
            count = detail.summary.writtenCount,
            icon = Icons.Rounded.EditNote,
            selected = activeSection == StudySection.WRITTEN,
            onClick = { onSelectSection(StudySection.WRITTEN) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SectionTabPill(
    section: StudySection,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("tab_${section.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (selected) bookColors.cartoonBorder else bookColors.cartoonBorder.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "${section.labelBn} (${count.toBengaliDigits()})",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

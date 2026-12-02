package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChapterSummary
import com.example.data.model.PaperSummary
import com.example.data.model.StudySection
import com.example.data.repository.UserStudyProgress
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.BreadcrumbItem
import com.example.ui.components.CartoonCard
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalBookColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterSelectionScreen(
    paper: PaperSummary,
    progress: UserStudyProgress,
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSubject: (String) -> Unit,
    onOpenChapter: (String, StudySection) -> Unit,
    onToggleChapterBookmark: (String) -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = paper.nameBn,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${paper.chapterCount.toBengaliDigits()}টি অধ্যায় • ${paper.mcqCount.toBengaliDigits()} MCQ • ${paper.writtenCount.toBengaliDigits()} লিখিত",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chapter_list_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                BreadcrumbBar(
                    items = listOf(
                        BreadcrumbItem("হোম", onClick = onNavigateHome),
                        BreadcrumbItem(paper.subjectNameBn, onClick = { onNavigateSubject(paper.subjectId) }),
                        BreadcrumbItem(paper.shortNameBn)
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(paper.chapters, key = { it.id }) { chapter ->
                Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                    ChapterItemCard(
                        chapter = chapter,
                        isCompleted = chapter.id in progress.completedChapters,
                        isBookmarked = chapter.id in progress.bookmarkedChapters,
                        onOpenSection = { sec -> onOpenChapter(chapter.id, sec) },
                        onToggleBookmark = { onToggleChapterBookmark(chapter.id) }
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ChapterItemCard(
    chapter: ChapterSummary,
    isCompleted: Boolean,
    isBookmarked: Boolean,
    onOpenSection: (StudySection) -> Unit,
    onToggleBookmark: () -> Unit
) {
    val bookColors = LocalBookColors.current

    CartoonCard(
        onClick = { onOpenSection(StudySection.THEORY) },
        modifier = Modifier.testTag("chapter_card_${chapter.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCompleted) bookColors.correctBg else MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.5.dp, bookColors.cartoonBorder)
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = bookColors.correctInk,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = chapter.chapterNumberBn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "অধ্যায় ${chapter.chapterNumberBn} • ${chapter.typeCount.toBengaliDigits()}টি টাইপ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = chapter.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (chapter.diagramCount > 0) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${chapter.diagramCount.toBengaliDigits()}টি ভেক্টর থিওরি চিত্র সংযুক্ত",
                            style = MaterialTheme.typography.bodySmall,
                            color = bookColors.theoryInk
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_chapter_${chapter.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            // 3 Quick-Entry Section Buttons: Theory | MCQ | Written
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChapterSectionChip(
                    icon = Icons.Rounded.MenuBook,
                    label = "থিওরি (${chapter.theoryCount.toBengaliDigits()})",
                    bgColor = bookColors.theoryBadge,
                    inkColor = bookColors.theoryInk,
                    onClick = { onOpenSection(StudySection.THEORY) },
                    testTagName = "chapter_${chapter.id}_theory_chip",
                    modifier = Modifier.weight(1f)
                )
                ChapterSectionChip(
                    icon = Icons.Rounded.Quiz,
                    label = "MCQ (${chapter.mcqCount.toBengaliDigits()})",
                    bgColor = bookColors.mcqBadge,
                    inkColor = bookColors.mcqInk,
                    onClick = { onOpenSection(StudySection.MCQ) },
                    testTagName = "chapter_${chapter.id}_mcq_chip",
                    modifier = Modifier.weight(1f)
                )
                ChapterSectionChip(
                    icon = Icons.Rounded.EditNote,
                    label = "লিখিত (${chapter.writtenCount.toBengaliDigits()})",
                    bgColor = bookColors.writtenBadge,
                    inkColor = bookColors.writtenInk,
                    onClick = { onOpenSection(StudySection.WRITTEN) },
                    testTagName = "chapter_${chapter.id}_written_chip",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ChapterSectionChip(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    inkColor: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick)
            .testTag(testTagName),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, inkColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = inkColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = inkColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

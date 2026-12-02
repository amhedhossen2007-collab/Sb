package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BookIndex
import com.example.data.model.ChapterSummary
import com.example.data.model.StudySection
import com.example.data.model.SubjectSummary
import com.example.data.repository.UserStudyProgress
import com.example.ui.components.CartoonCard
import com.example.ui.components.EditorialPill
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalBookColors

@Composable
fun HomeDashboardContent(
    bookIndex: BookIndex,
    progress: UserStudyProgress,
    onSubjectClick: (String) -> Unit,
    onResumeChapter: (String, StudySection) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val lastChapter = remember(progress.lastChapterId, bookIndex) {
        progress.lastChapterId?.let { bookIndex.findChapter(it) }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        val subjectRows = remember(bookIndex.subjects, isWide) {
            if (isWide) bookIndex.subjects.chunked(2) else bookIndex.subjects.map { listOf(it) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Editorial Hero Banner
            item(key = "hero_banner") {
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    CartoonCard(
                        containerColor = MaterialTheme.colorScheme.primary,
                        borderColor = bookColors.cartoonBorder,
                        shadowOffset = 4.dp,
                        cornerRadius = 22.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "DHAKA UNIVERSITY ADMISSION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        text = stringResource(R.string.home_title),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.home_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                            )
                            Spacer(Modifier.height(16.dp))
                            // Master Book Stats Strip
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroStatTile(
                                    value = bookIndex.totalChapters.toBengaliDigits(),
                                    label = "অধ্যায়",
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatTile(
                                    value = bookIndex.totalTypes.toBengaliDigits(),
                                    label = "টাইপ",
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatTile(
                                    value = bookIndex.totalMcqs.toBengaliDigits(),
                                    label = "MCQ",
                                    modifier = Modifier.weight(1f)
                                )
                                HeroStatTile(
                                    value = bookIndex.totalWrittens.toBengaliDigits(),
                                    label = "লিখিত",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Resume Studying Banner (when user has previously opened a chapter)
            if (lastChapter != null) {
                item(key = "resume_card") {
                    Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                        CartoonCard(
                            containerColor = bookColors.softHighlight,
                            onClick = { onResumeChapter(lastChapter.id, progress.lastSection) },
                            modifier = Modifier.testTag("resume_study_card")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "সর্বশেষ পঠিত অধ্যায় • ${progress.lastSection.labelBn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "অধ্যায় ${lastChapter.chapterNumberBn}: ${lastChapter.titleBn}",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = lastChapter.paperNameBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Personal Progress Summary Strip (if any MCQs answered or chapters completed)
            if (progress.mcqAnswers.isNotEmpty() || progress.completedChapters.isNotEmpty()) {
                item(key = "progress_strip") {
                    val attempted = progress.mcqAnswers.size
                    val correct = progress.mcqCorrectIds.size
                    val accuracy = if (attempted > 0) (correct * 100) / attempted else 0
                    Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                        CartoonCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            shadowOffset = 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "আপনার প্রস্তুতি অগ্রগতি",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "সমাধানকৃত MCQ: ${attempted.toBengaliDigits()} • সঠিকতা: ${accuracy.toBengaliDigits()}% • সম্পন্ন অধ্যায়: ${progress.completedChapters.size.toBengaliDigits()}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = bookColors.correctBg
                                ) {
                                    Text(
                                        text = "${accuracy.toBengaliDigits()}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = bookColors.correctInk,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Title: 4 Subjects
            item(key = "subjects_header") {
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "বিষয় নির্বাচন করুন (PCMB)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        EditorialPill(
                            text = "৪টি বিষয় • ৮টি পত্র",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 4 Subject Cards (Responsive 1-col or 2-col)
            items(subjectRows, key = { row -> row.joinToString("_") { it.id } }) { row ->
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        row.forEach { subject ->
                            val completedInSubject = subject.papers
                                .flatMap { it.chapters }
                                .count { it.id in progress.completedChapters }
                            SubjectDashboardCard(
                                subject = subject,
                                completedChapters = completedInSubject,
                                onClick = { onSubjectClick(subject.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1 && isWide) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HeroStatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SubjectDashboardCard(
    subject: SubjectSummary,
    completedChapters: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val icon: ImageVector = when (subject.id) {
        "physics" -> Icons.Rounded.Bolt
        "chemistry" -> Icons.Rounded.Science
        "math" -> Icons.Rounded.Functions
        else -> Icons.Rounded.Biotech
    }
    val progressFrac = if (subject.chapterCount > 0) {
        completedChapters.toFloat() / subject.chapterCount.toFloat()
    } else 0f

    CartoonCard(
        modifier = modifier.testTag("subject_card_${subject.id}"),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.5.dp, bookColors.cartoonBorder)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = subject.nameBn,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subject.nameEn.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = subject.nameBn,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = bookColors.softHighlight,
                    border = BorderStroke(1.dp, bookColors.cartoonBorder.copy(alpha = 0.35f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorialPill(
                    text = "${subject.chapterCount.toBengaliDigits()} অধ্যায়",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                EditorialPill(
                    text = "${subject.mcqCount.toBengaliDigits()} MCQ",
                    containerColor = bookColors.mcqBadge,
                    contentColor = bookColors.mcqInk
                )
                EditorialPill(
                    text = "${subject.writtenCount.toBengaliDigits()} লিখিত",
                    containerColor = bookColors.writtenBadge,
                    contentColor = bookColors.writtenInk
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "১ম ও ২য় পত্র • ${subject.typeCount.toBengaliDigits()} টাইপ • ${subject.diagramCount.toBengaliDigits()} চিত্র",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (completedChapters > 0) {
                    Text(
                        text = "${completedChapters.toBengaliDigits()}/${subject.chapterCount.toBengaliDigits()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = bookColors.correctInk
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressFrac },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun SearchChaptersContent(
    bookIndex: BookIndex,
    query: String,
    onQueryChange: (String) -> Unit,
    onChapterSelected: (String, StudySection) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val allChapters = remember(bookIndex) { bookIndex.allChapters() }
    val filtered = remember(allChapters, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            allChapters
        } else {
            allChapters.filter { ch ->
                ch.titleBn.lowercase().contains(q) ||
                    ch.subjectNameBn.lowercase().contains(q) ||
                    ch.paperNameBn.lowercase().contains(q) ||
                    ch.typeTitles.any { it.lowercase().contains(q) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = bookColors.cartoonBorder.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "মোট ${filtered.size.toBengaliDigits()}টি অধ্যায় পাওয়া গেছে",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            items(filtered, key = { it.id }) { chapter ->
                SearchChapterResultRow(
                    chapter = chapter,
                    onClick = { onChapterSelected(chapter.id, StudySection.THEORY) }
                )
            }
        }
    }
}

@Composable
private fun SearchChapterResultRow(
    chapter: ChapterSummary,
    onClick: () -> Unit
) {
    val bookColors = LocalBookColors.current
    CartoonCard(
        onClick = onClick,
        shadowOffset = 2.dp,
        cornerRadius = 14.dp,
        modifier = Modifier.testTag("search_chapter_${chapter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = chapter.chapterNumberBn,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.paperNameBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = chapter.titleBn,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${chapter.typeCount.toBengaliDigits()} টাইপ • ${chapter.mcqCount.toBengaliDigits()} MCQ • ${chapter.writtenCount.toBengaliDigits()} লিখিত",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = bookColors.cartoonBorder.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun BookmarksContent(
    bookIndex: BookIndex,
    progress: UserStudyProgress,
    onOpenChapter: (String, StudySection) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val bookmarkedChapters = remember(bookIndex, progress.bookmarkedChapters) {
        bookIndex.allChapters().filter { it.id in progress.bookmarkedChapters }
    }
    val savedItems = remember(progress.bookmarkedItems) {
        progress.bookmarkedItems.mapNotNull { raw ->
            val parts = raw.split("|")
            if (parts.size >= 4) {
                val sec = StudySection.entries.firstOrNull { it.name == parts[1] } ?: StudySection.MCQ
                Triple(parts[0], sec, parts[3])
            } else null
        }.sortedBy { it.third }
    }

    if (bookmarkedChapters.isEmpty() && savedItems.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            CartoonCard(modifier = Modifier.widthIn(max = 420.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(16.dp)
                                .size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "কোনো বুকমার্ক সংরক্ষিত নেই",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "গুরুত্বপূর্ণ অধ্যায়, MCQ বা লিখিত প্রশ্ন দ্রুত রিভিশনের জন্য বুকমার্ক আইকনে ট্যাপ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (bookmarkedChapters.isNotEmpty()) {
            item {
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    Text(
                        text = "সংরক্ষিত অধ্যায় (${bookmarkedChapters.size.toBengaliDigits()})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            items(bookmarkedChapters, key = { "bm_ch_${it.id}" }) { ch ->
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    SearchChapterResultRow(
                        chapter = ch,
                        onClick = { onOpenChapter(ch.id, StudySection.THEORY) }
                    )
                }
            }
        }

        if (savedItems.isNotEmpty()) {
            item {
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    Text(
                        text = "সংরক্ষিত প্রশ্ন (${savedItems.size.toBengaliDigits()})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            items(savedItems, key = { "${it.first}_${it.second}_${it.third}" }) { (chId, sec, label) ->
                val ch = bookIndex.findChapter(chId)
                Box(modifier = Modifier.widthIn(max = 880.dp).fillMaxWidth()) {
                    CartoonCard(
                        onClick = { onOpenChapter(chId, sec) },
                        shadowOffset = 2.dp,
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = label, style = MaterialTheme.typography.titleSmall)
                                if (ch != null) {
                                    Text(
                                        text = "${ch.paperNameBn} • ${ch.titleBn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            EditorialPill(
                                text = sec.labelBn,
                                containerColor = if (sec == StudySection.MCQ) bookColors.mcqBadge else bookColors.writtenBadge,
                                contentColor = if (sec == StudySection.MCQ) bookColors.mcqInk else bookColors.writtenInk
                            )
                        }
                    }
                }
            }
        }
    }
}

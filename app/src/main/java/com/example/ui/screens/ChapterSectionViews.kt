package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChapterDetail
import com.example.data.model.ChapterSummary
import com.example.data.model.McqItem
import com.example.data.model.QuestionTypeSection
import com.example.data.model.StudySection
import com.example.data.model.WrittenItem
import com.example.data.pdf.PdfBoxRenderer
import com.example.data.repository.UserStudyProgress
import com.example.ui.components.CartoonCard
import com.example.ui.components.EditorialPill
import com.example.ui.components.NextFlowButton
import com.example.ui.components.PdfCropView
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.LocalBookColors

@Composable
fun TypeBannerHeaderCard(
    type: QuestionTypeSection,
    renderer: PdfBoxRenderer,
    badgeText: String,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            EditorialPill(
                text = "★ টাইপ ${type.typeNumberBn}",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, bookColors.cartoonBorder)
        ) {
            PdfCropView(
                rect = type.bannerBox,
                renderer = renderer,
                contentDescription = "টাইপ ${type.typeNumberBn}: ${type.titleBn}",
                cornerRadius = 12.dp,
                allowZoom = false,
                modifier = Modifier.padding(2.dp)
            )
        }
    }
}

@Composable
fun TheorySectionView(
    detail: ChapterDetail,
    renderer: PdfBoxRenderer,
    listState: LazyListState,
    onNextToMcq: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Complete Compilation Intro Banner
        item(key = "theory_intro") {
            Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                CartoonCard(
                    containerColor = bookColors.theorySurface,
                    borderColor = bookColors.cartoonBorder,
                    shadowOffset = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = bookColors.theoryBadge
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = bookColors.theoryInk,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "সম্পূর্ণ অধ্যায়ভিত্তিক থিওরি সংকলন",
                                style = MaterialTheme.typography.titleSmall,
                                color = bookColors.theoryInk
                            )
                            Text(
                                text = "${detail.summary.typeCount.toBengaliDigits()}টি টাইপের ${detail.summary.theoryCount.toBengaliDigits()}টি মূল সূত্র বক্স ও ${detail.summary.diagramCount.toBengaliDigits()}টি ভেক্টর চিত্র একত্রে সাজানো। জুম করতে যেকোনো বক্সে ট্যাপ করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        detail.types.forEach { type ->
            item(key = "theory_type_hdr_${type.id}") {
                Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                    TypeBannerHeaderCard(
                        type = type,
                        renderer = renderer,
                        badgeText = "${type.theories.size.toBengaliDigits()} থিওরি বক্স" +
                            if (type.diagrams.isNotEmpty()) " • ${type.diagrams.size.toBengaliDigits()} চিত্র" else ""
                    )
                }
            }

            items(
                items = type.theories.withIndex().toList(),
                key = { (idx, _) -> "theory_box_${type.id}_$idx" }
            ) { (idx, theory) ->
                Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                    CartoonCard(
                        containerColor = Color.White,
                        borderColor = bookColors.cartoonBorder,
                        shadowOffset = 3.dp,
                        cornerRadius = 16.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(6.dp)) {
                            PdfCropView(
                                rect = theory.rect,
                                renderer = renderer,
                                contentDescription = "টাইপ ${type.typeNumberBn} থিওরি বক্স ${(idx + 1).toBengaliDigits()}",
                                cornerRadius = 10.dp,
                                allowZoom = true
                            )
                        }
                    }
                }
            }

            items(
                items = type.diagrams.withIndex().toList(),
                key = { (idx, _) -> "theory_diag_${type.id}_$idx" }
            ) { (idx, diagRect) ->
                Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                    CartoonCard(
                        containerColor = Color.White,
                        borderColor = bookColors.cartoonBorder,
                        shadowOffset = 3.dp,
                        cornerRadius = 16.dp
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = bookColors.theoryInk,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "ভেক্টর থিওরি চিত্র • টাইপ ${type.typeNumberBn} (জুম করতে ট্যাপ করুন)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = bookColors.theoryInk
                                )
                            }
                            PdfCropView(
                                rect = diagRect,
                                renderer = renderer,
                                contentDescription = stringResource(R.string.cd_diagram),
                                cornerRadius = 10.dp,
                                allowZoom = true
                            )
                        }
                    }
                }
            }
        }

        // Mandatory NEXT -> MCQ Flow CTA
        item(key = "theory_next_cta") {
            Box(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 24.dp)
            ) {
                NextFlowButton(
                    title = "${stringResource(R.string.next_to_mcq)} (${detail.summary.mcqCount.toBengaliDigits()}টি)",
                    subtitle = "NEXT STEP • থিওরি সম্পন্ন",
                    onClick = onNextToMcq,
                    testTagName = "next_to_mcq_button"
                )
            }
        }
    }
}

@Composable
fun McqSectionView(
    detail: ChapterDetail,
    progress: UserStudyProgress,
    renderer: PdfBoxRenderer,
    listState: LazyListState,
    onSelectOption: (mcqId: String, chosen: String, correct: String) -> Unit,
    onTogglePracticeMode: (Boolean) -> Unit,
    onResetChapterQuiz: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onNextToWritten: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val allChapterMcqIds = remember(detail) {
        detail.types.flatMap { it.mcqs }.map { it.id }
    }
    val attemptedInChapter = remember(allChapterMcqIds, progress.mcqAnswers) {
        allChapterMcqIds.count { it in progress.mcqAnswers }
    }
    val correctInChapter = remember(allChapterMcqIds, progress.mcqCorrectIds) {
        allChapterMcqIds.count { it in progress.mcqCorrectIds }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Practice / Study Mode Toggle & Live Score Header
        item(key = "mcq_controls") {
            Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                CartoonCard(
                    containerColor = bookColors.mcqSurface,
                    shadowOffset = 2.dp,
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    tint = bookColors.mcqInk
                                )
                                Text(
                                    text = "স্কোর: ${correctInChapter.toBengaliDigits()}/${attemptedInChapter.toBengaliDigits()} (মোট ${detail.summary.mcqCount.toBengaliDigits()})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = bookColors.mcqInk
                                )
                            }
                            if (attemptedInChapter > 0) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, bookColors.cartoonBorder.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .clickable(onClick = onResetChapterQuiz)
                                        .testTag("reset_mcq_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "রিসেট",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }

                        // Practice Quiz Mode vs Direct Book Study Mode segmented toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ModeToggleChip(
                                label = stringResource(R.string.practice_mode),
                                selected = progress.isPracticeMode,
                                onClick = { onTogglePracticeMode(true) },
                                testTagName = "mode_practice_button",
                                modifier = Modifier.weight(1f)
                            )
                            ModeToggleChip(
                                label = stringResource(R.string.study_mode),
                                selected = !progress.isPracticeMode,
                                onClick = { onTogglePracticeMode(false) },
                                testTagName = "mode_study_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        detail.types.forEach { type ->
            if (type.mcqs.isNotEmpty()) {
                item(key = "mcq_type_hdr_${type.id}") {
                    Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                        TypeBannerHeaderCard(
                            type = type,
                            renderer = renderer,
                            badgeText = "${type.mcqs.size.toBengaliDigits()}টি MCQ"
                        )
                    }
                }

                items(
                    items = type.mcqs,
                    key = { it.id }
                ) { mcq ->
                    val bmKey = "${detail.summary.id}|${StudySection.MCQ.name}|${mcq.id}|অধ্যায় ${detail.summary.chapterNumberBn} • MCQ ${mcq.numberBn}"
                    Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                        InteractiveMcqCard(
                            mcq = mcq,
                            selectedOption = progress.mcqAnswers[mcq.id],
                            isPracticeMode = progress.isPracticeMode,
                            isBookmarked = bmKey in progress.bookmarkedItems,
                            renderer = renderer,
                            onChooseOption = { opt -> onSelectOption(mcq.id, opt, mcq.correctOption) },
                            onToggleBookmark = { onToggleBookmark(bmKey) }
                        )
                    }
                }
            }
        }

        // Mandatory NEXT -> Written Flow CTA
        item(key = "mcq_next_cta") {
            Box(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 24.dp)
            ) {
                NextFlowButton(
                    title = "${stringResource(R.string.next_to_written)} (${detail.summary.writtenCount.toBengaliDigits()}টি)",
                    subtitle = "NEXT STEP • MCQ অনুশীলন সম্পন্ন",
                    onClick = onNextToWritten,
                    testTagName = "next_to_written_button"
                )
            }
        }
    }
}

@Composable
private fun ModeToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    Surface(
        modifier = modifier
            .height(42.dp)
            .clickable(onClick = onClick)
            .testTag(testTagName),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (selected) bookColors.cartoonBorder else bookColors.cartoonBorder.copy(alpha = 0.35f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun InteractiveMcqCard(
    mcq: McqItem,
    selectedOption: String?,
    isPracticeMode: Boolean,
    isBookmarked: Boolean,
    renderer: PdfBoxRenderer,
    onChooseOption: (String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    val bookColors = LocalBookColors.current
    var manualReveal by rememberSaveable(mcq.id) { mutableStateOf(false) }
    val showAnswer = !isPracticeMode || selectedOption != null || manualReveal

    CartoonCard(
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = bookColors.cartoonBorder,
        shadowOffset = 3.dp,
        cornerRadius = 16.dp,
        modifier = Modifier.testTag("mcq_card_${mcq.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Card Header Row: MCQ Number + DU Year Badge + Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialPill(
                    text = "MCQ ${mcq.numberBn}",
                    containerColor = bookColors.mcqBadge,
                    contentColor = bookColors.mcqInk
                )
                if (mcq.yearTag.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    EditorialPill(
                        text = mcq.yearTag,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                if (selectedOption != null && mcq.correctOption.isNotEmpty()) {
                    val isRight = selectedOption == mcq.correctOption
                    EditorialPill(
                        text = if (isRight) "সঠিক" else "ভুল",
                        containerColor = if (isRight) bookColors.correctBg else bookColors.wrongBg,
                        contentColor = if (isRight) bookColors.correctInk else bookColors.wrongInk
                    )
                    Spacer(Modifier.width(4.dp))
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("bookmark_mcq_${mcq.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Original PDF Question + Embedded Figure + Options (ক)-(ঘ) rendered lossless
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                PdfCropView(
                    rect = mcq.questionRect,
                    renderer = renderer,
                    contentDescription = "MCQ ${mcq.numberBn}",
                    cornerRadius = 11.dp,
                    allowZoom = true,
                    modifier = Modifier.padding(2.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Interactive Option Buttons (ক) (খ) (গ) (ঘ)
            if (mcq.correctOption.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ক", "খ", "গ", "ঘ").forEach { opt ->
                        val isChosen = selectedOption == opt
                        val isCorrectOpt = mcq.correctOption == opt
                        val bg = when {
                            showAnswer && isCorrectOpt -> bookColors.correctBg
                            showAnswer && isChosen && !isCorrectOpt -> bookColors.wrongBg
                            isChosen -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        }
                        val fg = when {
                            showAnswer && isCorrectOpt -> bookColors.correctInk
                            showAnswer && isChosen && !isCorrectOpt -> bookColors.wrongInk
                            isChosen -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val borderCol = when {
                            showAnswer && isCorrectOpt -> bookColors.correctInk
                            showAnswer && isChosen && !isCorrectOpt -> bookColors.wrongInk
                            else -> bookColors.cartoonBorder.copy(alpha = 0.45f)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable { onChooseOption(opt) }
                                .testTag("mcq_${mcq.id}_opt_$opt"),
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(if (isChosen || (showAnswer && isCorrectOpt)) 1.8.dp else 1.dp, borderCol)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "($opt)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }

            // Reveal / Hide Answer & Explanation Action Row (in Practice Mode)
            if (isPracticeMode && mcq.answerRect != null) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { manualReveal = !manualReveal }
                        .testTag("toggle_mcq_ans_${mcq.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (showAnswer) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (showAnswer) {
                                stringResource(R.string.hide_solution)
                            } else {
                                stringResource(R.string.show_solution)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Lossless Original PDF Answer & Explanation Box
            AnimatedVisibility(
                visible = showAnswer && mcq.answerRect != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                mcq.answerRect?.let { ansRect ->
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.2.dp, bookColors.correctInk.copy(alpha = 0.5f))
                        ) {
                            PdfCropView(
                                rect = ansRect,
                                renderer = renderer,
                                contentDescription = "MCQ ${mcq.numberBn} উত্তর ও ব্যাখ্যা",
                                cornerRadius = 11.dp,
                                allowZoom = true,
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WrittenSectionView(
    detail: ChapterDetail,
    progress: UserStudyProgress,
    renderer: PdfBoxRenderer,
    listState: LazyListState,
    prevChapter: ChapterSummary?,
    nextChapter: ChapterSummary?,
    onToggleBookmark: (String) -> Unit,
    onOpenChapter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookColors = LocalBookColors.current
    val hasAnyWritten = remember(detail) { detail.types.any { it.writtens.isNotEmpty() } }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!hasAnyWritten) {
            item(key = "no_written_empty") {
                Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                    CartoonCard(
                        containerColor = bookColors.writtenSurface,
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.no_written_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = bookColors.writtenInk
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.no_written_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            detail.types.forEach { type ->
                if (type.writtens.isNotEmpty()) {
                    item(key = "written_type_hdr_${type.id}") {
                        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                            TypeBannerHeaderCard(
                                type = type,
                                renderer = renderer,
                                badgeText = "${type.writtens.size.toBengaliDigits()}টি লিখিত"
                            )
                        }
                    }

                    items(
                        items = type.writtens,
                        key = { it.id }
                    ) { written ->
                        val bmKey = "${detail.summary.id}|${StudySection.WRITTEN.name}|${written.id}|অধ্যায় ${detail.summary.chapterNumberBn} • লিখিত ${written.numberBn}"
                        Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
                            WrittenQuestionCard(
                                written = written,
                                defaultExpanded = !progress.isPracticeMode,
                                isBookmarked = bmKey in progress.bookmarkedItems,
                                renderer = renderer,
                                onToggleBookmark = { onToggleBookmark(bmKey) }
                            )
                        }
                    }
                }
            }
        }

        // Chapter-to-Chapter Previous / Next Footer Navigation
        item(key = "chapter_prev_next_footer") {
            Box(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (prevChapter != null) {
                        OutlinedButton(
                            onClick = { onOpenChapter(prevChapter.id) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, bookColors.cartoonBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prev_chapter_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.prev_chapter),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (nextChapter != null) {
                        FilledTonalButton(
                            onClick = { onOpenChapter(nextChapter.id) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("next_chapter_button")
                        ) {
                            Text(
                                text = "${stringResource(R.string.next_chapter)}: ${nextChapter.chapterNumberBn}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WrittenQuestionCard(
    written: WrittenItem,
    defaultExpanded: Boolean,
    isBookmarked: Boolean,
    renderer: PdfBoxRenderer,
    onToggleBookmark: () -> Unit
) {
    val bookColors = LocalBookColors.current
    var expanded by rememberSaveable(written.id, defaultExpanded) { mutableStateOf(defaultExpanded) }

    CartoonCard(
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = bookColors.cartoonBorder,
        shadowOffset = 3.dp,
        cornerRadius = 16.dp,
        modifier = Modifier.testTag("written_card_${written.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EditorialPill(
                    text = "লিখিত ${written.numberBn}",
                    containerColor = bookColors.writtenBadge,
                    contentColor = bookColors.writtenInk
                )
                if (written.yearTag.isNotBlank()) {
                    Spacer(Modifier.width(8.dp))
                    EditorialPill(
                        text = written.yearTag,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("bookmark_written_${written.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = stringResource(R.string.cd_bookmark),
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Written Question Slice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                PdfCropView(
                    rect = written.questionRect,
                    renderer = renderer,
                    contentDescription = "লিখিত প্রশ্ন ${written.numberBn}",
                    cornerRadius = 11.dp,
                    allowZoom = true,
                    modifier = Modifier.padding(2.dp)
                )
            }

            if (written.solutionRects.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bookColors.writtenSurface,
                    border = BorderStroke(1.2.dp, bookColors.writtenInk.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { expanded = !expanded }
                        .testTag("toggle_written_sol_${written.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (expanded) {
                                stringResource(R.string.hide_written_solution)
                            } else {
                                stringResource(R.string.show_written_solution)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = bookColors.writtenInk
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = bookColors.writtenInk
                        )
                    }
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        written.solutionRects.forEachIndexed { idx, solRect ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, bookColors.writtenInk.copy(alpha = 0.35f))
                            ) {
                                PdfCropView(
                                    rect = solRect,
                                    renderer = renderer,
                                    contentDescription = "লিখিত ${written.numberBn} সমাধান অংশ ${(idx + 1).toBengaliDigits()}",
                                    cornerRadius = 11.dp,
                                    allowZoom = true,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeTocBottomSheet(
    detail: ChapterDetail,
    activeSection: StudySection,
    onDismiss: () -> Unit,
    onJumpToType: (QuestionTypeSection) -> Unit
) {
    val bookColors = LocalBookColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "${stringResource(R.string.type_toc)} • ${activeSection.labelBn}",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "যেকোনো প্রশ্নের ধরনে (Type) সরাসরি যেতে ট্যাপ করুন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(detail.types, key = { it.id }) { type ->
                    val countLabel = when (activeSection) {
                        StudySection.THEORY -> "${type.theories.size.toBengaliDigits()} থিওরি"
                        StudySection.MCQ -> "${type.mcqs.size.toBengaliDigits()} MCQ"
                        StudySection.WRITTEN -> "${type.writtens.size.toBengaliDigits()} লিখিত"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, bookColors.cartoonBorder.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onJumpToType(type)
                                onDismiss()
                            }
                            .testTag("toc_type_${type.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EditorialPill(
                                text = "টাইপ ${type.typeNumberBn}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = type.titleBn.ifBlank { "টাইপ ${type.typeNumberBn}" },
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = countLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

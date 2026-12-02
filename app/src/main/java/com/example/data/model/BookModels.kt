package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class PdfRect(
    val page: Int, // 1-indexed PDF page number
    val x0: Float,
    val y0: Float,
    val x1: Float,
    val y1: Float
) {
    val width: Float get() = (x1 - x0).coerceAtLeast(1f)
    val height: Float get() = (y1 - y0).coerceAtLeast(1f)
    val aspectRatio: Float get() = (width / height).coerceIn(0.15f, 20f)
    val cacheKey: String get() = "${page}_${x0.toInt()}_${y0.toInt()}_${x1.toInt()}_${y1.toInt()}"
}

@Immutable
data class BookIndex(
    val totalChapters: Int,
    val totalTypes: Int,
    val totalMcqs: Int,
    val totalWrittens: Int,
    val totalDiagrams: Int,
    val subjects: List<SubjectSummary>
) {
    fun findSubject(subjectId: String): SubjectSummary? = subjects.firstOrNull { it.id == subjectId }
    fun findPaper(paperId: String): PaperSummary? =
        subjects.asSequence().flatMap { it.papers.asSequence() }.firstOrNull { it.id == paperId }
    fun findChapter(chapterId: String): ChapterSummary? =
        subjects.asSequence()
            .flatMap { it.papers.asSequence() }
            .flatMap { it.chapters.asSequence() }
            .firstOrNull { it.id == chapterId }
    fun allChapters(): List<ChapterSummary> =
        subjects.flatMap { it.papers }.flatMap { it.chapters }
}

@Immutable
data class SubjectSummary(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val shortCode: String,
    val chapterCount: Int,
    val typeCount: Int,
    val mcqCount: Int,
    val writtenCount: Int,
    val diagramCount: Int,
    val papers: List<PaperSummary>
)

@Immutable
data class PaperSummary(
    val id: String,
    val subjectId: String,
    val subjectNameBn: String,
    val number: Int,
    val nameBn: String,
    val shortNameBn: String,
    val chapterCount: Int,
    val typeCount: Int,
    val mcqCount: Int,
    val writtenCount: Int,
    val diagramCount: Int,
    val chapters: List<ChapterSummary>
)

@Immutable
data class ChapterSummary(
    val id: String,
    val subjectId: String,
    val subjectNameBn: String,
    val paperId: String,
    val paperNameBn: String,
    val paperNumber: Int,
    val chapterNumberBn: String,
    val chapterOrder: Int,
    val titleBn: String,
    val startPage: Int,
    val typeCount: Int,
    val theoryCount: Int,
    val diagramCount: Int,
    val mcqCount: Int,
    val writtenCount: Int,
    val typeTitles: List<String> = emptyList()
)

@Immutable
data class TheoryBoxItem(
    val rect: PdfRect,
    val isPart2: Boolean
)

@Immutable
data class McqItem(
    val id: String,
    val number: Int,
    val numberBn: String,
    val yearTag: String,
    val correctOption: String, // "ক", "খ", "গ", "ঘ" or ""
    val fullRect: PdfRect,
    val questionRect: PdfRect,
    val answerRect: PdfRect?
)

@Immutable
data class WrittenItem(
    val id: String,
    val number: Int,
    val numberBn: String,
    val yearTag: String,
    val questionRect: PdfRect,
    val solutionRects: List<PdfRect>,
    val fullPrimaryRect: PdfRect
)

@Immutable
data class QuestionTypeSection(
    val id: String,
    val typeNumber: Int,
    val typeNumberBn: String,
    val titleBn: String,
    val bannerBox: PdfRect,
    val theories: List<TheoryBoxItem>,
    val diagrams: List<PdfRect>,
    val mcqs: List<McqItem>,
    val writtens: List<WrittenItem>
)

@Immutable
data class ChapterDetail(
    val summary: ChapterSummary,
    val types: List<QuestionTypeSection>
)

enum class StudySection(val labelBn: String) {
    THEORY("থিওরি"),
    MCQ("MCQ"),
    WRITTEN("লিখিত")
}

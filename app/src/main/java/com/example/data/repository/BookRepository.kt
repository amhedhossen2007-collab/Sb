package com.example.data.repository

import android.content.Context
import com.example.data.model.BookIndex
import com.example.data.model.ChapterDetail
import com.example.data.model.ChapterSummary
import com.example.data.model.McqItem
import com.example.data.model.PaperSummary
import com.example.data.model.PdfRect
import com.example.data.model.QuestionTypeSection
import com.example.data.model.SubjectSummary
import com.example.data.model.TheoryBoxItem
import com.example.data.model.WrittenItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

class BookRepository(private val context: Context) {

    @Volatile
    private var cachedIndex: BookIndex? = null
    private val chapterCache = ConcurrentHashMap<String, ChapterDetail>()

    suspend fun getBookIndex(): BookIndex = withContext(Dispatchers.IO) {
        cachedIndex?.let { return@withContext it }
        val jsonStr = context.assets.open("content/index.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(jsonStr)
        val subjectsArr = root.getJSONArray("subjects")
        val subjects = List(subjectsArr.length()) { i -> parseSubject(subjectsArr.getJSONObject(i)) }
        BookIndex(
            totalChapters = root.getInt("totalChapters"),
            totalTypes = root.getInt("totalTypes"),
            totalMcqs = root.getInt("totalMcqs"),
            totalWrittens = root.getInt("totalWrittens"),
            totalDiagrams = root.getInt("totalDiagrams"),
            subjects = subjects
        ).also { cachedIndex = it }
    }

    suspend fun getChapterDetail(chapterId: String): ChapterDetail = withContext(Dispatchers.IO) {
        chapterCache[chapterId]?.let { return@withContext it }
        val jsonStr = context.assets.open("content/$chapterId.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(jsonStr)
        val summary = parseChapterSummary(root.getJSONObject("summary"))
        val typesArr = root.getJSONArray("types")
        val types = List(typesArr.length()) { i -> parseTypeSection(typesArr.getJSONObject(i)) }
        ChapterDetail(summary = summary, types = types).also { chapterCache[chapterId] = it }
    }

    private fun parseSubject(obj: JSONObject): SubjectSummary {
        val papersArr = obj.getJSONArray("papers")
        val papers = List(papersArr.length()) { i -> parsePaper(papersArr.getJSONObject(i)) }
        return SubjectSummary(
            id = obj.getString("id"),
            nameBn = obj.getString("nameBn"),
            nameEn = obj.getString("nameEn"),
            shortCode = obj.getString("shortCode"),
            chapterCount = obj.getInt("chapterCount"),
            typeCount = obj.getInt("typeCount"),
            mcqCount = obj.getInt("mcqCount"),
            writtenCount = obj.getInt("writtenCount"),
            diagramCount = obj.getInt("diagramCount"),
            papers = papers
        )
    }

    private fun parsePaper(obj: JSONObject): PaperSummary {
        val chArr = obj.getJSONArray("chapters")
        val chapters = List(chArr.length()) { i -> parseChapterSummary(chArr.getJSONObject(i)) }
        return PaperSummary(
            id = obj.getString("id"),
            subjectId = obj.getString("subjectId"),
            subjectNameBn = obj.getString("subjectNameBn"),
            number = obj.getInt("number"),
            nameBn = obj.getString("nameBn"),
            shortNameBn = obj.getString("shortNameBn"),
            chapterCount = obj.getInt("chapterCount"),
            typeCount = obj.getInt("typeCount"),
            mcqCount = obj.getInt("mcqCount"),
            writtenCount = obj.getInt("writtenCount"),
            diagramCount = obj.getInt("diagramCount"),
            chapters = chapters
        )
    }

    private fun parseChapterSummary(obj: JSONObject): ChapterSummary {
        val titlesArr = obj.optJSONArray("typeTitles") ?: JSONArray()
        val titles = List(titlesArr.length()) { i -> titlesArr.optString(i, "") }
        return ChapterSummary(
            id = obj.getString("id"),
            subjectId = obj.getString("subjectId"),
            subjectNameBn = obj.getString("subjectNameBn"),
            paperId = obj.getString("paperId"),
            paperNameBn = obj.getString("paperNameBn"),
            paperNumber = obj.getInt("paperNumber"),
            chapterNumberBn = obj.getString("chapterNumberBn"),
            chapterOrder = obj.getInt("chapterOrder"),
            titleBn = obj.getString("titleBn"),
            startPage = obj.getInt("startPage"),
            typeCount = obj.getInt("typeCount"),
            theoryCount = obj.getInt("theoryCount"),
            diagramCount = obj.getInt("diagramCount"),
            mcqCount = obj.getInt("mcqCount"),
            writtenCount = obj.getInt("writtenCount"),
            typeTitles = titles
        )
    }

    private fun parseRect(obj: JSONObject, padX: Float = 0f, padY: Float = 0f): PdfRect {
        val x0 = obj.getDouble("x0").toFloat() + padX
        val y0 = obj.getDouble("y0").toFloat() + padY
        val x1 = obj.getDouble("x1").toFloat() - padX
        val y1 = obj.getDouble("y1").toFloat() - padY
        return PdfRect(
            page = obj.getInt("p"),
            x0 = x0,
            y0 = y0,
            x1 = x1.coerceAtLeast(x0 + 4f),
            y1 = y1.coerceAtLeast(y0 + 4f)
        )
    }

    private fun parseTypeSection(obj: JSONObject): QuestionTypeSection {
        val theoriesArr = obj.getJSONArray("theories")
        val theories = List(theoriesArr.length()) { i ->
            val tObj = theoriesArr.getJSONObject(i)
            TheoryBoxItem(
                rect = parseRect(tObj, padX = -1.5f, padY = -1.5f),
                isPart2 = tObj.optBoolean("isPart2", false)
            )
        }

        val diagramsArr = obj.getJSONArray("diagrams")
        val diagrams = List(diagramsArr.length()) { i ->
            parseRect(diagramsArr.getJSONObject(i), padX = -1.5f, padY = -1.5f)
        }

        val mcqsArr = obj.getJSONArray("mcqs")
        val mcqs = List(mcqsArr.length()) { i ->
            val mObj = mcqsArr.getJSONObject(i)
            val page = mObj.getInt("p")
            val x0 = mObj.getDouble("x0").toFloat()
            val y0 = mObj.getDouble("y0").toFloat()
            val x1 = mObj.getDouble("x1").toFloat()
            val y1 = mObj.getDouble("y1").toFloat()
            val splitY = mObj.optDouble("splitY", (y1 - 16.0)).toFloat().coerceIn(y0 + 14f, y1 - 8f)

            val fullRect = PdfRect(page, x0 - 1.5f, y0 - 1.5f, x1 + 1.5f, y1 + 1.5f)
            // Inset horizontally inside the PDF's outer border so our Compose card cleanly frames the question & answer slices
            val innerX0 = x0 + 2.5f
            val innerX1 = x1 - 2.5f
            val questionRect = PdfRect(page, innerX0, y0 + 2.5f, innerX1, splitY)
            val answerRect = if (y1 - splitY > 8f) {
                PdfRect(page, innerX0, splitY, innerX1, y1 - 2.5f)
            } else {
                null
            }
            McqItem(
                id = mObj.getString("id"),
                number = mObj.getInt("num"),
                numberBn = mObj.getString("numBn"),
                yearTag = mObj.optString("year", ""),
                correctOption = mObj.optString("ans", ""),
                fullRect = fullRect,
                questionRect = questionRect,
                answerRect = answerRect
            )
        }

        val writtensArr = obj.getJSONArray("writtens")
        val writtens = List(writtensArr.length()) { i ->
            val wObj = writtensArr.getJSONObject(i)
            val page = wObj.getInt("p")
            val x0 = wObj.getDouble("x0").toFloat()
            val y0 = wObj.getDouble("y0").toFloat()
            val x1 = wObj.getDouble("x1").toFloat()
            val y1 = wObj.getDouble("y1").toFloat()
            val hasSplit = !wObj.isNull("splitY")
            val splitY = if (hasSplit) {
                wObj.getDouble("splitY").toFloat().coerceIn(y0 + 14f, y1 - 8f)
            } else {
                null
            }
            val innerX0 = x0 + 2.5f
            val innerX1 = x1 - 2.5f
            val qRect = if (splitY != null) {
                PdfRect(page, innerX0, y0 + 2.5f, innerX1, splitY)
            } else {
                PdfRect(page, innerX0, y0 + 2.5f, innerX1, y1 - 2.5f)
            }
            val solRects = mutableListOf<PdfRect>()
            if (splitY != null && y1 - splitY > 8f) {
                solRects.add(PdfRect(page, innerX0, splitY, innerX1, y1 - 2.5f))
            }
            val extras = wObj.optJSONArray("extraSolBoxes")
            if (extras != null) {
                for (j in 0 until extras.length()) {
                    solRects.add(parseRect(extras.getJSONObject(j), padX = 2.5f, padY = 2.5f))
                }
            }
            WrittenItem(
                id = wObj.getString("id"),
                number = wObj.getInt("num"),
                numberBn = wObj.getString("numBn"),
                yearTag = wObj.optString("year", ""),
                questionRect = qRect,
                solutionRects = solRects,
                fullPrimaryRect = PdfRect(page, x0 - 1.5f, y0 - 1.5f, x1 + 1.5f, y1 + 1.5f)
            )
        }

        return QuestionTypeSection(
            id = obj.getString("id"),
            typeNumber = obj.getInt("typeNumber"),
            typeNumberBn = obj.getString("typeNumberBn"),
            titleBn = obj.getString("titleBn"),
            bannerBox = parseRect(obj.getJSONObject("bannerBox"), padX = -1f, padY = -1f),
            theories = theories,
            diagrams = diagrams,
            mcqs = mcqs,
            writtens = writtens
        )
    }
}

package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.BookRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DU Master Book", appName)
    }

    @Test
    fun `book repository loads full 30 year master index and sample chapter`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BookRepository(context)
        val index = repo.getBookIndex()
        assertEquals(4, index.subjects.size)
        assertEquals(77, index.totalChapters)
        assertEquals(248, index.totalTypes)
        assertEquals(2184, index.totalMcqs)
        assertEquals(77, index.totalDiagrams)

        val firstChapter = repo.getChapterDetail("phy_1_ch00")
        assertTrue(firstChapter.types.isNotEmpty())
        assertTrue(firstChapter.types.flatMap { it.mcqs }.isNotEmpty())
    }
}

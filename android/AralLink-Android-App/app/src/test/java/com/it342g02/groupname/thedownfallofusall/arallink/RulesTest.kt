package com.it342g02.groupname.thedownfallofusall.arallink

import com.it342g02.groupname.thedownfallofusall.arallink.data.LessonDto
import com.it342g02.groupname.thedownfallofusall.arallink.data.parseErrorMessage
import com.it342g02.groupname.thedownfallofusall.arallink.domain.Prompt
import com.it342g02.groupname.thedownfallofusall.arallink.domain.badgeTitle
import com.it342g02.groupname.thedownfallofusall.arallink.domain.firstName
import com.it342g02.groupname.thedownfallofusall.arallink.domain.isLocked
import com.it342g02.groupname.thedownfallofusall.arallink.domain.nextUnlockedLesson
import com.it342g02.groupname.thedownfallofusall.arallink.domain.parsePrompt
import com.it342g02.groupname.thedownfallofusall.arallink.domain.prettyExpression
import com.it342g02.groupname.thedownfallofusall.arallink.domain.topicLabel
import com.it342g02.groupname.thedownfallofusall.arallink.domain.validateSignIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesTest {
    private fun lesson(id: String, progress: Int) =
        LessonDto(id, id, "ADDITION", "guide", "1 + 1", listOf(1, 2, 3), progress)

    @Test
    fun validSignInDetailsAreAccepted() {
        assertNull(validateSignIn("a1b2c3d4", "Ana Reyes", "1234"))
        assertNull(validateSignIn(" A1B2C3D4 ", "Ana", "12345678"))
    }

    @Test
    fun badSignInDetailsAreRejectedWithAMessage() {
        assertNotNull(validateSignIn("ABC", "Ana", "1234"))
        assertNotNull(validateSignIn("ZZZZZZZZ", "Ana", "1234"))
        assertNotNull(validateSignIn("A1B2C3D4", "   ", "1234"))
        assertNotNull(validateSignIn("A1B2C3D4", "Ana", "12"))
        assertNotNull(validateSignIn("A1B2C3D4", "Ana", "12ab"))
        assertNotNull(validateSignIn("A1B2C3D4", "Ana", "123456789"))
    }

    @Test
    fun theFirstLessonIsNeverLockedAndTheRestFollowProgress() {
        val lessons = listOf(lesson("a", 40), lesson("b", 0), lesson("c", 0))
        assertFalse(isLocked(lessons, 0))
        assertTrue(isLocked(lessons, 1))
        assertTrue(isLocked(lessons, 2))
        val done = listOf(lesson("a", 100), lesson("b", 0), lesson("c", 0))
        assertFalse(isLocked(done, 1))
        assertTrue(isLocked(done, 2))
    }

    @Test
    fun nextLessonIsOnlyOfferedWhenItIsUnlocked() {
        val finishedFirst = listOf(lesson("a", 100), lesson("b", 0))
        assertEquals("b", nextUnlockedLesson(finishedFirst, "a")?.id)
        val notFinished = listOf(lesson("a", 0), lesson("b", 0))
        assertNull(nextUnlockedLesson(notFinished, "a"))
        assertNull(nextUnlockedLesson(finishedFirst, "b"))
        assertNull(nextUnlockedLesson(finishedFirst, "missing"))
    }

    @Test
    fun questionsBecomePictures() {
        assertEquals(Prompt.Add(4, 3), parsePrompt("4 + 3"))
        assertEquals(Prompt.Take(9, 5), parsePrompt("9 - 5"))
        assertEquals(Prompt.Take(9, 5), parsePrompt("9 \u2212 5"))
        assertNull(parsePrompt("hello"))
    }

    @Test
    fun minusSignIsPrettified() {
        assertEquals("9 \u2212 5", prettyExpression("9 - 5"))
        assertEquals("4 + 3", prettyExpression("4 + 3"))
    }

    @Test
    fun labelsAreFriendly() {
        assertEquals("Addition", topicLabel("ADDITION"))
        assertEquals("Number sense", topicLabel("NUMBER SENSE"))
        assertEquals("Ana", firstName("Ana Maria Cruz"))
        assertEquals("Ana", firstName("Ana"))
        assertEquals("Number Explorer", badgeTitle("number-explorer"))
        assertEquals("Some New Badge", badgeTitle("some-new_badge"))
    }

    @Test
    fun serverErrorsBecomeReadableMessages() {
        assertEquals("Nope.", parseErrorMessage("{\"error\":\"Nope.\"}", 400))
        assertTrue(parseErrorMessage("", 429).contains("Too many"))
        assertTrue(parseErrorMessage("<html>oops</html>", 503).contains("server"))
        assertTrue(parseErrorMessage("", 418).contains("418"))
    }
}

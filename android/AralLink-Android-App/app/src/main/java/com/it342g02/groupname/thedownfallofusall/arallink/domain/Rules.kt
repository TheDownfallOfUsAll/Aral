package com.it342g02.groupname.thedownfallofusall.arallink.domain

import com.it342g02.groupname.thedownfallofusall.arallink.data.LessonDto

private val JOIN_CODE = Regex("^[A-F0-9]{8}$")
private val PIN = Regex("^\\d{4,8}$")
private val SUM = Regex("^\\s*(\\d+)\\s*([+\\-\u2212])\\s*(\\d+)\\s*$")

/** Returns a friendly message for the first problem with the sign-in details, or null when they look fine. */
fun validateSignIn(joinCode: String, name: String, pin: String): String? = when {
    !JOIN_CODE.matches(joinCode.trim().uppercase()) -> "The classroom code has 8 letters and numbers (0 to 9 and A to F)."
    name.isBlank() -> "Type your name."
    name.trim().length > 80 -> "Your name is too long."
    !PIN.matches(pin) -> "Your PIN has 4 to 8 numbers."
    else -> null
}

/** A lesson unlocks once the lesson before it is complete (the same rule the website uses). */
fun isLocked(lessons: List<LessonDto>, index: Int): Boolean = index > 0 && lessons[index - 1].progress < 100

fun nextUnlockedLesson(lessons: List<LessonDto>, currentId: String): LessonDto? {
    val index = lessons.indexOfFirst { it.id == currentId }
    if (index < 0 || index + 1 >= lessons.size) return null
    return if (isLocked(lessons, index + 1)) null else lessons[index + 1]
}

/** What to draw for a question such as "4 + 3" (counters to add up) or "9 - 5" (counters to take away). */
sealed interface Prompt {
    data class Add(val first: Int, val second: Int) : Prompt
    data class Take(val first: Int, val second: Int) : Prompt
}

fun parsePrompt(expression: String): Prompt? {
    val match = SUM.matchEntire(expression) ?: return null
    val first = match.groupValues[1].toIntOrNull() ?: return null
    val second = match.groupValues[3].toIntOrNull() ?: return null
    return if (match.groupValues[2] == "+") Prompt.Add(first, second) else Prompt.Take(first, second)
}

/** Shows a proper minus sign instead of a hyphen. */
fun prettyExpression(expression: String): String = expression.replace(" - ", " \u2212 ")

fun topicLabel(topic: String): String = topic.lowercase().replaceFirstChar { it.uppercase() }

fun firstName(fullName: String): String = fullName.trim().substringBefore(' ')

fun badgeTitle(id: String): String = when (id) {
    "number-explorer" -> "Number Explorer"
    else -> id.split('-', '_').filter { it.isNotBlank() }.joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
}

fun badgeDescription(id: String): String = when (id) {
    "number-explorer" -> "You finished 5 practice sessions."
    else -> "A badge you earned."
}

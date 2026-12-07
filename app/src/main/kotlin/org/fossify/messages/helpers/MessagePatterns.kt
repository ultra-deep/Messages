package org.fossify.messages.helpers

import org.fossify.messages.models.ConversationGroup

fun messagePatternsOf(raw: String): List<String> {
    return raw.lineSequence()
        .map { it.trim() }
        .filter { pattern -> pattern.isNotEmpty() && isUsableMessagePattern(pattern) }
        .toList()
}

fun normalizeMessagePatterns(raw: String): String {
    return raw.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .joinToString("\n")
}

fun isUsableMessagePattern(pattern: String): Boolean {
    return regexOrNull(pattern) != null
}

data class MessagePatternMatch(
    val group: ConversationGroup,
    val pattern: String,
)

/**
 * Group whose message pattern matches [body].
 * A pattern is a case-insensitive regular expression searched in the message text.
 * The longest matching pattern wins. When two patterns are the same length, the earlier group wins.
 */
fun matchingMessagePatternGroup(
    groups: List<ConversationGroup>,
    body: String,
): ConversationGroup? {
    return matchingMessagePattern(groups, body)?.group
}

/**
 * Winning group message-pattern match for [body], or null when nothing matches.
 * The longest matching pattern wins. When two patterns are the same length, the earlier group wins.
 */
fun matchingMessagePattern(
    groups: List<ConversationGroup>,
    body: String,
): MessagePatternMatch? {
    if (body.isBlank()) {
        return null
    }
    var bestMatch: MessagePatternMatch? = null
    var bestScore = 0
    var bestGroupIndex = Int.MAX_VALUE
    groups.forEachIndexed { groupIndex, group ->
        val pattern = bestMatchingGroupPattern(group, body) ?: return@forEachIndexed
        val score = pattern.length
        val better = score > bestScore || (score == bestScore && groupIndex < bestGroupIndex)
        if (better) {
            bestMatch = MessagePatternMatch(group = group, pattern = pattern)
            bestScore = score
            bestGroupIndex = groupIndex
        }
    }
    return bestMatch
}

/**
 * Regex that caused a keyword block or group-message filter for [body], if any.
 * Blocked keywords take precedence over group message patterns.
 */
fun matchedWarningPattern(
    body: String,
    blockedKeywords: Iterable<String>,
    groups: List<ConversationGroup>,
): String? {
    firstMatchingBlockedKeyword(body, blockedKeywords)?.let { return it }
    return matchingMessagePattern(groups, body)?.pattern
}

private fun bestMatchingGroupPattern(group: ConversationGroup, body: String): String? {
    var best: String? = null
    for (pattern in messagePatternsOf(group.messagePatterns)) {
        if (!matchesAnyRegexForm(pattern, body)) {
            continue
        }
        if (best == null || pattern.length > best.length) {
            best = pattern
        }
    }
    return best
}

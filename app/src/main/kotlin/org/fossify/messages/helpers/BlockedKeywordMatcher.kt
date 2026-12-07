package org.fossify.messages.helpers

/**
 * A keyword is a case-insensitive regular expression searched in the message body.
 * `^` and `$` anchor the start and end. An invalid expression matches nothing.
 */
fun matchesBlockedKeyword(body: String, keyword: String): Boolean {
    return matchesAnyRegexForm(keyword, body)
}

fun firstMatchingBlockedKeyword(body: String, keywords: Iterable<String>): String? {
    if (body.isEmpty()) {
        return null
    }
    return keywords.firstOrNull { keyword -> matchesBlockedKeyword(body, keyword) }
}

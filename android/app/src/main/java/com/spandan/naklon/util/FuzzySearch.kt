package com.spandan.naklon.util

/**
 * Lightweight instant fuzzy matcher for student notes, titles, and tags.
 * Returns a positive score when [query] matches [target], or 0 for no match.
 */
object FuzzySearch {
    fun score(query: String, target: String): Int {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return 1
        val t = target.lowercase()
        if (t == q) return 1000
        if (t.startsWith(q)) return 600
        val index = t.indexOf(q)
        if (index >= 0) return 400 - index.coerceAtMost(200)

        // Subsequence fuzzy match
        var qi = 0
        var ti = 0
        var consecutive = 0
        var bonus = 0
        while (qi < q.length && ti < t.length) {
            if (q[qi] == t[ti]) {
                consecutive++
                bonus += consecutive * 4
                qi++
            } else {
                consecutive = 0
            }
            ti++
        }
        return if (qi == q.length) 50 + bonus else 0
    }
}

package com.example.cardmanager.util

object KeywordMatcher {

    fun match(
        query: String,
        keywords: List<String>,
        mccCodes: List<String>
    ): Pair<String, Double>? {
        val q = query.trim().lowercase()
        if (q.length < 2) return null

        // 1. Exact keyword match
        keywords.firstOrNull { it.lowercase() == q }?.let { return Pair(it, 1.0) }

        // 2. MCC code lookup — user types "5262" or "mcc 5262"
        val mccQuery = q.removePrefix("mcc").replace(" ", "").trim()
        if (mccQuery.isNotEmpty() && mccQuery.all { it.isDigit() }) {
            mccCodes.firstOrNull { it.trim() == mccQuery }?.let { return Pair("MCC $mccQuery", 0.98) }
            keywords.firstOrNull { it.lowercase().replace(" ", "") == "mcc$mccQuery" }
                ?.let { return Pair(it, 0.97) }
        }

        // 3. Contains match
        var best: Pair<String, Double>? = null
        for (kw in keywords) {
            val k = kw.lowercase()
            if (q.contains(k) || k.contains(q)) {
                val score = minOf(q.length, k.length).toDouble() / maxOf(q.length, k.length) * 0.92
                if (best == null || score > best.second) best = Pair(kw, score)
            }
        }
        if (best != null) return best

        // 4. Word-level partial match
        val words = q.split(" ", "-").filter { it.length >= 3 }
        for (word in words) {
            for (kw in keywords) {
                if (kw.lowercase().contains(word)) {
                    val score = word.length.toDouble() / kw.length.coerceAtLeast(1) * 0.65
                    if (best == null || score > best.second) best = Pair(kw, score)
                }
            }
        }
        return best
    }
}

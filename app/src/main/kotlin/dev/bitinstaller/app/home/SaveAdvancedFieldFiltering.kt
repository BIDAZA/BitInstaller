package dev.bitinstaller.app.home

import com.github.terrakok.fuzzykot.ratio
import dev.bitinstaller.app.save.SaveEditableField

private const val FUZZY_MATCH_CUTOFF = 60
private const val MIN_FUZZY_TOKEN_LENGTH = 3
private const val SCORE_EXACT_LABEL = 1000
private const val SCORE_EXACT_MEMBER = 950
private const val SCORE_PREFIX_LABEL = 900
private const val SCORE_PREFIX_MEMBER = 850
private const val SCORE_SUBSTRING_TEXT = 800

private val whitespaceRegex = Regex("\\s+")

private data class RankedField(
    val field: SaveEditableField,
    val score: Int,
    val category: SaveFieldUiCategory,
)

internal fun List<SaveEditableField>.searchSaveFields(
    query: String,
    metadata: Map<String, FieldMetadata> = emptyMap(),
): List<SaveEditableField> {
    val tokens =
        query
            .lowercase()
            .trim()
            .split(whitespaceRegex)
            .filter(String::isNotEmpty)
    val tokenScores = tokens.associateWith { mutableMapOf<String, Int>() }
    return mapNotNull { field ->
        val meta = metadata[field.id] ?: field.computeMetadata()
        val score = field.searchScore(meta.searchText, tokenScores) ?: return@mapNotNull null
        RankedField(field, score, meta.uiCategory)
    }.sortedWith(compareByDescending(RankedField::score).thenBy(RankedField::category).thenBy { it.field.path })
        .map(RankedField::field)
}

private fun SaveEditableField.searchScore(
    text: String,
    tokenScores: Map<String, MutableMap<String, Int>>,
): Int? {
    var total = 0
    val words by lazy { text.lowercase().split(whitespaceRegex) }
    for ((token, fuzzyScores) in tokenScores) {
        val score =
            when {
                label.equals(token, ignoreCase = true) -> {
                    SCORE_EXACT_LABEL
                }

                memberName.equals(token, ignoreCase = true) -> {
                    SCORE_EXACT_MEMBER
                }

                label.startsWith(token, ignoreCase = true) -> {
                    SCORE_PREFIX_LABEL
                }

                memberName.startsWith(token, ignoreCase = true) -> {
                    SCORE_PREFIX_MEMBER
                }

                text.contains(token, ignoreCase = true) -> {
                    SCORE_SUBSTRING_TEXT
                }

                token.length >= MIN_FUZZY_TOKEN_LENGTH -> {
                    words.maxOf { word -> fuzzyScores.getOrPut(word) { word.ratio(token) } }
                }

                else -> {
                    0
                }
            }
        if (score < FUZZY_MATCH_CUTOFF) return null
        total += score
    }
    return total
}

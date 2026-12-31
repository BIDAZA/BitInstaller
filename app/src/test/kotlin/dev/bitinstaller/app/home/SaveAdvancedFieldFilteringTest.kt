package dev.bitinstaller.app.home

import dev.bitinstaller.app.save.SaveEditableField
import dev.bitinstaller.app.save.SaveEditableValueKind
import org.junit.Assert.assertEquals
import org.junit.Test

class SaveAdvancedFieldFilteringTest {
    @Test
    fun ranksExactThenSubstringMatches() {
        val fields = listOf(field(1, "Mode"), field(2, "Model"), field(3, "Camera Mode"))

        assertEquals(listOf("1", "2", "3"), fields.searchSaveFields("  MODE  ").map { it.id })
    }

    @Test
    fun typoMatchesAWordInALongFieldPath() {
        val fields = listOf(field(1, "Vampire Mode"), field(2, "Zombie Mode"))

        assertEquals(listOf("1"), fields.searchSaveFields("vmpire").map { it.id })
    }

    @Test
    fun requiresEverySearchToken() {
        val fields = listOf(field(1, "Camera Mode"), field(2, "Travel Mode"), field(3, "Camera Zoom"))

        assertEquals(listOf("1"), fields.searchSaveFields("camera mode").map { it.id })
        assertEquals(emptyList<SaveEditableField>(), fields.searchSaveFields("camera qqqqqz"))
    }

    @Test
    fun searchesFieldsMissingFromCachedMetadata() {
        val advanced = field(1, "Bank")
        val summaryField = field(2, "Bank Bonus")
        val fields = listOf(advanced, summaryField)

        assertEquals(fields, fields.searchSaveFields("bank", mapOf(advanced.id to advanced.computeMetadata())))
        assertEquals(2, fields.searchSaveFields("").size)
    }

    private fun field(
        id: Int,
        label: String,
    ): SaveEditableField =
        SaveEditableField(
            id = id.toString(),
            objectId = id,
            memberName = label.replace(" ", ""),
            label = label,
            path = "Life / Settings / $label",
            group = "Settings",
            value = "false",
            valueKind = SaveEditableValueKind.BOOLEAN,
        )
}

package dev.bitinstaller.app.home

import dev.bitinstaller.app.save.SaveEditableField
import dev.bitinstaller.app.save.SaveEditableValueKind
import dev.bitinstaller.app.save.parseRawValue
import dev.bitinstaller.app.save.toEditableDisplayValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveEditorDraftsTest {
    @Test
    fun distinguishesAdjacentLargeIntegersAndNumericLookingText() {
        assertTrue(field(SaveEditableValueKind.LONG, "9007199254740992").hasDraftChange("9007199254740993"))
        assertTrue(field(SaveEditableValueKind.INT, "16777216").hasDraftChange("16777217"))
        assertTrue(field(SaveEditableValueKind.TEXT, "01").hasDraftChange("1"))
    }

    @Test
    fun collectsOnlyChangesAndKeepsInvalidDraftsForValidation() {
        val fields =
            listOf(
                field(SaveEditableValueKind.BOOLEAN, "true"),
                field(SaveEditableValueKind.INT, "1000"),
                field(SaveEditableValueKind.LONG, "1000"),
            ).associateBy { it.id }
        val drafts = mapOf("BOOLEAN" to "Yes", "INT" to "1,000", "LONG" to "-", "missing" to "x")

        assertEquals(listOf("LONG"), drafts.collectSaveEdits(fields).map { it.field.id })
        assertFalse(fields.getValue("INT").hasDraftChange("1,000"))
    }

    @Test
    fun successfulSaveClearsOnlyTheUnchangedSubmittedValues() {
        val drafts = mutableMapOf("saved" to "3", "revised" to "1", "new" to "5")

        drafts.removeSavedDrafts(mapOf("saved" to "3", "revised" to "4", "missing" to "7"))

        assertEquals(mapOf("revised" to "1", "new" to "5"), drafts)
    }

    @Test
    fun largeFloatingPointValuesRoundTripAndNonFiniteInputIsRejected() {
        val floatValue = "3e9".toFloat()
        val doubleValue = "1e20".toDouble()
        val floatField = field(SaveEditableValueKind.FLOAT, floatValue.toEditableDisplayValue())
        val doubleField = field(SaveEditableValueKind.DOUBLE, doubleValue.toEditableDisplayValue())

        assertEquals(floatValue, floatField.parseRawValue(floatField.value))
        assertEquals(doubleValue, doubleField.parseRawValue(doubleField.value))
        for (invalid in listOf("NaN", "Infinity", "-Infinity", "1e400")) {
            assertThrows(IllegalStateException::class.java) { floatField.parseRawValue(invalid) }
            assertThrows(IllegalStateException::class.java) { doubleField.parseRawValue(invalid) }
        }
    }

    private fun field(
        kind: SaveEditableValueKind,
        value: String,
    ): SaveEditableField =
        SaveEditableField(
            id = kind.name,
            objectId = 1,
            memberName = "Value",
            label = "Value",
            path = "Life / Value",
            group = "Life",
            value = value,
            valueKind = kind,
        )
}

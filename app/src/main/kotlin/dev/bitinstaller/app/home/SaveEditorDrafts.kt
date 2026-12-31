package dev.bitinstaller.app.home

import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveEditableField
import dev.bitinstaller.app.save.SaveFieldEdit
import dev.bitinstaller.app.save.parseRawValue

internal fun Map<String, String>.collectSaveEdits(fieldsById: Map<String, SaveEditableField>): List<SaveFieldEdit> =
    entries.mapNotNull { (fieldId, rawValue) ->
        val field = fieldsById[fieldId] ?: return@mapNotNull null
        if (field.hasDraftChange(rawValue)) SaveFieldEdit(field = field, rawValue = rawValue) else null
    }

internal fun SaveEditableField.hasDraftChange(rawValue: String): Boolean =
    rawValue != value &&
        try {
            parseRawValue(rawValue) != parseRawValue(value)
        } catch (_: IllegalStateException) {
            true
        }

internal fun SaveEditableField.draftInputError(rawValue: String): String? {
    if (rawValue == value) return null
    return try {
        parseRawValue(rawValue)
        null
    } catch (error: IllegalStateException) {
        error.message
    }
}

internal fun MutableMap<String, String>.removeSavedDrafts(submittedValues: Map<String, String>) {
    for ((id, submittedValue) in submittedValues) {
        if (this[id] == submittedValue) remove(id)
    }
}

internal fun BitLifeSaveSummary.editableFields(): List<SaveEditableField> =
    buildList {
        bankBalanceField?.let(::add)
        facts.mapNotNullTo(this) { fact -> fact.field }
        attributes.mapNotNullTo(this) { attribute -> attribute.field }
        characters.forEach { character -> addAll(character.fields) }
        addAll(advancedFields)
    }.distinctBy { field -> field.id }

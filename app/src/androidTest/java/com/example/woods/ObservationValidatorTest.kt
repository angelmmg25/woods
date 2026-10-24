package com.example.woods

import com.example.woods.ui.screens.detail.ObservationValidator
import org.junit.Assert.*
import org.junit.Test

class ObservationValidatorTest {
    @Test fun blankFieldsAreInvalid() {
        val errors = ObservationValidator.validate("   ", "  ")
        assertNotNull(errors.title)
        assertNotNull(errors.notes)
    }
    @Test fun minimumLengthsAreAccepted() {
        assertTrue(ObservationValidator.validate("Muro", "0123456789").isValid)
        assertFalse(ObservationValidator.validate("ab", "012345678").isValid)
    }
    @Test fun limitsAreEnforcedIndependently() {
        assertTrue(ObservationValidator.validate("a".repeat(80), "a".repeat(1000)).isValid)
        val title = ObservationValidator.validate("a".repeat(81), "Descripción válida")
        assertNotNull(title.title)
        assertNull(title.notes)
        val notes = ObservationValidator.validate("Muro", "a".repeat(1001))
        assertNull(notes.title)
        assertNotNull(notes.notes)
    }
    @Test fun surroundingSpacesDoNotSatisfyMinimum() {
        assertFalse(ObservationValidator.validate(" a ", "    breve    ").isValid)
    }
}

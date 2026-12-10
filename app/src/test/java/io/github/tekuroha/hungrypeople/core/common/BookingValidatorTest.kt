package io.github.tekuroha.hungrypeople.core.common

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingValidatorTest {

    @Test
    fun `contact validation accepts international phone formats`() {
        assertTrue(BookingValidator.isValidPhone("+7-999-999-99-99"))
        assertTrue(BookingValidator.isValidPhone("+40 729 131 637"))
        assertTrue(BookingValidator.isValidPhone("(0729) 131-637"))
        assertFalse(BookingValidator.isValidPhone("123"))
        assertFalse(BookingValidator.isValidPhone("not a phone"))
        assertFalse(BookingValidator.isValidPhone("+1234567890123456"))
    }

    @Test
    fun `email validation accepts ordinary addresses`() {
        val validation = BookingValidator.validateContact(
            name = "Alex",
            email = "alex+table@example.co.uk",
            phone = "+40 729 131 637"
        )
        assertTrue(validation.allValid)
        assertFalse(
            BookingValidator.validateContact("A", "not-an-email", "123").allValid
        )
    }
}

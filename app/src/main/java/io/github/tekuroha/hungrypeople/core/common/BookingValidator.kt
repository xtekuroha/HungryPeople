package io.github.tekuroha.hungrypeople.core.common

data class ContactValidation(
    val nameValid: Boolean,
    val emailValid: Boolean,
    val phoneValid: Boolean
) {
    val allValid: Boolean get() = nameValid && emailValid && phoneValid
}

object BookingValidator {
    const val MIN_GUESTS = 1
    const val MAX_GUESTS = 7

    private val EMAIL_REGEX = Regex(
        """^[A-Za-z0-9._%+-]+@[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?(\.[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?)*\.[A-Za-z]{2,}$"""
    )
    private val PHONE_CHARS_REGEX = Regex("""^\+?[0-9\s().-]+$""")

    fun validateContact(name: String, email: String, phone: String): ContactValidation =
        ContactValidation(
            nameValid = name.trim().length >= 2,
            emailValid = EMAIL_REGEX.matches(email.trim()),
            phoneValid = isValidPhone(phone)
        )

    fun isValidPhone(value: String): Boolean {
        val trimmed = value.trim()
        if (!PHONE_CHARS_REGEX.matches(trimmed)) return false
        return trimmed.count(Char::isDigit) in 8..15
    }

}

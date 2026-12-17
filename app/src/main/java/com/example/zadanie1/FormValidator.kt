package com.example.zadanie1

import androidx.annotation.StringRes

object FormValidator {

    @StringRes
    fun validateFirstName(value: String): Int? = when {
        value.isBlank() -> R.string.error_first_name_required
        !value.all { it.isLetter() } -> R.string.error_first_name_letters
        value.length < 2 -> R.string.error_first_name_too_short
        else -> null
    }

    @StringRes
    fun validateLastName(value: String): Int? = when {
        value.isBlank() -> R.string.error_last_name_required
        !value.all { it.isLetter() } -> R.string.error_last_name_letters
        value.length < 2 -> R.string.error_last_name_too_short
        else -> null
    }

    @StringRes
    fun validateMarksCount(value: String): Int? {
        val number = value.toIntOrNull()
        return when {
            value.isBlank() -> R.string.error_marks_count_required
            number == null -> R.string.error_marks_count_not_number
            number !in 5..15 -> R.string.error_marks_count_range
            else -> null
        }
    }
}

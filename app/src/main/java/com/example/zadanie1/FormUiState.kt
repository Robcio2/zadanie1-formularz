package com.example.zadanie1

data class FormUiState(
    val firstName: String = "",
    val lastName: String = "",
    val marksCount: String = "",
    val firstNameError: Int? = FormValidator.validateFirstName(""),
    val lastNameError: Int? = FormValidator.validateLastName(""),
    val marksCountError: Int? = FormValidator.validateMarksCount(""),
    val isFirstNameTouched: Boolean = false,
    val isLastNameTouched: Boolean = false,
    val isMarksCountTouched: Boolean = false,
    val average: Double? = null
) {
    val isFirstNameValid: Boolean get() = firstNameError == null
    val isLastNameValid: Boolean get() = lastNameError == null
    val isMarksCountValid: Boolean get() = marksCountError == null

    val showFirstNameError: Boolean get() = isFirstNameTouched && !isFirstNameValid
    val showLastNameError: Boolean get() = isLastNameTouched && !isLastNameValid
    val showMarksCountError: Boolean get() = isMarksCountTouched && !isMarksCountValid

    val isFormValid: Boolean get() = isFirstNameValid && isLastNameValid && isMarksCountValid

    val isPassed: Boolean get() = average != null && average >= 3.0
}

package com.example.zadanie1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class FormViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FormUiState())
    val uiState: StateFlow<FormUiState> = _uiState.asStateFlow()

    fun onFirstNameChanged(value: String) {
        _uiState.update {
            it.copy(
                firstName = value,
                average = null,
                firstNameError = FormValidator.validateFirstName(value),
                isFirstNameTouched = true
            )
        }
    }

    fun onLastNameChanged(value: String) {
        _uiState.update {
            it.copy(
                lastName = value,
                average = null,
                lastNameError = FormValidator.validateLastName(value),
                isLastNameTouched = true
            )
        }
    }

    fun onMarksCountChanged(value: String) {
        _uiState.update {
            it.copy(
                marksCount = value,
                average = null,
                marksCountError = FormValidator.validateMarksCount(value),
                isMarksCountTouched = true
            )
        }
    }

    fun onFirstNameFocusLost(): Boolean {
        _uiState.update { it.copy(isFirstNameTouched = true) }
        return !_uiState.value.isFirstNameValid
    }

    fun onLastNameFocusLost(): Boolean {
        _uiState.update { it.copy(isLastNameTouched = true) }
        return !_uiState.value.isLastNameValid
    }

    fun onMarksCountFocusLost(): Boolean {
        _uiState.update { it.copy(isMarksCountTouched = true) }
        return !_uiState.value.isMarksCountValid
    }

    fun onAverageCalculated(average: Double) {
        _uiState.update { it.copy(average = average) }
    }
}

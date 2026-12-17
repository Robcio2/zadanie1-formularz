package com.example.zadanie1

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SubjectGrade(
    val id: Int,
    val name: String,
    val grade: Int = 2
)

class GradesViewModel : ViewModel() {

    private val _subjects = MutableStateFlow<List<SubjectGrade>>(emptyList())
    val subjects: StateFlow<List<SubjectGrade>> = _subjects.asStateFlow()

    fun loadSubjects(names: List<String>) {
        if (_subjects.value.isNotEmpty()) return
        _subjects.value = names.mapIndexed { index, name -> SubjectGrade(id = index, name = name) }
    }

    fun onGradeSelected(id: Int, grade: Int) {
        _subjects.update { list ->
            list.map { if (it.id == id) it.copy(grade = grade) else it }
        }
    }

    fun calculateAverage(): Double {
        val list = _subjects.value
        if (list.isEmpty()) return 0.0
        return list.sumOf { it.grade } / list.size.toDouble()
    }
}

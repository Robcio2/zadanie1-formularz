package com.example.zadanie1

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.zadanie1.ui.theme.Zadanie1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Zadanie1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StudentForm(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun validateFirstName(value: String): String? = when {
    value.isBlank() -> "Imię jest wymagane"
    !value.all { it.isLetter() } -> "Imię może zawierać tylko litery"
    else -> null
}

fun validateLastName(value: String): String? = when {
    value.isBlank() -> "Nazwisko jest wymagane"
    !value.all { it.isLetter() } -> "Nazwisko może zawierać tylko litery"
    value.length < 2 -> "Nazwisko musi mieć co najmniej 2 znaki"
    else -> null
}

fun validateMarksCount(value: String): String? {
    val number = value.toIntOrNull()
    return when {
        value.isBlank() -> "Liczba ocen jest wymagana"
        number == null -> "Wpisz liczbę całkowitą"
        number !in 5..15 -> "Liczba ocen musi być od 5 do 15"
        else -> null
    }
}

@Composable
fun StudentForm(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var marksCount by remember { mutableStateOf("") }

    var isFirstNameTouched by remember { mutableStateOf(false) }
    var isLastNameTouched by remember { mutableStateOf(false) }
    var isMarksCountTouched by remember { mutableStateOf(false) }

    val firstNameError = validateFirstName(firstName)
    val lastNameError = validateLastName(lastName)
    val marksCountError = validateMarksCount(marksCount)
    val isFormValid = firstNameError == null && lastNameError == null && marksCountError == null

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Dane studenta", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        FormField(
            label = "Imię",
            value = firstName,
            onValueChange = {
                firstName = it
                isFirstNameTouched = true
            },
            error = firstNameError,
            showError = isFirstNameTouched,
            onLeave = { isFirstNameTouched = true },
            capitalization = KeyboardCapitalization.Words
        )

        FormField(
            label = "Nazwisko",
            value = lastName,
            onValueChange = {
                lastName = it
                isLastNameTouched = true
            },
            error = lastNameError,
            showError = isLastNameTouched,
            onLeave = { isLastNameTouched = true },
            capitalization = KeyboardCapitalization.Words
        )

        FormField(
            label = "Liczba ocen",
            value = marksCount,
            onValueChange = {
                marksCount = it
                isMarksCountTouched = true
            },
            error = marksCountError,
            showError = isMarksCountTouched,
            onLeave = { isMarksCountTouched = true },
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            onDone = { focusManager.clearFocus() }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                Log.d("Formularz", "Dane poprawne: $firstName $lastName, oceny: $marksCount")
                Toast.makeText(context, "Dane poprawne", Toast.LENGTH_SHORT).show()
            },
            enabled = isFormValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Przejdź do wprowadzania ocen")
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    showError: Boolean,
    onLeave: () -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {}
) {
    val context = LocalContext.current
    var hadFocus by remember { mutableStateOf(false) }
    val isError = showError && error != null

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        supportingText = { if (showError && error != null) Text(error) },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            capitalization = capitalization,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { state ->
                if (state.isFocused) {
                    hadFocus = true
                } else if (hadFocus) {
                    hadFocus = false
                    onLeave()
                    if (error != null) {
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                }
            }
    )
}

@Preview(showBackground = true)
@Composable
fun StudentFormPreview() {
    Zadanie1Theme {
        StudentForm()
    }
}

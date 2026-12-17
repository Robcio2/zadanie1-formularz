package com.example.zadanie1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zadanie1.ui.theme.Zadanie1Theme
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: FormViewModel by viewModels()

    private val gradesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val average = result.data?.getDoubleExtra(GradesActivity.EXTRA_AVERAGE, 0.0)
            if (average != null) {
                viewModel.onAverageCalculated(average)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lifecycle", "onCreate")
        enableEdgeToEdge()
        setContent {
            Zadanie1Theme {
                StudentFormScreen(
                    viewModel = viewModel,
                    onOpenGrades = { marksCount ->
                        val intent = Intent(this, GradesActivity::class.java)
                            .putExtra(GradesActivity.EXTRA_MARKS_COUNT, marksCount)
                        gradesLauncher.launch(intent)
                    },
                    onFinish = { finish() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lifecycle", "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lifecycle", "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d("Lifecycle", "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d("Lifecycle", "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d("Lifecycle", "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("Lifecycle", "onDestroy")
    }
}

fun showErrorToast(context: Context, @StringRes error: Int?) {
    if (error != null) {
        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormScreen(
    viewModel: FormViewModel,
    onOpenGrades: (Int) -> Unit,
    onFinish: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.top_bar_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            val hasAverage = uiState.average != null
            Button(
                onClick = {
                    when {
                        !hasAverage -> {
                            Log.d(
                                "Formularz",
                                "Dane poprawne: ${uiState.firstName} ${uiState.lastName}, oceny: ${uiState.marksCount}"
                            )
                            onOpenGrades(uiState.marksCount.toInt())
                        }
                        uiState.isPassed -> {
                            Toast.makeText(context, R.string.toast_passed, Toast.LENGTH_LONG).show()
                            onFinish()
                        }
                        else -> {
                            Toast.makeText(context, R.string.toast_failed, Toast.LENGTH_LONG).show()
                            onFinish()
                        }
                    }
                },
                enabled = uiState.isFormValid,
                shape = MaterialTheme.shapes.medium,
                colors = if (hasAverage && !uiState.isPassed) {
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                } else {
                    ButtonDefaults.buttonColors()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                val buttonText = when {
                    !hasAverage -> R.string.button_next
                    uiState.isPassed -> R.string.button_passed
                    else -> R.string.button_failed
                }
                Text(stringResource(buttonText))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.card_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.card_description),
                        style = MaterialTheme.typography.bodySmall
                    )

                    FormField(
                        label = stringResource(R.string.label_first_name),
                        placeholder = stringResource(R.string.placeholder_first_name),
                        value = uiState.firstName,
                        onValueChange = viewModel::onFirstNameChanged,
                        error = uiState.firstNameError,
                        showError = uiState.showFirstNameError,
                        onFocusLost = {
                            if (viewModel.onFirstNameFocusLost()) {
                                showErrorToast(context, uiState.firstNameError)
                            }
                        },
                        capitalization = KeyboardCapitalization.Words
                    )

                    FormField(
                        label = stringResource(R.string.label_last_name),
                        placeholder = stringResource(R.string.placeholder_last_name),
                        value = uiState.lastName,
                        onValueChange = viewModel::onLastNameChanged,
                        error = uiState.lastNameError,
                        showError = uiState.showLastNameError,
                        onFocusLost = {
                            if (viewModel.onLastNameFocusLost()) {
                                showErrorToast(context, uiState.lastNameError)
                            }
                        },
                        capitalization = KeyboardCapitalization.Words
                    )

                    FormField(
                        label = stringResource(R.string.label_marks_count),
                        placeholder = stringResource(R.string.placeholder_marks_count),
                        value = uiState.marksCount,
                        onValueChange = viewModel::onMarksCountChanged,
                        error = uiState.marksCountError,
                        showError = uiState.showMarksCountError,
                        onFocusLost = {
                            if (viewModel.onMarksCountFocusLost()) {
                                showErrorToast(context, uiState.marksCountError)
                            }
                        },
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                        onDone = { focusManager.clearFocus() }
                    )
                }
            }

            val average = uiState.average
            if (average != null) {
                Spacer(modifier = Modifier.height(16.dp))
                AverageCard(average = average, isPassed = uiState.isPassed)
            }
        }
    }
}

@Composable
fun FormField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes error: Int?,
    showError: Boolean,
    onFocusLost: () -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {}
) {
    var hadFocus by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        isError = showError,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            errorContainerColor = MaterialTheme.colorScheme.surface
        ),
        supportingText = {
            if (showError && error != null) {
                Text(stringResource(error))
            }
        },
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
                    onFocusLost()
                }
            }
    )
}

@Composable
fun AverageCard(average: Double, isPassed: Boolean) {
    val formatted = String.format(Locale.US, "%.2f", average)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isPassed) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Text(
            text = stringResource(R.string.average_result, formatted),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}

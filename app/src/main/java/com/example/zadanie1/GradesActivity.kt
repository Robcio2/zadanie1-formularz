package com.example.zadanie1

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.zadanie1.ui.theme.Zadanie1Theme

class GradesActivity : ComponentActivity() {

    private val viewModel: GradesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val marksCount = intent.getIntExtra(EXTRA_MARKS_COUNT, 0)
        val names = resources.getStringArray(R.array.subjects).take(marksCount)
        viewModel.loadSubjects(names)

        enableEdgeToEdge()
        setContent {
            Zadanie1Theme {
                GradesScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onCalculate = { average ->
                        val result = Intent().putExtra(EXTRA_AVERAGE, average)
                        setResult(RESULT_OK, result)
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_MARKS_COUNT = "marks_count"
        const val EXTRA_AVERAGE = "average"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    viewModel: GradesViewModel,
    onBack: () -> Unit,
    onCalculate: (Double) -> Unit
) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.grades_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            Button(
                onClick = { onCalculate(viewModel.calculateAverage()) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                Text(stringResource(R.string.button_calculate))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.grades_description),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            items(items = subjects, key = { it.id }) { subject ->
                SubjectRow(
                    subject = subject,
                    onGradeSelected = { grade -> viewModel.onGradeSelected(subject.id, grade) }
                )
            }
        }
    }
}

@Composable
fun SubjectRow(subject: SubjectGrade, onGradeSelected: (Int) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.subject_item, subject.id + 1, subject.name),
                style = MaterialTheme.typography.titleMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.grade_label),
                    modifier = Modifier.weight(1f)
                )
                for (grade in 2..5) {
                    RadioButton(
                        selected = subject.grade == grade,
                        onClick = { onGradeSelected(grade) }
                    )
                    Text(text = grade.toString())
                }
            }
        }
    }
}

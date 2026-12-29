package dgo.exercise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dgo.exercise.utils.TimeBudget
import dgo.exercise.viewmodels.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF006955))) {
                StarterScreen()
            }
        }
    }
}

@Composable
fun StarterScreen(
    viewModel: MainViewModel = viewModel()
) {
//    var budget by remember { mutableIntStateOf(12) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var slow by remember { mutableStateOf(false) }
    var fail by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Choose a preview") }
    val controller = remember { PreviewController(LocalGate()) }


    Surface(Modifier.fillMaxSize()) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Before kick-off", style = MaterialTheme.typography.headlineMedium)
            Text("Time to kick-off: ${state.budget} min")

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                TimeBudget.entries.forEachIndexed { index, timeBudget ->
                    SegmentedButton(
                        selected = timeBudget == state.budget,
                        onClick = { viewModel.setBudget(timeBudget)},
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = 2
                        )
                    ) {
                        Text("${timeBudget.duration} minutes")
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = slow, onCheckedChange = { slow = it })
                Text("Slow next")
                Checkbox(checked = fail, onCheckedChange = { fail = it })
                Text("Fail next")
            }
            Text(status, color = MaterialTheme.colorScheme.primary)
            picks(state.recommendations, state.budget).forEach { clip ->
                OutlinedButton(
                    onClick = {
                        controller.select(clip, slow, fail) { status = it }
                        slow = false
                        fail = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(clip.id + "  /  " + clip.title) }
            }
        }
    }
}
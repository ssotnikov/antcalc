package local.antenna.calculator.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import local.antenna.calculator.R

@Composable
internal fun ToolPanel(content: @Composable (Boolean) -> Unit) {
    var large by rememberSaveable { mutableStateOf(false) }
    if (large) Dialog({ large = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.padding(12.dp)) {
                TextButton({ large = false }) { Text(stringResource(R.string.lab_close)) }
                Column(Modifier.verticalScroll(rememberScrollState())) { content(true) }
            }
        }
    }
    Column(Modifier.fillMaxWidth()) {
        content(false)
        TextButton({ large = true }, Modifier.align(androidx.compose.ui.Alignment.End)) {
            Text("⛶  " + stringResource(R.string.lab_expand))
        }
    }
}

@Composable
internal fun ToolTabs(labels: List<String>, index: Int, modifierForTab: (Int) -> Modifier = { Modifier }, onSelect: (Int) -> Unit) {
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        Row(Modifier.fillMaxWidth().padding(3.dp)) {
            labels.forEachIndexed { i, label ->
                Surface(
                    selected = i == index, onClick = { onSelect(i) }, modifier = Modifier.weight(1f).then(modifierForTab(i)),
                    shape = MaterialTheme.shapes.medium,
                    color = if (i == index) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Box(Modifier.heightIn(min = 48.dp).padding(4.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelLarge,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
    }
}

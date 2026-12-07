package com.cyberweekcompanion.app.feature.assistant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.ExhibitorEntity
import com.cyberweekcompanion.app.data.model.toModel
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners

@Composable
fun QuestionsScreen(database: MyAgendaDatabase, onAction: (AssistantAction) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val exhibitors by database.exhibition().observeExhibitors().collectAsState(initial = emptyList())
    val repository = remember(context, exhibitors) { AssistantRepository(AssistantKnowledgeSource.load(context, exhibitors.map(ExhibitorEntity::toModel))) }
    val questions = listOf("When and where is CyberWeek Africa?", "What is the event theme?", "What sessions are scheduled on Day 1?", "Who are the published speakers?", "Which partners are listed?", "What networking sessions are scheduled?", "What exhibition information is available?")
    var selected by remember { mutableStateOf<String?>(null) }
    var custom by remember { mutableStateOf("") }
    var response by remember { mutableStateOf<AssistantResponse?>(null) }
    Column(modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 18.dp)) {
        Text("QUESTIONS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text("Event questions", style = MaterialTheme.typography.headlineLarge)
        Text("Browse common questions and answers from the event materials on this device. Unsupported details are identified clearly.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(questions) { question ->
                ElevatedCard(onClick = { selected = question; response = repository.answer(question) }, modifier = Modifier.fillMaxWidth()) {
                    Text(question, Modifier.padding(16.dp), style = MaterialTheme.typography.titleSmall)
                }
            }
            if (response != null) item {
                Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selected.orEmpty(), style = MaterialTheme.typography.titleMedium)
                    Text(response!!.answer, style = MaterialTheme.typography.bodyMedium)
                    Text(if (response!!.sourcePages.isEmpty()) response!!.sourceLabel else "${response!!.sourceLabel} · page${if (response!!.sourcePages.size > 1) "s" else ""} ${response!!.sourcePages.distinct().sorted().joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    response!!.action?.let { action -> TextButton(onClick = { onAction(action) }) { Text(action.label) } }
                } }
            }
        }
        OutlinedTextField(custom, { custom = it.take(240) }, Modifier.fillMaxWidth(), label = { Text("Ask another question") }, maxLines = 2)
        Button(onClick = { if (custom.isNotBlank()) { selected = custom.trim(); response = repository.answer(custom); custom = "" } }, enabled = custom.isNotBlank(), modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(CyberWeekCorners.button.dp)) { Text("Find an answer") }
    }
}

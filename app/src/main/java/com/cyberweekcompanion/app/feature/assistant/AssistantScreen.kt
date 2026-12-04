package com.cyberweekcompanion.app.feature.assistant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.room.RoomDatabase
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Regular
import com.adamglin.phosphoricons.regular.ChatCircleText
import com.cyberweekcompanion.app.data.local.MyAgendaDatabase
import com.cyberweekcompanion.app.data.local.ExhibitorEntity
import com.cyberweekcompanion.app.data.model.toModel
import com.cyberweekcompanion.app.ui.components.FilterChip
import com.cyberweekcompanion.app.ui.components.PrimaryButton
import com.cyberweekcompanion.app.feature.onboarding.ContextualGuidance
import com.cyberweekcompanion.app.ui.theme.CyberWeekCorners
import com.cyberweekcompanion.app.ui.theme.CyberWeekSpacing
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

private data class ConversationTurn(val id: Int, val question: String, val response: AssistantResponse)

@Composable
fun AssistantScreen(
    database: MyAgendaDatabase,
    onAction: (AssistantAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exhibitors by database.exhibition().observeExhibitors().collectAsState(initial = emptyList())
    val knowledge = remember(context, exhibitors) {
        AssistantKnowledgeSource.load(context, exhibitors.map(ExhibitorEntity::toModel))
    }
    val repository = remember(knowledge) { AssistantRepository(knowledge) }
    val turns = remember { mutableStateListOf<ConversationTurn>() }
    var question by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    fun ask(raw: String) {
        val clean = raw.trim().take(240)
        if (clean.isBlank()) return
        question = ""
        turns += ConversationTurn(turns.size, clean, repository.answer(clean))
        keyboard?.hide()
        focusManager.clearFocus()
    }

    LaunchedEffect(turns.size) {
        if (turns.isNotEmpty()) listState.animateScrollToItem(turns.size)
    }

    Column(
        modifier = modifier.fillMaxSize().imePadding().padding(horizontal = CyberWeekSpacing.gutter.dp),
        verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.sm.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(top = CyberWeekSpacing.md.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("LOCAL EVENT GUIDE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text("Event Assistant", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }
            TextButton(onClick = { turns.clear(); question = ""; scope.launch { listState.animateScrollToItem(0) } }) { Text("New conversation") }
        }
        Text("Answers come from the published event information and app directories. This assistant is not generative AI and does not send your questions anywhere.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ContextualGuidance("assistant", "Ask about published event details. Answers show their source; unavailable details are identified clearly.")

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(vertical = CyberWeekSpacing.xs.dp),
            verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.md.dp)
        ) {
            if (turns.isEmpty()) {
                item(key = "welcome") {
                    AssistantBubble(
                        text = "Hello. I can help you find verified details about the event, programme, speakers, listed partners, exhibition information, and networking sessions.",
                        source = "Local event guide"
                    )
                }
                item(key = "suggestions") {
                    Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)) {
                        Text("You could ask", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            starterQuestions.forEach { suggestion ->
                                FilterChip(suggestion, false, { ask(suggestion) })
                            }
                        }
                    }
                }
            }
            items(turns, key = { it.id }) { turn ->
                Column(verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)) {
                    UserBubble(turn.question)
                    AssistantBubble(
                        text = turn.response.answer,
                        source = sourceCaption(turn.response),
                        action = turn.response.action,
                        onAction = { turn.response.action?.let(onAction) }
                    )
                }
            }
            if (turns.isNotEmpty()) {
                item(key = "follow-ups") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        turns.last().response.suggestions.forEach { suggestion ->
                            FilterChip(suggestion, false, { ask(suggestion) })
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = CyberWeekSpacing.sm.dp),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(CyberWeekCorners.large.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(CyberWeekSpacing.xs.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it.take(500) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask about the event") },
                    maxLines = 4,
                    shape = RoundedCornerShape(CyberWeekCorners.medium.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { ask(question) })
                )
                PrimaryButton("Send", { ask(question) }, enabled = question.isNotBlank())
            }
        }
    }
}

@Composable
private fun UserBubble(text: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)) {
            Text(text, Modifier.widthIn(max = 340.dp).padding(14.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AssistantBubble(text: String, source: String, action: AssistantAction? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Surface(color = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)) {
            Column(Modifier.widthIn(max = 620.dp).padding(CyberWeekSpacing.md.dp), verticalArrangement = Arrangement.spacedBy(CyberWeekSpacing.xs.dp)) {
                Text(text, style = MaterialTheme.typography.bodyMedium)
                Text(source, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (action != null) TextButton(onClick = onAction, modifier = Modifier.align(Alignment.Start)) { Text(action.label) }
            }
        }
    }
}

private fun sourceCaption(response: AssistantResponse): String = if (response.sourcePages.isEmpty()) response.sourceLabel
else "${response.sourceLabel} · page${if (response.sourcePages.size > 1) "s" else ""} ${response.sourcePages.distinct().sorted().joinToString(", ")}"

private val starterQuestions = listOf(
    "When and where is CyberWeek Africa?",
    "What is the event theme?",
    "What sessions are scheduled on Day 1?",
    "Who are the published speakers?",
    "Which partners are listed?",
    "What networking sessions are scheduled?",
    "What exhibition information is available?"
)

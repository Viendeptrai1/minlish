package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Deck
import com.example.ui.viewmodel.LookupUiState
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordAddEditScreen(
    viewModel: MainViewModel,
    deck: Deck,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var word by remember { mutableStateOf("") }
    var pronunciation by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var translationEnglish by remember { mutableStateOf("") }
    var example by remember { mutableStateOf("") }
    var exampleMeaning by remember { mutableStateOf("") }
    var collocation by remember { mutableStateOf("") }
    var relatedWords by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val lookupState by viewModel.lookupState.collectAsState()

    // Monitor Gemini status and pre-fill form fields upon success
    LaunchedEffect(lookupState) {
        val state = lookupState
        if (state is LookupUiState.Success) {
            val res = state.result
            word = res.word
            pronunciation = res.pronunciation
            meaning = res.meaning
            translationEnglish = res.translationEnglish
            example = res.example
            exampleMeaning = res.exampleMeaning
            collocation = res.collocation
            relatedWords = res.relatedWords
            note = res.note
            viewModel.resetLookupState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Thêm Thẻ: ${deck.name}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("add_word_back_button")) {
                        Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // AI Lookup Assist Card (Magical Feature!)
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Tra Từ Bằng Gemini AI",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Text(
                            text = "Chỉ cần nhập Từ vựng tiếng Anh bên dưới và nhấn 'AI Tra Từ'. Gemini sẽ tự động điền phát âm, nghĩa tiếng Việt, ví dụ và cụm từ liên quan!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = word,
                                onValueChange = { word = it },
                                label = { Text("Nhập từ tiếng Anh") },
                                placeholder = { Text("Ví dụ: Mitigate, Plausible...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("lookup_word_input_field")
                            )

                            Button(
                                onClick = { viewModel.startGeminiLookup(word) },
                                enabled = word.isNotBlank() && lookupState !is LookupUiState.Loading,
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("ai_lookup_trigger_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Star, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Tra Từ")
                            }
                        }
                    }
                }

                // Divider separating AI lookup form from manual fields
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

                // Standard Fields
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    label = { Text("Từ vựng (Word/Phrase)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_word_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = pronunciation,
                    onValueChange = { pronunciation = it },
                    label = { Text("Phát âm (Pronunciation)") },
                    placeholder = { Text("Ví dụ: /əˈbʌndənt/") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_pron_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("Nghĩa tiếng Việt") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_meaning_field"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = translationEnglish,
                    onValueChange = { translationEnglish = it },
                    label = { Text("Định nghĩa bằng tiếng Anh (Không bắt buộc)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_english_def_field")
                )

                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text("Ví dụ (Example sentence)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_example_field")
                )

                OutlinedTextField(
                    value = exampleMeaning,
                    onValueChange = { exampleMeaning = it },
                    label = { Text("Dịch nghĩa của câu ví dụ") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_example_meaning_field")
                )

                OutlinedTextField(
                    value = collocation,
                    onValueChange = { collocation = it },
                    label = { Text("Cụm từ đi kèm (Collocation - ngăn cách bằng dấu phẩy)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_collocation_field")
                )

                OutlinedTextField(
                    value = relatedWords,
                    onValueChange = { relatedWords = it },
                    label = { Text("Từ đồng nghĩa / trái nghĩa") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_related_field")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú / Mẹo ghi nhớ") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_note_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Action Save Button
                Button(
                    onClick = {
                        if (word.isNotBlank() && meaning.isNotBlank()) {
                            viewModel.addWordToDeck(
                                deckId = deck.id,
                                wordText = word,
                                pronunciation = pronunciation,
                                meaning = meaning,
                                translationEnglish = translationEnglish,
                                example = example,
                                exampleMeaning = exampleMeaning,
                                collocation = collocation,
                                relatedWords = relatedWords,
                                note = note
                            )
                            onNavigateBack()
                        }
                    },
                    enabled = word.isNotBlank() && meaning.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("save_word_complete_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lưu Thẻ Từ Vựng", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))
            }

            // ---- LOADING OVERLAY ----
            if (lookupState is LookupUiState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable(enabled = false) {}, // Consume hits
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Gemini AI đang phân tích...",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Hệ thống đang trích xuất dịch nghĩa, phát âm IPA phách âm, ví dụ câu ngữ cảnh và mẹo ghi nhớ cho từ vựng của bạn.",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ---- ERROR TOAST MOCK BANNER ----
            if (lookupState is LookupUiState.Error) {
                val errMsg = (lookupState as LookupUiState.Error).message
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.resetLookupState() }) {
                            Text("Bỏ qua", color = MaterialTheme.colorScheme.inversePrimary)
                        }
                    }
                ) {
                    Text(text = errMsg)
                }
            }
        }
    }
}

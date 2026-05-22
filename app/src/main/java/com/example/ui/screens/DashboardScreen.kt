package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Deck
import com.example.data.model.StudyLog
import com.example.ui.components.ActivityWeeklyChart
import com.example.ui.components.RetentionCurveChart
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToDeckDetails: (Deck) -> Unit,
    onNavigateToStudy: (Deck) -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userName by viewModel.userName.collectAsState()
    val userGoal by viewModel.userGoal.collectAsState()
    val userLevel by viewModel.userLevel.collectAsState()
    
    val decks by viewModel.allDecks.collectAsState()
    val totalWordsCount by viewModel.totalWordsCount.collectAsState()
    val streakCount by viewModel.streakCount.collectAsState()
    val accuracyPercent by viewModel.accuracyPercent.collectAsState()

    var totalDueCount by remember { mutableStateOf(0) }
    var newWordsCount by remember { mutableStateOf(0) }
    var reviewWordsCount by remember { mutableStateOf(0) }
    var studyLogs by remember { mutableStateOf<List<StudyLog>>(emptyList()) }
    var firstDueDeck by remember { mutableStateOf<Deck?>(null) }

    LaunchedEffect(decks, totalWordsCount) {
        totalDueCount = viewModel.repository.getAllDueCount()
        val allDue = viewModel.repository.getAllDueWords()
        reviewWordsCount = allDue.count { it.state != "NEW" }
        newWordsCount = allDue.count { it.state == "NEW" }
        studyLogs = viewModel.repository.getAllReviewLogs()
        firstDueDeck = decks.firstOrNull { viewModel.repository.getDueCount(it.id) > 0 } ?: decks.firstOrNull()
    }

    var showAddDeckDialog by remember { mutableStateOf(false) }
    var newDeckName by remember { mutableStateOf("") }
    var newDeckDesc by remember { mutableStateOf("") }
    var newDeckTags by remember { mutableStateOf("") }

    val primaryBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Scaffold(
        topBar = {
            // Keep empty or null topBar for clean High Density edge-to-edge profile and stats display
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDeckDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_deck_fab"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Deck")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Bộ Từ Mới", fontWeight = FontWeight.Bold)
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // --- High-Density Custom Profile Header Row ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Hi, $userName 👋",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 24.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Target: $userGoal • Level ${userLevel.split(" - ").first()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color(0xFFD0BCFF), shape = RoundedCornerShape(21.dp))
                            .clickable { onNavigateToSettings() }
                            .testTag("avatar_settings_trigger"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.firstOrNull()?.toString()?.uppercase() ?: "M",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF381E72)
                            )
                        )
                    }
                }
            }

            // --- Quick Stats Grid-Style Row ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Streak Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8DEF8)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "STREAK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF49454F)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$streakCount 🔥",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF21005D)
                            )
                        }
                    }

                    // Words Count Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8DEF8)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "WORDS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF49454F)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = totalWordsCount.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF21005D)
                            )
                        }
                    }

                    // Rank/Accuracy Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8DEF8)
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ACCURACY",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF49454F)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$accuracyPercent%",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color(0xFF21005D)
                            )
                        }
                    }
                }
            }

            // --- Spaced Repetition Daily Review Hero Card ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF6750A4)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp)
                    ) {
                        // Background decorative ripple circle
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .background(Color.White.copy(alpha = 0.08f), shape = RoundedCornerShape(55.dp))
                                .align(Alignment.BottomEnd)
                                .offset(x = 30.dp, y = 30.dp)
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Spaced Repetition",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$totalDueCount từ cần học & ôn",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = "$reviewWordsCount Ôn tập",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    color = Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    Text(
                                        text = "$newWordsCount Từ mới",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    val targetDeck = firstDueDeck ?: decks.firstOrNull()
                                    if (targetDeck != null) {
                                        onNavigateToStudy(targetDeck)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_session_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEADDFF),
                                    contentColor = Color(0xFF21005D)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                enabled = decks.isNotEmpty() && firstDueDeck != null
                            ) {
                                Text(
                                    text = "BẮT ĐẦU ÔN TẬP",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- Custom Canvas Visual Graphics Activity Chart info ---
            item {
                ActivityWeeklyChart(logs = studyLogs)
            }

            item {
                RetentionCurveChart()
            }

            // --- Vocabulary Decks Section header ---
            item {
                Text(
                    text = "Các Bộ Từ Vựng Của Bạn",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (decks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Trống",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Chưa có bộ từ vựng nào.",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Hãy ấn nút '+' góc dưới để khởi tạo bộ từ đầu tiên hoặc đợi hệ thống tải dữ liệu mẫu.",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(decks) { deck ->
                    // Fetch live counters for this deck
                    var dueCount by remember { mutableStateOf(0) }
                    var totalCount by remember { mutableStateOf(0) }
                    
                    LaunchedEffect(deck, totalWordsCount) {
                        dueCount = viewModel.repository.getDueCount(deck.id)
                        totalCount = viewModel.repository.getTotalCount(deck.id)
                    }

                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToDeckDetails(deck) }
                            .testTag("deck_card_${deck.id}"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.elevatedCardColors()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = deck.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = deck.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                
                                // SRS Due Indicator Pill red/green
                                if (dueCount > 0) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.error,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "$dueCount CẦN ÔN",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onError,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "HOÀN THÀNH",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Tags chips badge list
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                deck.tags.split(",").map { it.trim() }.forEach { tag ->
                                    if (tag.isNotEmpty()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Stats tracker and action buttons row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$totalCount từ vựng",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Set View Details button
                                    OutlinedButton(
                                        onClick = { onNavigateToDeckDetails(deck) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Chi tiết", style = MaterialTheme.typography.labelMedium)
                                    }

                                    // Set Learning study flow button
                                    Button(
                                        onClick = { onNavigateToStudy(deck) },
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        modifier = Modifier.height(36.dp).testTag("deck_study_button_${deck.id}")
                                    ) {
                                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (dueCount > 0) "Ôn Tập" else "Học Thêm", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }

        // --- Dialog box to declare a new vocabulary deck ---
        if (showAddDeckDialog) {
            AlertDialog(
                onDismissRequest = { showAddDeckDialog = false },
                title = { Text("Tạo Bộ Từ Vựng Mới", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newDeckName,
                            onValueChange = { newDeckName = it },
                            label = { Text("Tên bộ từ") },
                            placeholder = { Text("Ví dụ: IELTS Synonym, Du lịch...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("new_deck_name_field")
                        )
                        OutlinedTextField(
                            value = newDeckDesc,
                            onValueChange = { newDeckDesc = it },
                            label = { Text("Mô tả") },
                            placeholder = { Text("Ví dụ: Các từ đồng nghĩa điểm cao...") },
                            modifier = Modifier.fillMaxWidth().testTag("new_deck_desc_field")
                        )
                        OutlinedTextField(
                            value = newDeckTags,
                            onValueChange = { newDeckTags = it },
                            label = { Text("Nhãn/Tags") },
                            placeholder = { Text("Ví dụ: IELTS, Speaking, Level C1...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("new_deck_tags_field")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newDeckName.isNotBlank()) {
                                viewModel.addDeck(newDeckName, newDeckDesc, newDeckTags)
                                newDeckName = ""
                                newDeckDesc = ""
                                newDeckTags = ""
                                showAddDeckDialog = false
                            }
                        },
                        enabled = newDeckName.isNotBlank()
                    ) {
                        Text("Xác nhận")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDeckDialog = false }) {
                        Text("Hủy")
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

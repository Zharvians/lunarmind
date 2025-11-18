package id.antasari.lunarmind.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import id.antasari.lunarmind.data.DiaryEntry
import id.antasari.lunarmind.data.DiaryRepository
import id.antasari.lunarmind.data.MindaDatabase
import id.antasari.lunarmind.util.formatTimestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TestRoomScreen() {
    val context = LocalContext.current
    val db = remember { MindaDatabase.getInstance(context) }
    val repo = remember { DiaryRepository(db.diaryDao()) }

    var entries by remember { mutableStateOf<List<DiaryEntry>>(emptyList()) }
    val scope = rememberCoroutineScope()

    // Seed data sekali di awal
    LaunchedEffect(true) {
        withContext(Dispatchers.IO) {
            if (repo.allEntries().isEmpty()) {

                repo.add(
                    DiaryEntry(
                        title = "My day 1",
                        content = "⚡ What was the best thing about today and why?\n" +
                                "🌩️ What were the challenges today and how did I overcome them?\n" +
                                "💖 What was my emotional state today?",
                        mood = "😊 Happy",
                        timestamp = System.currentTimeMillis()
                    )
                )

                repo.add(
                    DiaryEntry(
                        title = "Gratitude Journal",
                        content = "🙂 What am I thankful for today?\n" +
                                "😇 Who made my day better?",
                        mood = "😔 Sad",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
        // Ambil ulang setelah insert seed
        entries = repo.allEntries()
    }

    // ⬇⬇⬇ UI HARUS BERADA DI DALAM FUNGSI INI ⬇⬇⬇
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Minda - Your mind, in one place.",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                scope.launch(Dispatchers.IO) {

                    repo.add(
                        DiaryEntry(
                            title = "New note from button",
                            content = "This is a new offline diary entry.",
                            mood = "😌 Calm",
                            timestamp = System.currentTimeMillis()
                        )
                    )

                    val updated = repo.allEntries()
                    withContext(Dispatchers.Main) {
                        entries = updated
                    }
                }
            }
        ) {
            Text("Add dummy entry")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(entries) { entry ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = entry.mood,
                            style = MaterialTheme.typography.labelSmall
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = entry.content,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = formatTimestamp(entry.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

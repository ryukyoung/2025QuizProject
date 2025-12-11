package com.example.a2025_quizproject

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RankingScreen(onNavigateToMain: () -> Unit) {
    val rankings = QuizRepository.rankingList
    val groupedRankings = rankings.groupBy { it.topic }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🏆 명예의 전당") },
                navigationIcon = {
                    IconButton(onClick = {
                        playClickSound(context)
                        onNavigateToMain()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로 가기")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp)) {
            if (rankings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("아직 등록된 랭킹이 없습니다. 퀴즈를 풀어보세요!")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    groupedRankings.forEach { (topic, records) ->
                        stickyHeader {
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(vertical = 8.dp)
                            )
                        }
                        itemsIndexed(records) { index, record ->
                            RankingCard(rank = index + 1, record = record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RankingCard(rank: Int, record: RankingRecord) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (rank == 1) Color(0xFFFFD700) else MaterialTheme.colorScheme.surfaceVariant)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "$rank 위", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
                if (rank == 1) Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "${record.score} 점", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = record.date, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}
package com.example.a2025_quizproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(onNavigateToMain: () -> Unit) {
    val wrongQuestions = QuizRepository.wrongQuestions
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("나의 오답 노트") },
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
            if (wrongQuestions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "아직 틀린 문제가 없어요!", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(wrongQuestions) { question ->
                        IncorrectAnswerCard(questionText = question.questionText, correctAnswer = question.options[question.answerIndex])
                    }
                }
            }
        }
    }
}

@Composable
fun IncorrectAnswerCard(questionText: String, correctAnswer: String) {
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Q. $questionText", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "정답: $correctAnswer", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
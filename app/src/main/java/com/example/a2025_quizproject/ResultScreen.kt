package com.example.a2025_quizproject

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ResultScreen(
    score: Int,
    totalQuestions: Int,
    wrongAnswersString: String,
    topicTitle: String,
    onNavigateToMain: () -> Unit
) {
    val context = LocalContext.current
    val wrongIndices = if (wrongAnswersString == "none") emptyList() else wrongAnswersString.split(",").mapNotNull { it.toIntOrNull() }
    val questions = QuizRepository.getQuestionsByTopic(topicTitle)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "퀴즈 종료!", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        val finalScore = if (totalQuestions > 0) (score.toFloat() / totalQuestions.toFloat() * 100).toInt() else 0
        Text(text = "$finalScore 점", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = "(총 $totalQuestions 문제 중 $score 개 정답)", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(32.dp))

        if (wrongIndices.isNotEmpty()) {
            Text(text = "틀린 문제 확인하기", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))

            wrongIndices.forEach { index ->
                if (index < questions.size) {
                    val question = questions[index]
                    IncorrectAnswerCard(questionText = question.questionText, correctAnswer = question.options[question.answerIndex])
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            Text(text = "100점! 모든 문제를 맞히셨습니다!", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                playClickSound(context)
                onNavigateToMain()
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("메인으로 돌아가기")
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
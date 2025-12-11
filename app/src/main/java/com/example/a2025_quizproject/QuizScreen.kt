package com.example.a2025_quizproject

import android.media.MediaPlayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.ArrowForward

@Composable
fun QuizScreen(
    topicTitle: String,
    onNavigateToResult: (Int, Int, String) -> Unit
) {
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    val wrongQuestionIndices = remember { mutableListOf<Int>() }
    val context = LocalContext.current

    val questions = remember(topicTitle) { QuizRepository.getQuestionsByTopic(topicTitle) }

    val progress by animateFloatAsState(
        targetValue = (currentQuestionIndex + 1) / questions.size.toFloat(),
        label = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (questions.isNotEmpty()) {
            val currentQuestion = questions[currentQuestionIndex]

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Q${currentQuestionIndex + 1}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = Color.LightGray.copy(alpha = 0.3f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "/${questions.size}",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))


                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = topicTitle,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentQuestion.questionText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 32.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))


                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(currentQuestion.options) { index, optionText ->
                        DesignOptionCard(
                            optionText = optionText,
                            isSelected = (selectedOptionIndex == index),
                            onOptionSelected = {
                                playClickSound(context)
                                selectedOptionIndex = index
                            }
                        )
                    }
                }
            }


            Button(
                onClick = {
                    try {
                        if (selectedOptionIndex == currentQuestion.answerIndex) {
                            val mp = MediaPlayer.create(context, R.raw.correct_sound)
                            mp.start()
                            mp.setOnCompletionListener { it.release() }
                            score++
                        } else {
                            val mp = MediaPlayer.create(context, R.raw.wrong_sound)
                            mp.start()
                            mp.setOnCompletionListener { it.release() }
                            wrongQuestionIndices.add(currentQuestionIndex)
                        }
                    } catch (e: Exception) {
                        if (selectedOptionIndex == currentQuestion.answerIndex) score++ else wrongQuestionIndices.add(currentQuestionIndex)
                    }

                    if (currentQuestionIndex < questions.size - 1) {
                        currentQuestionIndex++
                        selectedOptionIndex = -1
                    } else {
                        wrongQuestionIndices.forEach { index -> QuizRepository.addWrongQuestion(questions[index]) }
                        QuizRepository.addRanking(score, topicTitle)

                        val wrongAnswersString = if (wrongQuestionIndices.isEmpty()) "none" else wrongQuestionIndices.joinToString(",")
                        onNavigateToResult(score, questions.size, wrongAnswersString)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(elevation = 8.dp, shape = RoundedCornerShape(16.dp)), // 버튼 그림자
                shape = RoundedCornerShape(16.dp),
                enabled = (selectedOptionIndex != -1),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = if (currentQuestionIndex < questions.size - 1) "다음 문제" else "결과 보기",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("문제를 불러올 수 없습니다.") }
        }
    }
}

@Composable
fun DesignOptionCard(optionText: String, isSelected: Boolean, onOptionSelected: () -> Unit) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.White
    val textColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOptionSelected)
            .border(width = if(isSelected) 2.dp else 0.dp, color = borderColor, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f))
                    .padding(6.dp)
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

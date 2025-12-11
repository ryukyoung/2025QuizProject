package com.example.a2025_quizproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a2025_quizproject.ui.theme._2025_QuizProjectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _2025_QuizProjectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    QuizAppNavigation()
                }
            }
        }
    }
}

@Composable
fun QuizAppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "main") {

        composable("main") {
            MainScreen(
                onNavigateToQuiz = { topic -> navController.navigate("quiz/$topic") },
                onNavigateToReview = { navController.navigate("review") },
                onNavigateToRanking = { navController.navigate("ranking") }
            )
        }

        composable("quiz/{topic}") { navBackStackEntry ->
            val topic = navBackStackEntry.arguments?.getString("topic") ?: "일반 상식 🧠"
            QuizScreen(
                topicTitle = topic,
                onNavigateToResult = { score, total, wrongAnswers ->
                    navController.navigate("result/$score/$total/$wrongAnswers/$topic")
                }
            )
        }

        composable("result/{score}/{total}/{wrongAnswers}/{topic}") { navBackStackEntry ->
            val score = navBackStackEntry.arguments?.getString("score")?.toIntOrNull() ?: 0
            val total = navBackStackEntry.arguments?.getString("total")?.toIntOrNull() ?: 1
            val wrongAnswers = navBackStackEntry.arguments?.getString("wrongAnswers") ?: "none"
            val topic = navBackStackEntry.arguments?.getString("topic") ?: "일반 상식 🧠"

            ResultScreen(
                score = score,
                totalQuestions = total,
                wrongAnswersString = wrongAnswers,
                topicTitle = topic,
                onNavigateToMain = { navController.navigate("main") }
            )
        }

        composable("review") {
            ReviewScreen(onNavigateToMain = { navController.navigate("main") })
        }

        composable("ranking") {
            RankingScreen(onNavigateToMain = { navController.navigate("main") })
        }
    }
}
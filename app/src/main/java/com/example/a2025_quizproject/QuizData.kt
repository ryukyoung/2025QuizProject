package com.example.a2025_quizproject

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.vector.ImageVector


data class QuizTopic(val title: String, val icon: ImageVector)

val quizTopics = listOf(
    QuizTopic(title = "일반 상식", icon = Icons.Default.Book),
    QuizTopic(title = "영화", icon = Icons.Default.Movie),
    QuizTopic(title = "과학", icon = Icons.Default.Science)
)


data class QuizQuestion(
    val questionText: String,
    val options: List<String>,
    val answerIndex: Int
)


val generalQuestions = listOf(
    QuizQuestion("대한민국의 수도는?", listOf("부산", "서울", "인천", "대구"), 1),
    QuizQuestion("1 + 1 = ?", listOf("1", "2", "3", "4"), 1),
    QuizQuestion("지구에서 가장 큰 바다는?", listOf("태평양", "대서양", "인도양", "북극해"), 0),
    QuizQuestion("세종대왕이 만든 글자는?", listOf("한글", "한자", "로마자", "가나"), 0),
    QuizQuestion("임진왜란 때 거북선을 만든 장군은?", listOf("김유신", "강감찬", "이순신", "장보고"), 2),
    QuizQuestion("사과의 색깔은 보통 무슨 색인가?", listOf("파란색", "검은색", "빨간색", "보라색"), 2),
    QuizQuestion("신호등의 정지 신호 색깔은?", listOf("초록색", "노란색", "빨간색", "파란색"), 2),
    QuizQuestion("1년은 며칠인가?", listOf("300일", "365일", "400일", "100일"), 1),
    QuizQuestion("물(H2O)이 얼면 무엇이 되는가?", listOf("수증기", "물방울", "얼음", "눈"), 2),
    QuizQuestion("대한민국의 국기는?", listOf("성조기", "태극기", "일장기", "오성홍기"), 1)
)

val movieQuestions = listOf(
    QuizQuestion("'아이언맨'의 주인공 이름은?", listOf("토니 스타크", "스티브 로저스", "브루스 웨인", "피터 파커"), 0),
    QuizQuestion("겨울왕국의 주제곡은?", listOf("Let It Go", "Into the Unknown", "Do You Want to Build a Snowman", "Love Is an Open Door"), 0),
    QuizQuestion("봉준호 감독의 아카데미 수상작은?", listOf("괴물", "설국열차", "기생충", "옥자"), 2),
    QuizQuestion("해리포터가 다니는 마법 학교 이름은?", listOf("호그와트", "덤스트랭", "보바통", "일버르모니"), 0),
    QuizQuestion("영화 '타이타닉'의 감독은?", listOf("스티븐 스필버그", "제임스 카메론", "크리스토퍼 놀란", "마틴 스코세이지"), 1),
    QuizQuestion("마블의 빌런 '타노스'가 모으는 보석은?", listOf("드래곤볼", "인피니티 스톤", "마법의 돌", "크립토나이트"), 1),
    QuizQuestion("영화 '부산행'에 나오는 괴물은?", listOf("드라큘라", "늑대인간", "좀비", "외계인"), 2),
    QuizQuestion("애니메이션 '토이 스토리'의 주인공 카우보이 인형은?", listOf("버즈", "우디", "제시", "포키"), 1),
    QuizQuestion("영화 '명량'의 주인공은?", listOf("이순신", "원균", "권율", "신립"), 0),
    QuizQuestion("스타워즈에 나오는 광선검의 이름은?", listOf("레이저 블레이드", "라이트 세이버", "빔 소드", "포스 검"), 1)
)

val scienceQuestions = listOf(
    QuizQuestion("만유인력을 발견한 사람은?", listOf("아인슈타인", "뉴턴", "갈릴레이", "에디슨"), 1),
    QuizQuestion("물의 화학식은?", listOf("CO2", "H2O", "NaCl", "O2"), 1),
    QuizQuestion("태양계의 중심에 있는 별은?", listOf("지구", "달", "태양", "목성"), 2),
    QuizQuestion("공룡이 멸종한 이유는?", listOf("빙하기", "화산 폭발", "운석 충돌", "정확히 모름(여러 가설)"), 3),
    QuizQuestion("빛의 속도는 초속 약 얼마인가?", listOf("30만 km", "10만 km", "340 m", "무한대"), 0),
    QuizQuestion("식물이 빛을 이용해 양분을 만드는 작용은?", listOf("호흡", "광합성", "증산작용", "소화"), 1),
    QuizQuestion("지구의 위성은?", listOf("달", "화성", "금성", "태양"), 0),
    QuizQuestion("사람의 몸 뼈 개수는 성인 기준 약 몇 개인가?", listOf("100개", "206개", "300개", "500개"), 1),
    QuizQuestion("물은 몇 도에서 끓는가 (1기압 기준)?", listOf("50도", "80도", "100도", "150도"), 2),
    QuizQuestion("전구를 발명한 사람은?", listOf("테슬라", "에디슨", "벨", "라이트 형제"), 1)
)


data class RankingRecord(val score: Int, val date: String, val topic: String)

object QuizRepository {
    val wrongQuestions = mutableListOf<QuizQuestion>()
    val rankingList = mutableListOf<RankingRecord>()

    fun addWrongQuestion(question: QuizQuestion) {
        if (!wrongQuestions.contains(question)) wrongQuestions.add(question)
    }

    fun addRanking(score: Int, topic: String) {
        val currentDateTime = java.text.SimpleDateFormat("MM/dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        rankingList.add(RankingRecord(score, currentDateTime, topic))
        rankingList.sortByDescending { it.score }
    }

    fun getQuestionsByTopic(topicTitle: String): List<QuizQuestion> {
        return when (topicTitle) {
            "일반 상식" -> generalQuestions
            "영화" -> movieQuestions
            "과학" -> scienceQuestions
            else -> generalQuestions
        }
    }
}


fun playClickSound(context: Context) {
    try {
        val mp = MediaPlayer.create(context, R.raw.click_sound)
        mp.start()
        mp.setOnCompletionListener { it.release() }
    } catch (e: Exception) {

    }
}
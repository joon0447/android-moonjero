package studio.daily.moonjero.core.constants

object Constants {
    object Urls {
        const val TERMS_OF_SERVICE = "https://sheer-mimosa-20f.notion.site/2b658b8d8e6c80f386e1ef1910dbff34?source=copy_link"
        const val PRIVACY_POLICY = "https://sheer-mimosa-20f.notion.site/2b658b8d8e6c80f3b531fac9f5c798b6?source=copy_link"
        const val PURCHASE_POLICY = "https://sheer-mimosa-20f.notion.site/2b658b8d8e6c8057996ec5c64da4a7b2?source=copy_link"
    }

    object QuizConstants {
        const val DEFAULT_QUESTION_TYPE = "객관식"
        const val DEFAULT_DIFFICULTY = "쉬움"
        const val DEFAULT_MAX_QUESTION = 10

        val QUESTION_TYPES = listOf("객관식", "단답식", "OX", "서술형")
        val DIFFICULTIES = listOf("쉬움", "보통", "어려움")

        val DIFFICULTY_DESCRIPTIONS = mapOf(
            "쉬움" to "기본 개념과 단순한 적응 문제",
            "보통" to "응용 문제와 중간 수준의 사고력 요구",
            "어려움" to "복합적 사고와 심화 분석이 필요한 문제"
        )

        val MAX_QUESTIONS = listOf(10,20,30,40,50)
    }
}
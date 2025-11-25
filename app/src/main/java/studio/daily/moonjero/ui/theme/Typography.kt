package studio.daily.moonjero.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Typography

val Pretendard = FontFamily(
    Font(R.font.pretendardextralight, FontWeight.ExtraLight),
    Font(R.font.pretendardlight, FontWeight.Light),
    Font(R.font.pretendardregular, FontWeight.Normal),
    Font(R.font.pretendardsemibold, FontWeight.SemiBold),
    Font(R.font.pretendardbold, FontWeight.Bold),
    Font(R.font.pretendardextrabold, FontWeight.ExtraBold)
)

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Bold,
    ),
    titleLarge = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Normal,
    ),
    bodyMedium = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.Light,
    ),
    labelSmall = TextStyle(
        fontFamily = Pretendard,
        fontWeight = FontWeight.ExtraLight,
    )
)
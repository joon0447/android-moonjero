package studio.daily.moonjero.feature.mypage.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.ui.theme.Membership_lite
import studio.daily.moonjero.ui.theme.Membership_plus
import studio.daily.moonjero.ui.theme.Membership_pro
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun MembershipTag(
    membership: String
) {
    val text = membership.uppercase()
    val backgroundColor = when(membership) {
        "lite" -> Membership_lite
        "plus" -> Membership_plus
        "pro" -> Membership_pro
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontFamily = Pretendard,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
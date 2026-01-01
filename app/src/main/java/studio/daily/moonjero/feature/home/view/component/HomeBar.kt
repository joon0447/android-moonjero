package studio.daily.moonjero.feature.home.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Membership_lite
import studio.daily.moonjero.ui.theme.Membership_plus
import studio.daily.moonjero.ui.theme.Membership_pro
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun HomeBar(
    onClickMyPage: () -> Unit,
    onClickAd: () -> Unit,
    membership: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.transpernt_logo),
                contentDescription = "logo",
                modifier = Modifier.size(60.dp)
            )
            if (membership == "lite" || membership == "plus" || membership == "pro") {
                MembershipTag(membership)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.play_ad_slate),
                contentDescription = "ad",
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onClickAd() }
            )
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "mypage",
                tint = Gray,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onClickMyPage() }
            )
        }

    }
}

@Composable
private fun MembershipTag(
    membership: String
) {
    val text = membership.uppercase()
    val backgroundColor = when (membership) {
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
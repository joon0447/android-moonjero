package studio.daily.moonjero.feature.mypage.view.component

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray40
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun MyPageTermsAndPolicy() {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = stringResource(R.string.mypage_termsAndPolicy_title),
            fontFamily = Pretendard,
            fontSize = 16.sp,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinkCard(
            icon = R.drawable.shield_icon,
            title = stringResource(R.string.mypage_privacy_policy_title),
            subtitle = stringResource(R.string.mypage_privacy_policy_subtitle),
            onClick = {
                val intent =
                    Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.PRIVACY_POLICY))
                context.startActivity(intent)
            }
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinkCard(
            icon = R.drawable.file_icon,
            title = stringResource(R.string.mypage_terms_title),
            subtitle = stringResource(R.string.mypage_terms_subtitle),
            onClick = {
                val intent =
                    Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.TERMS_OF_SERVICE))
                context.startActivity(intent)
            }
        )
    }
}

@Composable
private fun LinkCard(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Gray80, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable {
                    onClick()
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = "shield",
                modifier = Modifier.size(30.dp),
                tint = Primary
            )
            Column(
                modifier = Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    fontFamily = Pretendard,
                    fontSize = 12.sp,
                    color = Gray,
                    fontWeight = FontWeight.Normal
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "arrow",
                tint = Gray40,
                modifier = Modifier
                    .size(24.dp)
            )
        }
    }

}
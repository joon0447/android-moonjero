package studio.daily.moonjero.feature.shop.view.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.core.user.model.ActiveSubscription
import studio.daily.moonjero.feature.shop.model.MembershipTier
import studio.daily.moonjero.feature.shop.model.SubscriptionPlan
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Green
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun SubscriptionSection(
    currentSubscription: ActiveSubscription?,
    onSubscribe: (MembershipTier) -> Unit
) {
    val lite = SubscriptionPlan(
        tier = MembershipTier.LITE,
        title = "Lite",
        price = "₩3,900",
        features = listOf("월 30 크레딧 지급", "최대 30 페이지 분량 PDF 업로드 가능")
    )

    val plus = SubscriptionPlan(
        tier = MembershipTier.PLUS,
        title = "Plus",
        price = "₩7,900",
        features = listOf("월 100 크레딧 지급", "보관함 DB 저장 (구독 후 사용한 기록만 저장됩니다.)", "최대 50 페이지 분량 PDF 업로드 가능", "최대 40 문항 생성 가능")
    )

    val pro = SubscriptionPlan(
        tier = MembershipTier.PRO,
        title = "Pro",
        price = "₩14,900",
        features = listOf(
            "월 300 크레딧 지급",
            "보관함 DB 저장 (구독 후 사용한 기록만 저장됩니다.)",
            "최대 100 페이지 분량 PDF 업로드 가능",
            "어려움 난이도 문제 생성",
            "최대 50 문항 생성 가능"
        )

    )

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SubscriptionCard(
            plan = lite,
            onClick = { onSubscribe(MembershipTier.LITE) },
            isCurrent = currentSubscription?.tier == "lite"
        )
        SubscriptionCard(
            plan = plus,
            onClick = { onSubscribe(MembershipTier.PLUS) },
            isCurrent = currentSubscription?.tier == "plus"
        )
        SubscriptionCard(
            plan = pro,
            onClick = { onSubscribe(MembershipTier.PRO) },
            isCurrent = currentSubscription?.tier == "pro"
        )
    }
}

@Composable
private fun SubscriptionCard(
    plan: SubscriptionPlan,
    onClick: () -> Unit,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val mainColor = when (plan.tier) {
        MembershipTier.LITE -> Color(0xFF5D98A2)
        MembershipTier.PLUS -> Color(0xFF90B91E)
        MembershipTier.PRO -> Color(0xFFF0A123)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(2.dp, mainColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = plan.title,
                fontFamily = Pretendard,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.price,
                    fontFamily = Pretendard,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
                Text(
                    text = "/월",
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Gray
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            plan.features.forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "prefix",
                        tint = Green,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = feature,
                        fontFamily = Pretendard,
                        fontSize = 16.sp,
                        color = Gray,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onClick() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = mainColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = if(!isCurrent) stringResource(R.string.shop_subscribe_button) else stringResource(R.string.shop_subscribe_already),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(vertical = 5.dp)
                )
            }
        }
    }
}


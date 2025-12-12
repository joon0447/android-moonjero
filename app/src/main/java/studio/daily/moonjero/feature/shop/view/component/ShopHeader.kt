package studio.daily.moonjero.feature.shop.view.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import studio.daily.moonjero.feature.shop.model.ShopTab
import studio.daily.moonjero.feature.shop.model.ShopUiState
import studio.daily.moonjero.feature.shop.viewmodel.ShopViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun ShopHeader(
    uiState: ShopUiState,
    viewModel: ShopViewModel
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Gray60)
            .padding(8.dp)
    ) {
        Row {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { viewModel.onTabSelected(ShopTab.SUBSCRIBE) }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (uiState.selectedTab == ShopTab.SUBSCRIBE) Color.White else Gray60),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.shop_subscribe),
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    color = if (uiState.selectedTab == ShopTab.SUBSCRIBE) Primary else Gray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { viewModel.onTabSelected(ShopTab.CREDIT) }
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (uiState.selectedTab == ShopTab.CREDIT) Color.White else Gray60),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.shop_credit),
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    color = if (uiState.selectedTab == ShopTab.CREDIT) Primary else Gray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }
        }
    }
}
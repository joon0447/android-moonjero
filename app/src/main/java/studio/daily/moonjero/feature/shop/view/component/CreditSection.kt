package studio.daily.moonjero.feature.shop.view.component

import android.app.Activity
import android.icu.text.DecimalFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.ProductDetails
import studio.daily.moonjero.R
import studio.daily.moonjero.core.billing.util.BillingConstants
import studio.daily.moonjero.feature.shop.model.Credit
import studio.daily.moonjero.feature.shop.viewmodel.ShopViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray90
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun CreditSection(
    viewModel: ShopViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity

    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            products
                .filter { it.productType == BillingClient.ProductType.INAPP }
                .sortedBy { product ->
                    when (product.productId) {
                        BillingConstants.CREDIT_10 -> 1
                        BillingConstants.CREDIT_30 -> 2
                        BillingConstants.CREDIT_50 -> 3
                        BillingConstants.CREDIT_100 -> 4
                        else -> 999
                    }
                }
                .forEach { product ->
                    CreditCard(
                        productDetails = product,
                        onClick = {
                            activity?.let {
                                viewModel.purchaseProduct(it, product)
                            }
                        }
                    )
                }
        }
    }
}

@Composable
private fun CreditCard(
    productDetails: ProductDetails,
    onClick: () -> Unit
) {
    val creditAmount = when (productDetails.productId) {
        BillingConstants.CREDIT_10 -> 10
        BillingConstants.CREDIT_30 -> 30
        BillingConstants.CREDIT_50 -> 50
        BillingConstants.CREDIT_100 -> 100
        else -> 0
    }

    val price = productDetails.oneTimePurchaseOfferDetails?.formattedPrice ?: "₩0"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Gray90)
            .border(1.dp, Gray, shape = RoundedCornerShape(12.dp))
            .clickable {
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.credit_icon),
                        contentDescription = "credit",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$creditAmount 크레딧",
                        fontFamily = Pretendard,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "문제 생성 ${creditAmount}회",
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Gray
                )
            }
            Text(
                text = price,
                fontFamily = Pretendard,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}
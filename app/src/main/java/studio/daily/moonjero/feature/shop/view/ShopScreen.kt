package studio.daily.moonjero.feature.shop.view

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import studio.daily.moonjero.R
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.feature.shop.model.ShopTab
import studio.daily.moonjero.feature.shop.view.component.CreditSection
import studio.daily.moonjero.feature.shop.view.component.ShopFooter
import studio.daily.moonjero.feature.shop.view.component.ShopHeader
import studio.daily.moonjero.feature.shop.view.component.SubscriptionSection
import studio.daily.moonjero.feature.shop.viewmodel.ShopViewModel

@Composable
fun ShopScreen(
    viewModel: ShopViewModel = hiltViewModel()
) {
    val currentSubscription by viewModel.currentSubscription.collectAsState()

    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.getCurrentSubscription()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        ShopHeader(
            uiState = uiState,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.height(35.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            if(uiState.selectedTab == ShopTab.SUBSCRIBE) {
                SubscriptionSection(
                    currentSubscription = currentSubscription,
                    onSubscribe = {tier ->
                        val activity = context as? Activity
                        if (activity != null) {
                            if(currentSubscription != null) {
                                viewModel.changeSubscription(activity, tier)
                            } else {
                                viewModel.purchaseSubscription(activity, tier)
                            }

                        }
                    }
                )
            } else {
                CreditSection()
            }
            Spacer(modifier = Modifier.height(30.dp))
            ShopFooter(
                onTerms = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.TERMS_OF_SERVICE))
                    context.startActivity(intent)
                },
                onPolicy = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.PURCHASE_POLICY))
                    context.startActivity(intent)
                }
            )
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
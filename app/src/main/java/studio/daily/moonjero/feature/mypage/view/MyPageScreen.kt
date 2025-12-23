package studio.daily.moonjero.feature.mypage.view

import android.widget.Space
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.mypage.view.component.DeleteAccountDialog
import studio.daily.moonjero.feature.mypage.view.component.MyPageAccountInfo
import studio.daily.moonjero.feature.mypage.view.component.MyPageBar
import studio.daily.moonjero.feature.mypage.view.component.MyPageHeader
import studio.daily.moonjero.feature.mypage.view.component.MyPageInfo
import studio.daily.moonjero.feature.mypage.view.component.MyPageTermsAndPolicy
import studio.daily.moonjero.feature.mypage.viewmodel.MyPageViewModel

@Composable
fun MyPageScreen(
    navController: NavHostController,
    viewModel: MyPageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val membership by viewModel.userMembership.collectAsStateWithLifecycle()


    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            navController.navigate("auth") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(uiState.isAccountDeleted) {
        if (uiState.isAccountDeleted) {
            navController.navigate("auth") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        }
    }

    if (showDeleteDialog) {
        DeleteAccountDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                viewModel.deleteAccount()
                showDeleteDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MyPageBar(
            onBack = {
                navController.popBackStack()
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        MyPageHeader(
            email = uiState.userEmail,
            credit = uiState.credit,
            membership = membership
        )
        Spacer(modifier = Modifier.height(20.dp))
        MyPageTermsAndPolicy()
        Spacer(modifier = Modifier.height(24.dp))
        MyPageInfo()
        Spacer(modifier = Modifier.height(24.dp))
        MyPageAccountInfo(
            onLogout = { viewModel.logout() },
            onDelete = { showDeleteDialog = true }
        )
    }
}
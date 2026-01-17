package studio.daily.moonjero.feature.home.view

import android.app.Activity
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.google.android.play.integrity.internal.ac
import kotlinx.coroutines.launch
import studio.daily.moonjero.R
import studio.daily.moonjero.core.admob.AdManager
import studio.daily.moonjero.core.util.FileUtils
import studio.daily.moonjero.feature.home.view.component.AdDialog
import studio.daily.moonjero.feature.home.view.component.CreditDialog
import studio.daily.moonjero.feature.home.view.component.HomeBar
import studio.daily.moonjero.feature.home.view.component.HomeHeader
import studio.daily.moonjero.feature.home.view.component.HomeUpload
import studio.daily.moonjero.feature.home.view.component.PageDialog
import studio.daily.moonjero.feature.home.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    navController: NavHostController
) {
    val context = LocalContext.current
    val activity = context as Activity
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsState()
    val membership by viewModel.userMembership.collectAsStateWithLifecycle()
    var showPageDialog by remember { mutableStateOf(false) }
    var showAdDialog by remember { mutableStateOf(false) }
    var showCreditDialog by remember { mutableStateOf(false) }
    var filePage by remember { mutableStateOf(0) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val fileInfo = FileUtils.getFileInfo(context, it)

            if (fileInfo == null) {
                viewModel.setError("파일 정보를 가져올 수 없습니다.")
                return@rememberLauncherForActivityResult
            }

            if (!FileUtils.isValidFileType(fileInfo.mimeType)) {
                viewModel.setError("PDF 또는 이미지 파일만 업로드 가능합니다.")
                return@rememberLauncherForActivityResult
            }

            if (fileInfo.size > 10 * 1024 * 1024) {
                viewModel.setError("파일 크기는 10MB 이하만 가능합니다.")
                return@rememberLauncherForActivityResult
            }

            if (fileInfo.mimeType.contains("pdf")) {
                if (fileInfo.pageCount == null) {
                    viewModel.setError("파일 페이지를 확인할 수 없습니다.")
                    return@rememberLauncherForActivityResult
                }
                val pageCount = fileInfo.pageCount
                val maxPage = viewModel.getMaxPagesForMembership(membership)

                if (pageCount > maxPage) {
                    filePage = pageCount
                    showPageDialog = true
                    return@rememberLauncherForActivityResult
                }
            }

            viewModel.onFileSelected(fileInfo)
            navController.navigate("quiz_generate")
        }
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
            viewModel.clearError()
        }
    }

    if (showPageDialog) {
        PageDialog(
            onConfirm = {
                showPageDialog = false
                filePage = 0
            },
            pageCount = filePage
        )
    }

    if (showAdDialog) {
        AdDialog(
            onPlay = {
                showAdDialog = false
                viewModel.showRewardedAd(
                    activity = activity,
                    onAdWatched = {
                        viewModel.earnAdCredit()
                    },
                    onAdFailed = {
                        viewModel.loadRewardedAd(
                            onAdLoaded = {
                                viewModel.showRewardedAd(
                                    activity = activity,
                                    onAdWatched = {
                                        viewModel.earnAdCredit()
                                    },
                                    onAdFailed = {
                                        Toast.makeText(
                                            context,
                                            "광고를 불러올 수 없어요.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            },
                            onAdFailedToLoad = {
                                Toast.makeText(
                                    context,
                                    "광고를 불러올 수 없어요.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                        Toast.makeText(
                            context,
                            "광고를 불러오고 있어요.. 잠시 후 다시 실행해주세요.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            },
            onCancel = {
                showAdDialog = false
            }
        )
    }

    if(showCreditDialog) {
        CreditDialog(
            onConfirm = {
                showCreditDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        HomeBar(
            onClickMyPage = {
                navController.navigate("mypage")
            },
            onClickAd = {
                coroutineScope.launch {
                    val result = viewModel.canWatchAd()
                    result.onSuccess { (canWatch, message) ->
                        if(canWatch) {
                            showAdDialog = true
                        } else {
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        }
                    }.onFailure { error ->
                        Toast.makeText(
                            context,
                            "오류가 발생했습니다: ${error.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            membership = membership
        )
        HomeHeader(
            userEmail = uiState.userEmail,
            credit = uiState.credit,
            onQuestionClick = {
                showCreditDialog = true
            }
        )
        HomeUpload(
            onClick = {
                if(uiState.credit > 0) {
                    filePickerLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "image/*"
                        )
                    )
                } else {
                    Toast.makeText(
                        context,
                        "크레딧이 부족합니다. 광고를 시청하거나 크레딧을 구매해주세요.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
}
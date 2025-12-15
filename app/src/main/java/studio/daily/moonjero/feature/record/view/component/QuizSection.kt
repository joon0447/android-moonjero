package studio.daily.moonjero.feature.record.view.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import studio.daily.moonjero.R
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.feature.record.model.RecordUiState
import studio.daily.moonjero.feature.record.viewmodel.RecordViewModel
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Gray90
import studio.daily.moonjero.ui.theme.Pretendard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuizSection(
    quizRecords: List<QuizRecord>,
    uiState: RecordUiState,
    viewModel: RecordViewModel,
    navController: NavHostController,
) {
    if(uiState.showDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideDeleteDialog() },
            title = {
                Text(
                    text = stringResource(R.string.record_file_delete_dialog_title),
                    fontFamily = Pretendard,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    modifier = Modifier.fillMaxWidth(),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.record_file_delete_dialog_description),
                    fontFamily = Pretendard,
                    fontSize = 16.sp,
                    color = Gray,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Normal
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiState.recordToDelete?.let { recordId ->
                            viewModel.deleteQuizRecord(recordId)
                        }
                        viewModel.hideDeleteDialog()
                    }
                ) {
                    Text(
                        text = "삭제",
                        fontFamily = Pretendard,
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.hideDeleteDialog() }
                ) {
                    Text(
                        text = "취소",
                        fontFamily = Pretendard,
                        color = Gray,
                        fontSize = 14.sp
                    )
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }

    if(quizRecords.isEmpty()) {
        EmptyQuizState()
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(quizRecords) { record ->
                QuizRecordItem(
                    record = record,
                    onDelete = { viewModel.showDeleteDialog(record.id) },
                    onClick = {
                        navController.navigate("saved_quiz/${record.id}")
                    }
                )
            }
        }
    }
}

@Composable
private fun QuizRecordItem(
    record: QuizRecord,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    var icon = painterResource(R.drawable.multiple)
    when(record.questionType) {
        "단답식" -> icon = painterResource(  R.drawable.resource_short)
        "OX" -> icon = painterResource(R.drawable.ox)
        "서술형" -> icon = painterResource(R.drawable.description)
    }
    val name = if(record.fileName!!.length > 25) record.fileName.take(25) + "..."
    else record.fileName
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Gray80),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = icon,
                contentDescription = "quiz",
                modifier = Modifier.size(40.dp),
                tint = Color.Unspecified
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = record.questionType,
                fontFamily = Pretendard,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Gray
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = name,
                    fontFamily = Pretendard,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(record.createdAt)),
                        fontFamily = Pretendard,
                        fontSize = 12.sp,
                        color = Gray
                    )
                    Text(
                        text = "| ${record.questionCount} 문제",
                        fontFamily = Pretendard,
                        fontSize = 12.sp,
                        color = Gray
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "remove",
                tint = Gray,
                modifier = Modifier
                    .clickable {
                        onDelete()
                    }
            )
        }
    }
}

@Composable
private fun EmptyQuizState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "저장된 문제가 없습니다",
                fontFamily = Pretendard,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Gray
            )
        }
    }
}
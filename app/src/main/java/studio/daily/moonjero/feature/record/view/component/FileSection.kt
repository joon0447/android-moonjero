package studio.daily.moonjero.feature.record.view.component

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import studio.daily.moonjero.R
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.feature.record.model.RecordUiState
import studio.daily.moonjero.feature.record.viewmodel.RecordViewModel
import studio.daily.moonjero.ui.theme.Blue80
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun FileSection(
    navController: NavHostController,
    uiState: RecordUiState,
    viewModel: RecordViewModel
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
                            viewModel.deleteFileRecord(recordId)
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

    if (uiState.fileRecords.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.record_file_empty),
                fontFamily = Pretendard,
                fontSize = 12.sp,
                color = Gray,
                fontWeight = FontWeight.Normal
            )
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.fileRecords) { record ->
                FileRecordItem(
                    record = record,
                    onDelete = { viewModel.showDeleteDialog(record.id) },
                    onClick = {
                        navController.navigate("record_quiz_generate/${record.id}")
                    }
                )
            }
        }
    }
}


@Composable
private fun FileRecordItem(
    record: ExtractionRecord,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val fileName = if (record.fileName.length > 25) record.fileName.take(25) + "..."
    else record.fileName
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, Gray80),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = Blue80,
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.file_icon),
                    contentDescription = "file",
                    modifier = Modifier.size(28.dp),
                    tint = Primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = fileName,
                    fontFamily = Pretendard,
                    fontSize = 15.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${
                        java.text.SimpleDateFormat(
                            "yyyy-MM-dd HH:mm",
                            java.util.Locale.getDefault()
                        ).format(java.util.Date(record.extractedAt))
                    }",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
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
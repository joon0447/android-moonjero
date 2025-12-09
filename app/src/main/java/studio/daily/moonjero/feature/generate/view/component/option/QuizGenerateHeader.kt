package studio.daily.moonjero.feature.generate.view.component.option

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.core.datastore.model.ExtractionRecord
import studio.daily.moonjero.core.util.FileUtils
import studio.daily.moonjero.feature.home.model.FileInfo
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun QuizGenerateHeader(
    fileInfo: FileInfo?,
    recordInfo: ExtractionRecord? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(25.dp))
        Text(
            text = stringResource(R.string.quiz_generate_header_title),
            fontFamily = Pretendard,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Gray80)
                .border(
                    width = 1.dp,
                    color = Gray60,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Red)
                        .padding(12.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.file_icon),
                        contentDescription = "file",
                        tint = Color.White,
                        modifier =
                            Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when {
                        fileInfo != null -> {
                            Text(
                                text = fileInfo.name,
                                fontSize = 14.sp,
                                fontFamily = Pretendard,
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = FileUtils.formatFileSize(fileInfo.size),
                                    fontSize = 12.sp,
                                    fontFamily = Pretendard,
                                    color = Gray,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = "${fileInfo.pageCount} 페이지",
                                    fontSize = 12.sp,
                                    fontFamily = Pretendard,
                                    color = Gray,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }

                        recordInfo != null -> {
                            Text(
                                text = recordInfo.fileName,
                                fontSize = 14.sp,
                                fontFamily = Pretendard,
                                color = Color.Black,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = FileUtils.formatFileSize(recordInfo.fileSize),
                                    fontSize = 12.sp,
                                    fontFamily = Pretendard,
                                    color = Gray,
                                    fontWeight = FontWeight.Normal
                                )
                                Text(
                                    text = "${recordInfo.pageCount} 페이지",
                                    fontSize = 12.sp,
                                    fontFamily = Pretendard,
                                    color = Gray,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
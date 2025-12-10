package studio.daily.moonjero.feature.quiz.view.component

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
import studio.daily.moonjero.core.datastore.model.QuizRecord
import studio.daily.moonjero.core.util.FileUtils
import studio.daily.moonjero.feature.home.model.FileInfo
import studio.daily.moonjero.ui.theme.Gray
import studio.daily.moonjero.ui.theme.Gray60
import studio.daily.moonjero.ui.theme.Gray80
import studio.daily.moonjero.ui.theme.Pretendard

@Composable
fun QuizHeader(
    fileInfo: FileInfo? = null,
    record: ExtractionRecord? = null,
    quiz: QuizRecord? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                    if(quiz == null) {
                        val name = fileInfo?.name ?: record?.fileName ?: ""
                        val size = fileInfo?.size ?: record?.fileSize ?: 0L
                        val pageCount = fileInfo?.pageCount ?: record?.pageCount ?:0

                        Text(
                            text = name,
                            fontSize = 14.sp,
                            fontFamily = Pretendard,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if(quiz == null){
                                Text(
                                    text = FileUtils.formatFileSize(size),
                                    fontSize = 12.sp,
                                    fontFamily = Pretendard,
                                    color = Gray,
                                    fontWeight = FontWeight.Normal
                                )
                            }
                            Text(
                                text = "$pageCount 페이지",
                                fontSize = 12.sp,
                                fontFamily = Pretendard,
                                color = Gray,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    } else {
                        Text(
                            text = quiz.fileName ?: "",
                            fontSize = 14.sp,
                            fontFamily = Pretendard,
                            color = Color.Black,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = quiz.questionType,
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
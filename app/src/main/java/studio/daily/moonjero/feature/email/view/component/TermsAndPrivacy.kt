package studio.daily.moonjero.feature.email.view.component

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.daily.moonjero.R
import studio.daily.moonjero.core.constants.Constants
import studio.daily.moonjero.ui.theme.Pretendard
import studio.daily.moonjero.ui.theme.Primary

@Composable
fun TermsAndPrivacy(
    context: Context
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.email_terms),
            fontFamily = Pretendard,
            fontSize = 12.sp,
            color = Primary,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
                .clickable {
                    val intent =
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(Constants.Urls.TERMS_OF_SERVICE)
                        )
                    context.startActivity(intent)
                }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.email_policy),
            fontFamily = Pretendard,
            fontSize = 12.sp,
            color = Primary,
            fontWeight = FontWeight.Normal,
            modifier = Modifier
                .clickable {
                    val intent =
                        Intent(Intent.ACTION_VIEW, Uri.parse(Constants.Urls.PRIVACY_POLICY))
                    context.startActivity(intent)
                }
        )
    }
}
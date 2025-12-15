package studio.daily.moonjero.feature.home.view.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import studio.daily.moonjero.R
import studio.daily.moonjero.ui.theme.Gray

@Composable
fun HomeBar(
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            painter = painterResource(R.drawable.transpernt_logo),
            contentDescription = "logo",
            modifier = Modifier.size(60.dp)
        )
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "mypage",
            tint = Gray,
            modifier = Modifier
                .size(30.dp)
                .clickable { onClick() }
        )
    }
}
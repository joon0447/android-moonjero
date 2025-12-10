package studio.daily.moonjero.feature.record.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import studio.daily.moonjero.feature.record.viewmodel.RecordQuizGenerateViewModel

@Composable
fun RecordQuizGeneratingScreen(
    navController: NavHostController,
    quizGenerateViewModel: RecordQuizGenerateViewModel
) {
    LaunchedEffect(Unit) {
        quizGenerateViewModel.startGenerating()
    }
}
package studio.daily.moonjero.core.repository

import kotlinx.coroutines.flow.firstOrNull
import studio.daily.moonjero.core.data.UserPreferences
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val userPreferences: UserPreferences
){
    suspend fun isUserLoggedIn(): Boolean {
        return userPreferences.authToken.firstOrNull()?.isNotBlank() == true
    }
}
package studio.daily.moonjero.core.network

import retrofit2.http.Body
import retrofit2.http.POST
import studio.daily.moonjero.core.network.login.LoginRequest
import studio.daily.moonjero.core.network.login.LoginResponse

interface ApiService {

    @POST("/api/auth/check")
    suspend fun loginWithFirebase(
        @Body body: LoginRequest
    ): LoginResponse
}
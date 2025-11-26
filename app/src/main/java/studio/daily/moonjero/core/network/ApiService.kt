package studio.daily.moonjero.core.network

import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("/api/auth/check")
    suspend fun loginWithFirebase(
        @Body body: LoginRequest
    ): LoginResponse
}
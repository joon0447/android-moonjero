package studio.daily.moonjero.core.network

import retrofit2.http.Body
import retrofit2.http.POST
import studio.daily.moonjero.core.network.login.LoginRequest
import studio.daily.moonjero.core.network.login.LoginResponse
import studio.daily.moonjero.core.network.signup.SignUpRequest
import studio.daily.moonjero.core.network.signup.SignUpResponse

interface ApiService {

    @POST("/api/auth/check")
    suspend fun loginWithFirebase(
        @Body body: LoginRequest
    ): LoginResponse

    @POST("/api/auth/signup")
    suspend fun signUpWithFirebase(
        @Body body: SignUpRequest
    ): SignUpResponse
}
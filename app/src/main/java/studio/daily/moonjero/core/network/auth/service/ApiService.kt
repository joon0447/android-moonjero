package studio.daily.moonjero.core.network.auth.service

import retrofit2.http.Body
import retrofit2.http.POST
import studio.daily.moonjero.core.network.auth.model.kakao.KaKaoLoginResponse
import studio.daily.moonjero.core.network.auth.model.kakao.KakaoLoginRequest
import studio.daily.moonjero.core.network.auth.model.login.LoginRequest
import studio.daily.moonjero.core.network.auth.model.login.LoginResponse
import studio.daily.moonjero.core.network.auth.model.signup.SignUpRequest
import studio.daily.moonjero.core.network.auth.model.signup.SignUpResponse

interface ApiService {

    @POST("/api/auth/check")
    suspend fun loginWithFirebase(
        @Body body: LoginRequest
    ): LoginResponse

    @POST("/api/auth/signup")
    suspend fun signUpWithFirebase(
        @Body body: SignUpRequest
    ): SignUpResponse

    @POST("api/auth/kakao/login")
    suspend fun loginWithKakao(
        @Body body: KakaoLoginRequest
    ): KaKaoLoginResponse
}
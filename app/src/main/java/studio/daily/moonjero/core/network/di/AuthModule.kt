package studio.daily.moonjero.core.network.di

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import studio.daily.moonjero.feature.auth.manager.KakaoAuthManager
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideKakaoAuthManager(
        @ApplicationContext context: Context
    ): KakaoAuthManager {
        return KakaoAuthManager(context)
    }
}
package studio.daily.moonjero.core.network.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import studio.daily.moonjero.core.network.text.repository.TextExtractionRepository
import studio.daily.moonjero.core.network.text.repository.TextExtractionRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTextExtractionRepository(
        textExtractionRepositoryImpl: TextExtractionRepositoryImpl
    ): TextExtractionRepository
}
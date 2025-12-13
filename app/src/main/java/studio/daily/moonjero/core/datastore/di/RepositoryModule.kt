package studio.daily.moonjero.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import studio.daily.moonjero.core.datastore.repository.ExtractionRecordRepository
import studio.daily.moonjero.core.datastore.repository.ExtractionRecordRepositoryImpl
import studio.daily.moonjero.core.datastore.repository.QuizRecordRepository
import studio.daily.moonjero.core.datastore.repository.QuizRecordRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindExtractionRecordRepository(
        impl: ExtractionRecordRepositoryImpl
    ): ExtractionRecordRepository

    @Binds
    @Singleton
    abstract fun bindQuizRecordRepository(
        impl: QuizRecordRepositoryImpl
    ): QuizRecordRepository
}
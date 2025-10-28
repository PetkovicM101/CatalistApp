package com.example.myapplication.breeds.di
import com.example.myapplication.breeds.domain.CatRepository
import com.example.myapplication.breeds.domain.CatRepositoryImpl
import com.example.myapplication.breeds.domain.KtorFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return KtorFactory.build()
    }

    @Provides
    @Singleton
    fun provideCatRepository(client: HttpClient): CatRepository {
        return CatRepositoryImpl(client)
    }
}
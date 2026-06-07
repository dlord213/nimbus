package com.mirimomekiku.nimbus.di

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import com.mirimomekiku.nimbus.data.local.AppDatabase
import com.mirimomekiku.nimbus.data.local.ImportDao
import com.mirimomekiku.nimbus.domain.usecase.GameFetchUseCase
import com.mirimomekiku.nimbus.data.local.UserProfileDao
import com.mirimomekiku.nimbus.data.remote.RetroAchievementsApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePackageManager(@ApplicationContext context: Context): PackageManager {
        return context.packageManager
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "imported_games_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideImportDao(database: AppDatabase): ImportDao {
        return database.importDao()
    }

    @Provides
    @Singleton
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    @Singleton
    fun provideCollectionDao(database: AppDatabase): com.mirimomekiku.nimbus.data.local.CollectionDao {
        return database.collectionDao()
    }

    @Provides
    @Singleton
    fun provideRetroAchievementsApi(): RetroAchievementsApi {
        return Retrofit.Builder()
            .baseUrl("https://retroachievements.org/API/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetroAchievementsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGameFetchUseCase(
        packageManager: PackageManager,
        importDao: ImportDao
    ): GameFetchUseCase {
        return GameFetchUseCase(packageManager, importDao)
    }
}

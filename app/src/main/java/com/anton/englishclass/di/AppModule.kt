package com.anton.englishclass.di

import android.content.Context
import androidx.room.Room
import com.anton.englishclass.ai.AiProvider
import com.anton.englishclass.ai.OpenAiCompatibleProvider
import com.anton.englishclass.database.AppDatabase
import com.anton.englishclass.database.MIGRATION_1_2
import com.anton.englishclass.database.MIGRATION_2_3
import com.anton.englishclass.database.MIGRATION_3_4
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "english_class.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    @Singleton
    fun provideAiProvider(implementation: OpenAiCompatibleProvider): AiProvider = implementation
}

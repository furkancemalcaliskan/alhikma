package com.alhikma.android.di

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.alhikma.android.db.databases.HadithDatabase
import com.alhikma.android.db.databases.HadithDatabaseLegacy
import com.alhikma.android.db.databases.MIGRATION_REMOVE_OBSOLETE_CONTENT_BLOCKS
import com.alhikma.android.db.databases.ScholarsDatabase
import com.alhikma.android.db.databases.SearchIndexDatabase
import com.alhikma.android.db.databases.UserDatabase
import com.alhikma.android.db.databases.UserDatabaseLegacy
import com.alhikma.android.repository.hadith.HadithRepository
import com.alhikma.android.repository.hadith.SearchRepository
import com.alhikma.android.repository.userdata.UserRepository
import dagger.Module
import kotlinx.coroutines.Dispatchers
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAppDatabaseLegacy(app: Application): HadithDatabaseLegacy {
        val legacyDatabaseName = "sunnah_app_db"
        val databaseName = if (app.getDatabasePath(legacyDatabaseName).exists()) {
            legacyDatabaseName
        } else {
            "hadith_legacy_db"
        }
        return Room
            .databaseBuilder(app, HadithDatabaseLegacy::class.java, databaseName)
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDatabaseLegacy(app: Application): UserDatabaseLegacy {
        return Room
            .databaseBuilder(app, UserDatabaseLegacy::class.java, "user_db")
            .build()
    }

    @Provides
    @Singleton
    fun provideScholarsDatabase(app: Application): ScholarsDatabase {
        // This read-only reference database is refreshed from the matching version of the bundled asset.
        return Room
            .databaseBuilder(app, ScholarsDatabase::class.java, "scholars_db")
            .createFromAsset("scholars_info.db")
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideUserDatabase(app: Application): UserDatabase {
        return Room
            .databaseBuilder(app, UserDatabase::class.java, "user_db_2")
            .build()
    }

    @Provides
    @Singleton
    fun provideHadithDatabase(app: Application): HadithDatabase {
        // Existing installs keep their corpus and its SQLite journal at the original path.
        val legacyDatabaseName = "sunnahapp_db"
        val databaseName = if (app.getDatabasePath(legacyDatabaseName).exists()) {
            legacyDatabaseName
        } else {
            "hadith_db"
        }
        return Room
            .databaseBuilder(app, HadithDatabase::class.java, databaseName)
            .addMigrations(MIGRATION_REMOVE_OBSOLETE_CONTENT_BLOCKS)
            .fallbackToDestructiveMigration(false)
            .build()
    }

    @Provides
    @Singleton
    fun provideSearchDatabase(app: Application): SearchIndexDatabase {
        return Room
            .databaseBuilder(app, SearchIndexDatabase::class.java, "search_index")
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideHadithRepository2(hadithDb: HadithDatabase, scholarsDb: ScholarsDatabase): HadithRepository {
        return HadithRepository(hadithDb, scholarsDb.scholarsDao)
    }

    @Provides
    @Singleton
    fun provideUserRepository(hadithDb: HadithDatabase, userDb: UserDatabase): UserRepository {
        return UserRepository(hadithDb.hadithDao, userDb.dao)
    }

    @Provides
    @Singleton
    fun provideSearchRepository(searchDb: SearchIndexDatabase, hadithRepo: HadithRepository): SearchRepository {
        return SearchRepository( searchDb, hadithRepo)
    }
}

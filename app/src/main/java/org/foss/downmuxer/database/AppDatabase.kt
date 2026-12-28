package org.foss.downmuxer.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [DownloadsDatabaseField::class],
    version = 8,
    exportSchema = true,
    autoMigrations = []
)
abstract class AppDatabase : RoomDatabase() { abstract val downloadsDao: DownloadsDao }

object DownloaderDb {
    @Volatile
    private var instance: AppDatabase? = null
    fun getDatabase(context: Context): AppDatabase = instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
            context.applicationContext,
            klass = AppDatabase::class.java,
            name = "downloader.db"
        ).fallbackToDestructiveMigration(true).build().also { instance = it }
    }
}
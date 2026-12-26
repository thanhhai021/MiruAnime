package app.miruanime.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExtensionRepositoryEntity::class,
        InstalledExtensionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MiruAnimeDatabase : RoomDatabase() {
    abstract fun extensionDao(): ExtensionDao

    companion object {
        @Volatile
        private var INSTANCE: MiruAnimeDatabase? = null

        fun getInstance(context: Context): MiruAnimeDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiruAnimeDatabase::class.java,
                    "miruanime.db"
                ).build().also { INSTANCE = it }
            }
    }
}

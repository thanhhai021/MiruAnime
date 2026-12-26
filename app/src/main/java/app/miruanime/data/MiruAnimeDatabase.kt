package app.miruanime.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExtensionRepositoryEntity::class,
        InstalledExtensionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MiruAnimeDatabase : RoomDatabase() {
    abstract fun extensionDao(): ExtensionDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE installed_extensions ADD COLUMN manifestUrl TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE installed_extensions ADD COLUMN manifestSha256 TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE installed_extensions ADD COLUMN manifestJson TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        @Volatile
        private var INSTANCE: MiruAnimeDatabase? = null

        fun getInstance(context: Context): MiruAnimeDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiruAnimeDatabase::class.java,
                    "miruanime.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

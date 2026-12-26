package app.miruanime.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExtensionDao {
    @Query("SELECT * FROM extension_repositories ORDER BY name COLLATE NOCASE")
    fun observeRepositories(): Flow<List<ExtensionRepositoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRepository(repository: ExtensionRepositoryEntity)

    @Query("UPDATE extension_repositories SET enabled = :enabled WHERE id = :repositoryId")
    suspend fun setRepositoryEnabled(repositoryId: String, enabled: Boolean)

    @Query("DELETE FROM extension_repositories WHERE id = :repositoryId")
    suspend fun deleteRepository(repositoryId: String)

    @Query("SELECT * FROM installed_extensions ORDER BY name COLLATE NOCASE")
    fun observeInstalledExtensions(): Flow<List<InstalledExtensionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstalledExtension(extension: InstalledExtensionEntity)

    @Query("UPDATE installed_extensions SET enabled = :enabled WHERE id = :extensionId")
    suspend fun setExtensionEnabled(extensionId: String, enabled: Boolean)

    @Query("DELETE FROM installed_extensions WHERE id = :extensionId")
    suspend fun deleteInstalledExtension(extensionId: String)
}

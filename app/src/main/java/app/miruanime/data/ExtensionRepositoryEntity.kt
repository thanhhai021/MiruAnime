package app.miruanime.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "extension_repositories")
data class ExtensionRepositoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val indexUrl: String,
    val enabled: Boolean = true,
    val addedAtEpochMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "installed_extensions")
data class InstalledExtensionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val version: String,
    val repositoryId: String,
    val enabled: Boolean = true,
    val installedAtEpochMillis: Long = System.currentTimeMillis(),
    val manifestUrl: String,
    val manifestSha256: String,
    val manifestJson: String
)

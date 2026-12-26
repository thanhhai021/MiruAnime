package app.miruanime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.miruanime.core.extension.runtime.ExtensionPackageInstaller
import app.miruanime.core.extension.runtime.RepositoryIndexClient
import app.miruanime.core.extension.runtime.RepositoryIndexParser
import app.miruanime.data.ExtensionRepositoryEntity
import app.miruanime.data.InstalledExtensionEntity
import app.miruanime.data.MiruAnimeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = MiruAnimeDatabase.getInstance(applicationContext)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MarketplaceScreen(database)
                }
            }
        }
    }
}

@Composable
private fun MarketplaceScreen(database: MiruAnimeDatabase) {
    var indexUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var busyExtensionId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Add an HTTPS repository URL to discover anime sources.") }
    var catalogRepositoryId by remember { mutableStateOf("") }
    var entries by remember {
        mutableStateOf(emptyList<app.miruanime.core.extension.runtime.ExtensionCatalogEntry>())
    }
    val dao = database.extensionDao()
    val scope = rememberCoroutineScope()
    val repositories by dao.observeRepositories().collectAsState(initial = emptyList())
    val installed by dao.observeInstalledExtensions().collectAsState(initial = emptyList())

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MiruAnime", style = MaterialTheme.typography.headlineLarge)
        Text("Extension Marketplace", style = MaterialTheme.typography.titleMedium)
        Text(
            "Repositories are stored locally. Installations are verified and saved on this device.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = indexUrl,
            onValueChange = { indexUrl = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repository index URL") },
            placeholder = { Text("GitHub repository URL or direct index.json URL") },
            singleLine = true
        )
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    status = "Fetching repository index…"
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            val resolvedUrl = RepositoryIndexClient.normalizeIndexUrl(indexUrl)
                            val raw = RepositoryIndexClient().fetch(resolvedUrl).getOrThrow()
                            val loaded = RepositoryIndexParser().parse(raw, resolvedUrl).getOrThrow()
                            resolvedUrl to loaded
                        }
                    }
                    result.onSuccess { (resolvedUrl, loaded) ->
                        dao.upsertRepository(
                            ExtensionRepositoryEntity(
                                id = loaded.repository.id,
                                name = loaded.repository.name,
                                indexUrl = resolvedUrl,
                                enabled = true
                            )
                        )
                        catalogRepositoryId = loaded.repository.id
                        entries = loaded.extensions
                        status = "Loaded ${loaded.extensions.size} extension(s) from ${loaded.repository.name}."
                        indexUrl = ""
                    }.onFailure { error ->
                        status = error.message ?: "Could not load repository."
                    }
                    isLoading = false
                }
            },
            enabled = !isLoading && indexUrl.startsWith("https://") && indexUrl.isNotBlank()
        ) {
            Text(if (isLoading) "Loading…" else "Add / Refresh repository")
        }

        if (isLoading || busyExtensionId != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text(if (busyExtensionId != null) "Verifying and installing extension…" else status)
            }
        } else {
            Text(status, style = MaterialTheme.typography.bodySmall)
        }

        Text("Available extensions (${entries.size})", style = MaterialTheme.typography.titleMedium)
        if (entries.isEmpty()) {
            Text("Refresh a repository to load its catalog.", style = MaterialTheme.typography.bodySmall)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f, fill = false).height(220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    val isInstalled = installed.any { it.id == entry.id && it.version == entry.version }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(entry.name, style = MaterialTheme.typography.titleSmall)
                            Text("${entry.id} · v${entry.version} · API ${entry.apiVersion}")
                            Text("Language: ${entry.language}")
                            Text("Domains: ${entry.domains.joinToString()}")
                            Button(
                                onClick = {
                                    scope.launch {
                                        busyExtensionId = entry.id
                                        val result = withContext(Dispatchers.IO) {
                                            ExtensionPackageInstaller().downloadAndVerify(entry)
                                        }
                                        result.onSuccess { manifest ->
                                            dao.upsertInstalledExtension(
                                                InstalledExtensionEntity(
                                                    id = manifest.id,
                                                    name = manifest.name,
                                                    version = manifest.version,
                                                    repositoryId = catalogRepositoryId,
                                                    enabled = true,
                                                    manifestUrl = entry.manifestUrl,
                                                    manifestSha256 = manifest.sha256,
                                                    manifestJson = manifest.rawJson
                                                )
                                            )
                                            status = "Verified and installed ${manifest.name}."
                                        }.onFailure { error ->
                                            status = error.message ?: "Installation failed."
                                        }
                                        busyExtensionId = null
                                    }
                                },
                                enabled = busyExtensionId == null && !isInstalled
                            ) {
                                Text(if (isInstalled) "Installed" else "Install")
                            }
                        }
                    }
                }
            }
        }

        Text("Installed extensions (${installed.size})", style = MaterialTheme.typography.titleMedium)
        if (installed.isEmpty()) {
            Text("No extensions installed.", style = MaterialTheme.typography.bodySmall)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f, fill = true),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(installed, key = { it.id }) { extension ->
                    InstalledExtensionCard(
                        extension = extension,
                        onToggle = {
                            scope.launch {
                                dao.setExtensionEnabled(extension.id, !extension.enabled)
                            }
                        },
                        onRemove = {
                            scope.launch { dao.deleteInstalledExtension(extension.id) }
                        }
                    )
                }
            }
        }

        Text("Repositories (${repositories.size})", style = MaterialTheme.typography.titleMedium)
        repositories.forEach { repository ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(repository.name, style = MaterialTheme.typography.titleSmall)
                    Text(repository.indexUrl, style = MaterialTheme.typography.bodySmall)
                    Text(if (repository.enabled) "Enabled" else "Disabled")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            scope.launch {
                                dao.setRepositoryEnabled(repository.id, !repository.enabled)
                            }
                        }) {
                            Text(if (repository.enabled) "Disable" else "Enable")
                        }
                        Button(onClick = {
                            scope.launch { dao.deleteRepository(repository.id) }
                        }) {
                            Text("Remove")
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun InstalledExtensionCard(
    extension: InstalledExtensionEntity,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(extension.name, style = MaterialTheme.typography.titleSmall)
            Text("${extension.id} · v${extension.version}")
            Text(if (extension.enabled) "Enabled" else "Disabled")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onToggle) {
                    Text(if (extension.enabled) "Disable" else "Enable")
                }
                Button(onClick = onRemove) {
                    Text("Uninstall")
                }
            }
        }
    }
}

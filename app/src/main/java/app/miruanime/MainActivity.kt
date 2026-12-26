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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.miruanime.core.extension.runtime.ExtensionRepository
import app.miruanime.core.extension.runtime.ExtensionRepositoryManager
import app.miruanime.core.extension.runtime.RepositoryIndexClient
import app.miruanime.core.extension.runtime.RepositoryIndexParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MarketplaceScreen()
                }
            }
        }
    }
}

@Composable
private fun MarketplaceScreen() {
    var indexUrl by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Add an HTTPS repository URL to discover anime sources.") }
    var entries by remember { mutableStateOf(emptyList<app.miruanime.core.extension.runtime.ExtensionCatalogEntry>()) }
    var repositories by remember { mutableStateOf(emptyList<ExtensionRepository>()) }
    val manager = remember { ExtensionRepositoryManager() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("MiruAnime", style = MaterialTheme.typography.headlineLarge)
        Text("Extension Marketplace", style = MaterialTheme.typography.titleMedium)
        Text(
            "Add a community repository to inspect its available anime providers.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = indexUrl,
            onValueChange = { indexUrl = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Repository index URL") },
            placeholder = { Text("https://example.org/index.json") },
            singleLine = true
        )
        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    status = "Fetching repository index…"
                    entries = emptyList()
                    val result = withContext(Dispatchers.IO) {
                        RepositoryIndexClient().fetch(indexUrl)
                            .mapCatching { raw -> RepositoryIndexParser().parse(raw, indexUrl).getOrThrow() }
                    }
                    result.onSuccess { loaded ->
                        val repository = ExtensionRepository(
                            id = loaded.repository.id,
                            name = loaded.repository.name,
                            indexUrl = indexUrl
                        )
                        val addResult = manager.add(repository)
                        if (addResult.isSuccess || manager.all().any { it.id == repository.id }) {
                            repositories = manager.all()
                            entries = loaded.extensions
                            status = "Loaded ${loaded.extensions.size} extension(s) from ${loaded.repository.name}."
                        } else {
                            status = addResult.exceptionOrNull()?.message ?: "Could not add repository."
                        }
                    }.onFailure { error ->
                        status = error.message ?: "Could not load repository."
                    }
                    isLoading = false
                }
            },
            enabled = !isLoading && indexUrl.startsWith("https://") && indexUrl.isNotBlank()
        ) {
            Text(if (isLoading) "Loading…" else "Add repository")
        }

        if (isLoading) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text(status)
            }
        } else {
            Text(status, style = MaterialTheme.typography.bodySmall)
        }

        if (repositories.isNotEmpty()) {
            Text("Repositories", style = MaterialTheme.typography.titleMedium)
            repositories.forEach { repository ->
                Text("• ${repository.name}  —  ${repository.indexUrl}")
            }
        }

        if (entries.isNotEmpty()) {
            Text("Available extensions", style = MaterialTheme.typography.titleMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(entries, key = { it.id }) { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(entry.name, style = MaterialTheme.typography.titleSmall)
                            Text("${entry.id} · v${entry.version} · API ${entry.apiVersion}")
                            Text("Language: ${entry.language}")
                            if (entry.domains.isNotEmpty()) {
                                Text("Domains: ${entry.domains.joinToString()}")
                            }
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "No extensions loaded yet. This first marketplace screen lists catalog entries; installation comes next.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

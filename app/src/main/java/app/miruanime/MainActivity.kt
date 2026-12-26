package app.miruanime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.miruanime.core.extension.runtime.ExtensionCatalogEntry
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
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    MiruAnimeApp(database)
                }
            }
        }
    }
}

@Composable
private fun MarketplaceScreen(database: MiruAnimeDatabase) {
    var indexUrl by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    var busyExtensionId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var catalogRepositoryId by remember { mutableStateOf("") }
    var entries by remember { mutableStateOf(emptyList<ExtensionCatalogEntry>()) }

    val dao = database.extensionDao()
    val scope = rememberCoroutineScope()
    val repositories by dao.observeRepositories().collectAsState(initial = emptyList())
    val installed by dao.observeInstalledExtensions().collectAsState(initial = emptyList())

    fun refreshRepository(url: String) {
        if (isRefreshing) return
        scope.launch {
            isRefreshing = true
            status = "Connecting to repository…"
            statusIsError = false
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val resolvedUrl = RepositoryIndexClient.normalizeIndexUrl(url)
                    val raw = RepositoryIndexClient().fetch(resolvedUrl).getOrThrow()
                    val loaded = RepositoryIndexParser().parse(raw, resolvedUrl).getOrThrow()
                    Pair(resolvedUrl, loaded)
                }
            }
            result.onSuccess { pair ->
                val resolvedUrl = pair.first
                val loaded = pair.second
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
                status = "Updated " + loaded.repository.name + " · " + loaded.extensions.size + " extensions found"
                statusIsError = false
                indexUrl = ""
            }.onFailure { error ->
                status = error.message ?: "Unable to refresh repository."
                statusIsError = true
            }
            isRefreshing = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("MiruAnime", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("EXTENSION MARKETPLACE", style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Text("Discover and manage community anime sources.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Add a source repository", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Paste a GitHub repository URL or a direct HTTPS index.json address.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = indexUrl, onValueChange = { indexUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Repository URL") },
                        placeholder = { Text("https://github.com/owner/repository") },
                        singleLine = true, shape = RoundedCornerShape(14.dp)
                    )
                    Button(
                        onClick = { refreshRepository(indexUrl) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isRefreshing && indexUrl.trim().startsWith("https://"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(Modifier.height(18.dp), strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary)
                            Text("  Refreshing repository…")
                        } else Text("Add / Refresh repository")
                    }
                }
            }
        }
        if (status != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (statusIsError) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(status.orEmpty(), Modifier.padding(14.dp), style = MaterialTheme.typography.bodyMedium,
                        color = if (statusIsError) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        item {
            SectionHeading("Available extensions", entries.size, "Browse providers offered by the last refreshed repository.")
        }
        if (entries.isEmpty()) {
            item { EmptyState("No extensions loaded", "Add a repository or refresh one below to discover available providers.") }
        } else {
            items(entries, key = { it.id }) { entry ->
                val installedVersion = installed.firstOrNull { it.id == entry.id }
                ExtensionCatalogCard(entry, installedVersion, busyExtensionId == entry.id) {
                    scope.launch {
                        busyExtensionId = entry.id
                        status = "Downloading and verifying " + entry.name + "…"
                        statusIsError = false
                        val result = withContext(Dispatchers.IO) {
                            ExtensionPackageInstaller().downloadAndVerify(entry)
                        }
                        result.onSuccess { manifest ->
                            dao.upsertInstalledExtension(
                                InstalledExtensionEntity(
                                    id = manifest.id, name = manifest.name, version = manifest.version,
                                    repositoryId = catalogRepositoryId, enabled = true,
                                    manifestUrl = entry.manifestUrl, manifestSha256 = manifest.sha256,
                                    manifestJson = manifest.rawJson
                                )
                            )
                            status = manifest.name + " was verified and installed."
                            statusIsError = false
                        }.onFailure { error ->
                            status = error.message ?: "Installation failed."
                            statusIsError = true
                        }
                        busyExtensionId = null
                    }
                }
            }
        }
        item { SectionHeading("Installed extensions", installed.size, "Providers saved on this device.") }
        if (installed.isEmpty()) {
            item { EmptyState("Nothing installed yet", "Install a provider from the catalog. Installed metadata stays on this device.") }
        } else {
            items(installed, key = { "installed-" + it.id }) { extension ->
                InstalledExtensionCard(extension, {
                    scope.launch { dao.setExtensionEnabled(extension.id, !extension.enabled) }
                }, {
                    scope.launch {
                        dao.deleteInstalledExtension(extension.id)
                        status = extension.name + " was uninstalled."
                        statusIsError = false
                    }
                })
            }
        }
        item { SectionHeading("Repositories", repositories.size, "Manage where MiruAnime discovers extensions.") }
        if (repositories.isEmpty()) {
            item { EmptyState("No repositories", "Your added repositories will appear here.") }
        } else {
            items(repositories, key = { "repo-" + it.id }) { repository ->
                RepositoryCard(
                    repository, isRefreshing,
                    { refreshRepository(repository.indexUrl) },
                    { scope.launch { dao.setRepositoryEnabled(repository.id, !repository.enabled) } },
                    {
                        scope.launch {
                            dao.deleteRepository(repository.id)
                            if (catalogRepositoryId == repository.id) {
                                entries = emptyList()
                                catalogRepositoryId = ""
                            }
                        }
                    }
                )
            }
        }
        item {
            Text(
                "Security: manifests are checked against their SHA-256 digest before being saved. Provider code is not executed yet.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String, count: Int, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(count.toString(), Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ExtensionCatalogCard(
    entry: ExtensionCatalogEntry,
    installed: InstalledExtensionEntity?,
    installing: Boolean,
    onInstall: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(entry.id, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                MetaPill("v" + entry.version)
            }
            Text(entry.description.ifBlank { "Community provider for MiruAnime." }, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetaPill("API " + entry.apiVersion)
                MetaPill(entry.language.uppercase())
            }
            Text("Network domains: " + entry.domains.joinToString(), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            when {
                installing -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(Modifier.height(18.dp), strokeWidth = 2.dp)
                    Text("Verifying manifest…", style = MaterialTheme.typography.labelLarge)
                }
                installed != null && installed.version == entry.version ->
                    Text("Installed on this device", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                installed != null -> {
                    Text("Installed version: " + installed.version, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onInstall, Modifier.fillMaxWidth()) { Text("Update to " + entry.version) }
                }
                else -> Button(onClick = onInstall, Modifier.fillMaxWidth()) { Text("Install extension") }
            }
        }
    }
}

@Composable
private fun InstalledExtensionCard(extension: InstalledExtensionEntity, onToggle: () -> Unit, onRemove: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(extension.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(extension.id + " · v" + extension.version, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                MetaPill(if (extension.enabled) "ENABLED" else "DISABLED")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onToggle, Modifier.weight(1f)) { Text(if (extension.enabled) "Disable" else "Enable") }
                OutlinedButton(onClick = onRemove, Modifier.weight(1f)) { Text("Uninstall") }
            }
        }
    }
}

@Composable
private fun RepositoryCard(
    repository: ExtensionRepositoryEntity,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onToggle: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(repository.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                MetaPill(if (repository.enabled) "ACTIVE" else "PAUSED")
            }
            Text(repository.indexUrl, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = onRefresh, enabled = !refreshing, modifier = Modifier.weight(1f)) { Text("Refresh") }
                OutlinedButton(onClick = onToggle, modifier = Modifier.weight(1f)) {
                    Text(if (repository.enabled) "Disable" else "Enable")
                }
                TextButton(onClick = onRemove, modifier = Modifier.weight(1f)) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        Text(text, Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}


private data class AppDestination(val label: String, val symbol: String)

@Composable
private fun MiruAnimeApp(database: MiruAnimeDatabase) {
    val destinations = listOf(
        AppDestination("Trang chủ", "⌂"),
        AppDestination("Tìm kiếm", "⌕"),
        AppDestination("Extensions", "◇"),
        AppDestination("Cá nhân", "○")
    )
    var selectedTab by remember { mutableIntStateOf(0) }

    androidx.compose.material3.Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Text(destination.symbol, style = MaterialTheme.typography.titleLarge) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    onBrowseExtensions = { selectedTab = 2 },
                    onSearch = { selectedTab = 1 }
                )
                1 -> SearchLandingScreen(onBrowseExtensions = { selectedTab = 2 })
                2 -> MarketplaceScreen(database)
                else -> ProfileLandingScreen(onBrowseExtensions = { selectedTab = 2 })
            }
        }
    }
}

@Composable
private fun HomeScreen(onBrowseExtensions: () -> Unit, onSearch: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("MiruAnime", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("ANIME • MOVIES • SERIES", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("M", Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        item {
            androidx.compose.material3.OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Tìm anime, phim, nhân vật…") },
                trailingIcon = { Text("⌕", Modifier.padding(end = 14.dp), style = MaterialTheme.typography.titleLarge) }
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.tertiaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("YOUR ANIME UNIVERSE", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("Khám phá thế giới anime của bạn",
                        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Kết nối nguồn nội dung để tìm kiếm, khám phá và xem anime từ nhiều website.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onBrowseExtensions, shape = RoundedCornerShape(14.dp)) {
                        Text("Khám phá nguồn anime  →")
                    }
                }
            }
        }
        item {
            SectionHeading("Khám phá", 4, "Các khu vực chính của MiruAnime.")
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeCategoryCard("Đang phát", "▶", Modifier.weight(1f), onSearch)
                    HomeCategoryCard("Mùa mới", "✦", Modifier.weight(1f), onSearch)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeCategoryCard("Phim anime", "▣", Modifier.weight(1f), onSearch)
                    HomeCategoryCard("Thể loại", "☷", Modifier.weight(1f), onSearch)
                }
            }
        }
        item {
            SectionHeading("Nguồn anime", 0, "Nội dung sẽ xuất hiện khi bạn cài provider tương thích.")
        }
        item {
            EmptyState(
                "Chưa có dữ liệu anime",
                "Marketplace hiện có thể cài manifest, nhưng provider scraper và catalog chưa được kết nối. Hãy thêm nguồn; phần tìm kiếm và danh sách anime sẽ hoạt động khi Provider Engine hoàn tất."
            )
        }
        item {
            OutlinedButton(onClick = onSearch, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)) {
                Text("Mở tìm kiếm")
            }
        }
    }
}

@Composable
private fun HomeCategoryCard(title: String, symbol: String, modifier: Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(symbol, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SearchLandingScreen(onBrowseExtensions: () -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Tìm kiếm", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Tìm anime từ tất cả provider đã bật.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.material3.OutlinedTextField(
            value = query, onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            placeholder = { Text("Nhập tên anime…") }
        )
        EmptyState(
            "Chưa có provider tìm kiếm",
            if (query.isBlank()) "Cài đặt một nguồn anime có hỗ trợ search để bắt đầu."
            else "Đã nhập “" + query + "”. Chức năng tìm kiếm sẽ khả dụng khi Provider Engine được kết nối."
        )
        Button(onClick = onBrowseExtensions, modifier = Modifier.fillMaxWidth()) {
            Text("Mở Extension Marketplace")
        }
    }
}

@Composable
private fun ProfileLandingScreen(onBrowseExtensions: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Cá nhân", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        EmptyState(
            "Không gian cá nhân",
            "Lịch sử xem, danh sách yêu thích, tiếp tục xem và cài đặt tài khoản sẽ được bổ sung ở các bước tiếp theo."
        )
        OutlinedButton(onClick = onBrowseExtensions, modifier = Modifier.fillMaxWidth()) {
            Text("Quản lý Extensions")
        }
    }
}

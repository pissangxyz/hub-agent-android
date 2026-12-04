package xyz.pissang.hubagent.ui

import android.content.Intent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import xyz.pissang.hubagent.api.ApiKeys
import xyz.pissang.hubagent.data.Agent
import xyz.pissang.hubagent.data.HubTask
import xyz.pissang.hubagent.logic.OrderText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubApp(vm: HubViewModel) {
    val agents by vm.agents.collectAsState()
    val tasks by vm.tasks.collectAsState()
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Hub Agent") }) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Send, contentDescription = null) },
                    label = { Text("Perintah") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    label = { Text("Agent") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text("Pengaturan") }
                )
            }
        }
    ) { padding ->
        when (tab) {
            0 -> CommandTab(vm, agents, tasks, Modifier.padding(padding))
            1 -> AgentTab(vm, agents, Modifier.padding(padding))
            else -> SettingsTab(vm, Modifier.padding(padding))
        }
    }
}

@Composable
private fun CommandTab(
    vm: HubViewModel,
    agents: List<Agent>,
    tasks: List<HubTask>,
    modifier: Modifier = Modifier
) {
    val head = agents.firstOrNull { it.role == "Kepala" }
    val context = LocalContext.current
    var commandText by remember { mutableStateOf("") }
    var resultTask by remember { mutableStateOf<HubTask?>(null) }
    var resultText by remember { mutableStateOf("") }
    var reassignTask by remember { mutableStateOf<HubTask?>(null) }

    val agentsById = agents.associateBy { it.id }
    val hasAntreApi = tasks.any { it.status == "Antre" && agentsById[it.agentId]?.connectionType == "API" }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = if (head != null) "Kepala: ${head.name}" else "Belum ada Kepala",
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                "Jujur soal batas: agent aplikasi (mochi, Jojo, Agen Muse) tidak bisa " +
                    "dikontrol langsung dari hub — tugasnya dijalankan di aplikasinya, " +
                    "hasilnya ditempel balik. Agent API (Gemini, Groq, OpenRouter) bisa " +
                    "jalan langsung kalau API key sudah diisi di Pengaturan.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = commandText,
            onValueChange = { commandText = it },
            label = { Text("Perintah untuk Kepala") },
            placeholder = { Text("Contoh: audit kontrak X dan cari berita tentang Y") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                vm.sendCommand(commandText)
                commandText = ""
            },
            enabled = commandText.isNotBlank() && agents.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Kirim ke Kepala") }
        Spacer(Modifier.height(16.dp))
        Text("Papan Tugas", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (hasAntreApi) {
            Button(
                onClick = { vm.runAllApiTasks() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Jalankan Semua Tugas API") }
            Spacer(Modifier.height(8.dp))
        }
        if (tasks.isEmpty()) {
            Text("Belum ada tugas. Ketik perintah di atas, Kepala akan memecahnya jadi tugas.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    val agent = agentsById[task.agentId]
                    TaskCard(
                        task = task,
                        isApi = agent?.connectionType == "API",
                        onJalan = { vm.setStatus(task, "Jalan") },
                        onSelesai = { vm.setStatus(task, "Selesai") },
                        onGagal = { vm.setStatus(task, "Gagal") },
                        onUlangi = { vm.setStatus(task, "Antre") },
                        onHapus = { vm.deleteTask(task) },
                        onTempelHasil = {
                            resultText = task.result
                            resultTask = task
                        },
                        onPindah = { reassignTask = task },
                        onJalankan = { vm.runTask(task) },
                        onBagikan = {
                            val finished = tasks.filter {
                                it.commandId == task.commandId &&
                                    it.id != task.id &&
                                    it.status == "Selesai" &&
                                    it.result.isNotBlank()
                            }
                            val ctx = finished.joinToString("\n") { "- ${it.agentName}: ${it.result}" }
                            val text = OrderText.build(task, ctx)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(
                                Intent.createChooser(intent, "Bagikan perintah ke ${task.agentName}")
                            )
                        }
                    )
                }
            }
        }
    }

    resultTask?.let { task ->
        AlertDialog(
            onDismissRequest = { resultTask = null },
            title = { Text("Tempel Hasil") },
            text = {
                Column {
                    Text("Jalankan tugas ini di ${task.agentName}, lalu tempel hasilnya di sini.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = resultText,
                        onValueChange = { resultText = it },
                        label = { Text("Hasil") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.saveResult(task, resultText)
                    resultTask = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { resultTask = null }) { Text("Batal") }
            }
        )
    }

    reassignTask?.let { task ->
        AlertDialog(
            onDismissRequest = { reassignTask = null },
            title = { Text("Pindah Tugas ke Agent") },
            text = {
                Column {
                    agents.forEach { agent ->
                        TextButton(
                            onClick = {
                                vm.reassignTask(task, agent)
                                reassignTask = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("${agent.name} (${agent.role})") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { reassignTask = null }) { Text("Batal") }
            }
        )
    }
}

private fun statusColor(status: String): Color = when (status) {
    "Jalan" -> Color(0xFF1565C0)
    "Selesai" -> Color(0xFF2E7D32)
    "Gagal" -> Color(0xFFC62828)
    else -> Color.Gray
}

@Composable
private fun TaskCard(
    task: HubTask,
    isApi: Boolean,
    onJalan: () -> Unit,
    onSelesai: () -> Unit,
    onGagal: () -> Unit,
    onUlangi: () -> Unit,
    onHapus: () -> Unit,
    onTempelHasil: () -> Unit,
    onPindah: () -> Unit,
    onJalankan: () -> Unit,
    onBagikan: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(task.title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(task.agentName) })
                AssistChip(
                    onClick = {},
                    label = { Text(task.status) }
                )
                if (task.providerUsed.isNotBlank()) {
                    AssistChip(
                        onClick = {},
                        label = { Text("via ${task.providerUsed}") }
                    )
                }
            }
            if (task.result.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Hasil:", fontWeight = FontWeight.Bold)
                Text(task.result)
            }
            if (task.error.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Error:", fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                Text(task.error, color = Color(0xFFC62828))
            }
            Spacer(Modifier.height(8.dp))
            // Baris 1: aksi status. Baris 2: pindah / bagikan / jalankan — dipisah
            // supaya tombol "Pindah" tidak kepotong jadi dua baris (bug v1).
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                when (task.status) {
                    "Antre" -> {
                        TextButton(onClick = onJalan) { Text("Jalan", maxLines = 1) }
                        TextButton(onClick = onHapus) { Text("Hapus", maxLines = 1) }
                    }
                    "Jalan" -> {
                        TextButton(onClick = onSelesai) { Text("Selesai", maxLines = 1) }
                        TextButton(onClick = onTempelHasil) { Text("Tempel Hasil", maxLines = 1) }
                        TextButton(onClick = onGagal) { Text("Gagal", maxLines = 1) }
                    }
                    else -> {
                        TextButton(onClick = onUlangi) { Text("Ulangi", maxLines = 1) }
                        TextButton(onClick = onTempelHasil) { Text("Tempel Hasil", maxLines = 1) }
                        TextButton(onClick = onHapus) { Text("Hapus", maxLines = 1) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onPindah) { Text("Pindah", maxLines = 1) }
                TextButton(onClick = onBagikan) { Text("Bagikan", maxLines = 1) }
                if (isApi && (task.status == "Antre" || task.status == "Gagal")) {
                    TextButton(onClick = onJalankan) { Text("Jalankan", maxLines = 1) }
                }
            }
            Text(
                text = "Status: ${task.status}",
                color = statusColor(task.status),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun AgentTab(
    vm: HubViewModel,
    agents: List<Agent>,
    modifier: Modifier = Modifier
) {
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Agent?>(null) }
    var deleting by remember { mutableStateOf<Agent?>(null) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" Tambah Agent")
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Registry ini yang bikin hub bisa dikembangin: agent bisa ditambah, diubah, " +
                "dihapus, dan Kepala bisa diganti kapan saja.",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(12.dp))
        if (agents.isEmpty()) {
            Text("Belum ada agent.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(agents, key = { it.id }) { agent ->
                    AgentCard(
                        agent = agent,
                        onJadikanKepala = { vm.setHead(agent) },
                        onUbah = { editing = agent },
                        onHapus = { deleting = agent }
                    )
                }
            }
        }
    }

    if (showAdd) {
        AgentFormDialog(
            existing = null,
            onDismiss = { showAdd = false },
            onSave = { agent ->
                vm.addAgent(agent)
                showAdd = false
            }
        )
    }
    editing?.let { agent ->
        AgentFormDialog(
            existing = agent,
            onDismiss = { editing = null },
            onSave = { updated ->
                vm.updateAgent(updated)
                editing = null
            }
        )
    }
    deleting?.let { agent ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Hapus Agent?") },
            text = { Text("Agent ${agent.name} akan dihapus dari registry.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteAgent(agent)
                    deleting = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun AgentCard(
    agent: Agent,
    onJadikanKepala: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(agent.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = {},
                    label = { Text(if (agent.role == "Kepala") "Kepala" else "Pekerja") }
                )
            }
            Text("Provider: ${agent.provider}")
            Text("Koneksi: ${agent.connectionType}")
            Text("Kemampuan: ${agent.capabilities}")
            Text(
                when (agent.connectionType) {
                    "API" -> "Bisa jalan otomatis (butuh API key di Pengaturan)."
                    else -> "Tempel hasil — tugas dijalankan di aplikasinya, tidak otomatis."
                },
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (agent.role != "Kepala") {
                    TextButton(onClick = onJadikanKepala) { Text("Jadikan Kepala") }
                }
                TextButton(onClick = onUbah) { Text("Ubah") }
                if (agent.role != "Kepala") {
                    IconButton(onClick = onHapus) {
                        Icon(Icons.Filled.Delete, contentDescription = "Hapus")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    vm: HubViewModel,
    modifier: Modifier = Modifier
) {
    val keysVersion by vm.keysChanged.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Pengaturan API", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Key disimpan terenkripsi di HP ini saja — tidak pernah keluar dari HP, " +
                    "tidak masuk repo atau chat. Tanpa key pun hub tetap jalan penuh " +
                    "dalam mode tempel hasil.",
                style = MaterialTheme.typography.bodySmall
            )
        }
        items(ApiKeys.PROVIDERS, key = { it }) { provider ->
            ApiKeyCard(vm = vm, provider = provider, refreshTick = keysVersion)
        }
        item {
            Text(
                "Urutan pekerja API: Gemini → Groq → OpenRouter → DeepSeek. Kalau satu " +
                    "gagal (mis. kena rate limit), hub otomatis pindah ke berikut.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Catatan: tugas latar (WorkManager) bisa tertunda kalau HP sedang hemat " +
                    "baterai (Doze). Buka aplikasinya supaya tugas jalan.",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Jujur: mochi & agent aplikasi tetap tempel hasil — tidak ada API publik " +
                    "Muse, jadi hub tidak bisa menjalankan mochi langsung.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ApiKeyCard(
    vm: HubViewModel,
    provider: String,
    refreshTick: Int
) {
    var input by remember { mutableStateOf("") }
    val masked = vm.maskedKey(provider)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(ApiKeys.displayName(provider), fontWeight = FontWeight.Bold)
            Text(ApiKeys.costNote(provider), style = MaterialTheme.typography.bodySmall)
            Text(ApiKeys.keyHint(provider), style = MaterialTheme.typography.bodySmall)
            Text(
                if (masked != null) "Tersimpan: $masked" else "Belum diisi",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            key(refreshTick) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("API key baru") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = {
                        vm.saveApiKey(provider, input)
                        input = ""
                    },
                    enabled = input.isNotBlank()
                ) { Text("Simpan", maxLines = 1) }
                TextButton(
                    onClick = { vm.clearApiKey(provider) },
                    enabled = masked != null
                ) { Text("Hapus", maxLines = 1) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgentFormDialog(
    existing: Agent?,
    onDismiss: () -> Unit,
    onSave: (Agent) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var provider by remember { mutableStateOf(existing?.provider ?: "") }
    var capabilities by remember { mutableStateOf(existing?.capabilities ?: "") }
    var role by remember { mutableStateOf(existing?.role ?: "Pekerja") }
    var connection by remember { mutableStateOf(existing?.connectionType ?: "API") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Tambah Agent" else "Ubah Agent") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Nama agent") }, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = provider, onValueChange = { provider = it },
                    label = { Text("Provider (mis. DeepSeek)") }, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = capabilities, onValueChange = { capabilities = it },
                    label = { Text("Kemampuan (pisah koma)") },
                    placeholder = { Text("coding, riset, audit") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Peran", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = { role = "Pekerja" }, label = { Text("Pekerja") })
                    AssistChip(onClick = { role = "Kepala" }, label = { Text("Kepala") })
                }
                Text("Koneksi", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("API", "Relay", "Aplikasi").forEach { type ->
                        AssistChip(onClick = { connection = type }, label = { Text(type) })
                    }
                }
                if (role == "Kepala") {
                    Text(
                        "Agent ini akan jadi Kepala baru; Kepala lama otomatis jadi Pekerja.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    val agent = (existing?.copy(
                        name = name.trim(),
                        provider = provider.trim().ifBlank { name.trim() },
                        capabilities = capabilities.trim(),
                        role = role,
                        connectionType = connection
                    ) ?: Agent(
                        name = name.trim(),
                        provider = provider.trim().ifBlank { name.trim() },
                        capabilities = capabilities.trim(),
                        role = role,
                        connectionType = connection
                    ))
                    onSave(agent)
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

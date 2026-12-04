package xyz.pissang.hubagent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.pissang.hubagent.api.ApiKeys
import xyz.pissang.hubagent.data.Agent
import xyz.pissang.hubagent.data.Command
import xyz.pissang.hubagent.data.HubDatabase
import xyz.pissang.hubagent.data.HubTask
import xyz.pissang.hubagent.data.Seed
import xyz.pissang.hubagent.logic.Splitter
import xyz.pissang.hubagent.work.ApiTaskWorker

class HubViewModel(app: Application) : AndroidViewModel(app) {
    private val db = HubDatabase.get(app)
    private val agentDao = db.agentDao()
    private val commandDao = db.commandDao()
    private val taskDao = db.taskDao()
    private val apiKeys = ApiKeys(app)

    val agents: StateFlow<List<Agent>> = agentDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks: StateFlow<List<HubTask>> = taskDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val commands: StateFlow<List<Command>> = commandDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** Naik tiap kali ada key disimpan/dihapus — layar Pengaturan mengamati ini untuk refresh. */
    private val _keysChanged = MutableStateFlow(0)
    val keysChanged: StateFlow<Int> = _keysChanged.asStateFlow()

    init {
        viewModelScope.launch {
            if (agentDao.count() == 0) agentDao.insertAll(Seed.defaultAgents())
        }
    }

    fun sendCommand(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            if (agentDao.count() == 0) agentDao.insertAll(Seed.defaultAgents())
            val list = agentDao.observeAll().first()
            if (list.isEmpty()) return@launch
            val command = Command(text = clean)
            commandDao.insert(command)
            val planned = Splitter.split(clean, list)
            val tasks = planned.map {
                HubTask(
                    commandId = command.id,
                    title = it.title,
                    agentId = it.agent.id,
                    agentName = it.agent.name,
                    status = "Antre"
                )
            }
            taskDao.insertAll(tasks)
        }
    }

    fun setStatus(task: HubTask, status: String) =
        viewModelScope.launch { taskDao.update(task.copy(status = status)) }

    /** Hasil ditempel balik dari agent eksternal — tugas langsung Selesai. */
    fun saveResult(task: HubTask, result: String) =
        viewModelScope.launch { taskDao.update(task.copy(result = result, status = "Selesai")) }

    // ---- Pekerja API (v2) ----

    /** Jalankan satu tugas API di latar (WorkManager). Tanpa key, worker mencatat Gagal. */
    fun runTask(task: HubTask) {
        viewModelScope.launch {
            val agent = agentDao.getById(task.agentId)
            if (agent?.connectionType != "API") return@launch
            if (task.status != "Antre" && task.status != "Gagal") return@launch
            taskDao.update(task.copy(status = "Jalan", error = ""))
            val request = OneTimeWorkRequestBuilder<ApiTaskWorker>()
                .setInputData(workDataOf(ApiTaskWorker.KEY_TASK_ID to task.id))
                .setConstraints(networkConstraint())
                .addTag("api-task")
                .build()
            WorkManager.getInstance(getApplication()).enqueueUniqueWork(
                "run-${task.id}", ExistingWorkPolicy.REPLACE, request
            )
        }
    }

    /**
     * Jalankan semua tugas API yang masih Antre, BERANTAI sesuai urutan dibuat —
     * hasil tugas yang selesai lebih dulu jadi konteks tugas berikut (rantai antar pekerja).
     */
    fun runAllApiTasks() {
        viewModelScope.launch {
            val agents = agentDao.observeAll().first().associateBy { it.id }
            val pending = taskDao.observeAll().first()
                .filter { it.status == "Antre" && agents[it.agentId]?.connectionType == "API" }
                .asReversed() // observeAll = terbaru dulu; dibalik jadi urutan dibuat
            if (pending.isEmpty()) return@launch
            pending.forEach { taskDao.update(it.copy(status = "Jalan", error = "")) }
            val wm = WorkManager.getInstance(getApplication())
            var chain = wm.beginWith(requestFor(pending[0]))
            for (task in pending.drop(1)) {
                chain = chain.then(requestFor(task))
            }
            chain.enqueue()
        }
    }

    private fun requestFor(task: HubTask) =
        OneTimeWorkRequestBuilder<ApiTaskWorker>()
            .setInputData(workDataOf(ApiTaskWorker.KEY_TASK_ID to task.id))
            .setConstraints(networkConstraint())
            .addTag("api-task")
            .build()

    private fun networkConstraint() =
        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    // ---- API key (Pengaturan) ----

    fun maskedKey(provider: String): String? = apiKeys.masked(provider)

    fun hasAnyKey(): Boolean = ApiKeys.PROVIDERS.any { apiKeys.has(it) }

    fun saveApiKey(provider: String, key: String) {
        apiKeys.set(provider, key)
        _keysChanged.value++
    }

    fun clearApiKey(provider: String) {
        apiKeys.clear(provider)
        _keysChanged.value++
    }

    fun reassignTask(task: HubTask, agent: Agent) =
        viewModelScope.launch { taskDao.update(task.copy(agentId = agent.id, agentName = agent.name)) }

    fun deleteTask(task: HubTask) =
        viewModelScope.launch { taskDao.delete(task) }

    fun addAgent(agent: Agent) = viewModelScope.launch {
        if (agent.role == "Kepala") agentDao.clearHead()
        agentDao.insert(agent)
    }

    fun updateAgent(agent: Agent) = viewModelScope.launch {
        if (agent.role == "Kepala") agentDao.clearHead()
        agentDao.update(agent)
    }

    fun deleteAgent(agent: Agent) = viewModelScope.launch { agentDao.delete(agent) }

    fun setHead(agent: Agent) = viewModelScope.launch {
        agentDao.clearHead()
        agentDao.update(agent.copy(role = "Kepala"))
    }
}

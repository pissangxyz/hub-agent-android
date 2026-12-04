package xyz.pissang.hubagent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.pissang.hubagent.data.Agent
import xyz.pissang.hubagent.data.Command
import xyz.pissang.hubagent.data.HubDatabase
import xyz.pissang.hubagent.data.HubTask
import xyz.pissang.hubagent.data.Seed
import xyz.pissang.hubagent.logic.Splitter

class HubViewModel(app: Application) : AndroidViewModel(app) {
    private val db = HubDatabase.get(app)
    private val agentDao = db.agentDao()
    private val commandDao = db.commandDao()
    private val taskDao = db.taskDao()

    val agents: StateFlow<List<Agent>> = agentDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val tasks: StateFlow<List<HubTask>> = taskDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val commands: StateFlow<List<Command>> = commandDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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

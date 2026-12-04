package xyz.pissang.hubagent.logic

import xyz.pissang.hubagent.data.Agent

data class PlannedTask(val title: String, val agent: Agent)

/**
 * Logika Kepala yang mecah perintah jadi tugas — lokal dan sederhana, tanpa
 * model dan tanpa jaringan. Tiap klausa perintah dicocokkan ke tag kemampuan
 * agent; yang tidak cocok ke siapa pun jatuh ke Kepala. User bisa mengubah
 * hasil pembagian dari papan tugas.
 */
object Splitter {

    fun split(command: String, agents: List<Agent>): List<PlannedTask> {
        val head = agents.firstOrNull { it.role == "Kepala" } ?: agents.firstOrNull()
            ?: return emptyList()
        val clauses = command
            .split(Regex("[.;\\n]|\\s+dan\\s+|\\s+lalu\\s+|\\s+terus\\s+"))
            .map { it.trim().trimStart('-', '•', ' ') }
            .filter { it.length >= 2 }
            .take(6)
        val parts = if (clauses.isEmpty()) listOf(command.trim()) else clauses
        return parts.map { part -> PlannedTask(part, pickAgent(part, agents, head)) }
    }

    fun pickAgent(text: String, agents: List<Agent>, head: Agent): Agent {
        val lower = text.lowercase()
        var best: Agent? = null
        var bestScore = 0
        for (agent in agents) {
            var score = 0
            for (tag in agent.capabilityTags()) {
                if (tag.isNotEmpty() && lower.contains(tag.lowercase())) score++
            }
            if (score > bestScore) {
                bestScore = score
                best = agent
            }
        }
        return best ?: head
    }
}

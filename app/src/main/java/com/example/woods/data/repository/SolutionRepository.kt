package com.example.woods.data.repository

import com.example.woods.data.local.SolutionCatalog
import com.example.woods.data.model.ConstructionSolution
import java.text.Normalizer

class SolutionRepository {
    private val solutions = SolutionCatalog.solutions
    val projects = SolutionCatalog.projects
    fun project(id: String) = projects.find { it.id == id }
    fun options(id: String) = solutions.filter { it.projectId == id }
    val categories = solutions.map { it.category }.distinct()
    val systems = solutions.map { it.system }.distinct()
    fun findById(id: String): ConstructionSolution? = solutions.find { it.id == id }
    fun search(query: String, category: String?, system: String?, need: String? = null, section: String? = null): List<ConstructionSolution> {
        val words = normalize(query).split(Regex("\\s+")).filter { it.isNotBlank() }
        return solutions.filter { solution ->
            val text = normalize(listOf(solution.name, solution.category, solution.system,
                solution.material, solution.description, solution.application, solution.need).joinToString(" "))
            (section == null || section == solution.section) &&
                    (category == null || category == solution.category) &&
                    (system == null || system == solution.system) &&
                    (need == null || need == solution.need) && words.all { it in text }
        }
    }
    private fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(java.util.Locale.ROOT)
}

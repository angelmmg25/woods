package com.example.woods.ui.screens.catalog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.woods.data.repository.SolutionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CatalogViewModel(
    private val repository: SolutionRepository,
    private val savedState: SavedStateHandle,
    private val lockedCategory: String? = null,
    private val section: String = "construction"
) : ViewModel() {
    val projects = repository.projects.filter { it.section == section }
    val categories = projects.map { it.category }.distinct()
    private val _uiState = MutableStateFlow(CatalogUiState(
        query = savedState["query"] ?: "",
        category = savedState["category"], system = savedState["system"], need = savedState["need"]
    ))
    val uiState = _uiState.asStateFlow()
    init { refresh() }
    fun search(query: String) { savedState["query"] = query; refresh() }
    fun category(value: String?) {
        savedState["category"] = lockedCategory ?: value
        savedState.set<String?>("system", null)
        savedState.set<String?>("need", null)
        refresh()
    }
    fun system(value: String?) { savedState["system"] = value; refresh() }
    fun need(value: String?) { savedState["need"] = value; refresh() }
    fun clear() {
        savedState["query"] = ""
        savedState.set<String?>("category", lockedCategory)
        savedState.set<String?>("system", null)
        savedState.set<String?>("need", null)
        refresh()
    }
    private fun refresh() {
        val query = savedState.get<String>("query") ?: ""
        val category = lockedCategory ?: savedState.get<String>("category")?.takeIf { it.isNotBlank() }
        val system = savedState.get<String>("system")
        val need = savedState.get<String>("need")
        _uiState.value = CatalogUiState(query, category, system, need, repository.search(query, category, system, need, section))
    }
}

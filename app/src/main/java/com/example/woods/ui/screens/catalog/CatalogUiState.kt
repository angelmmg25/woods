package com.example.woods.ui.screens.catalog

import com.example.woods.data.model.ConstructionSolution

data class CatalogUiState(
    val query: String = "",
    val category: String? = null,
    val system: String? = null,
    val need: String? = null,
    val solutions: List<ConstructionSolution> = emptyList()
)

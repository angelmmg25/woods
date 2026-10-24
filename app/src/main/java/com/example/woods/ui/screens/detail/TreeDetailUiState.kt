package com.example.woods.ui.screens.detail

import com.example.woods.data.model.ConstructionSolution

data class SolutionDetailUiState(
    val solution: ConstructionSolution?,
    val related: List<ConstructionSolution>
)

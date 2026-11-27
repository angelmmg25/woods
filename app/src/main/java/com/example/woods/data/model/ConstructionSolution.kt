package com.example.woods.data.model

import androidx.annotation.DrawableRes

data class TechnicalResource(val title: String, val content: String, val url: String? = null)
data class TutorialIllustration(@param:DrawableRes val drawable: Int, val description: String)
data class TutorialStep(
    val title: String,
    val description: String,
    val illustration: TutorialIllustration? = null
)
data class ConstructionSolution(
    val id: String,
    val name: String,
    val category: String,
    val need: String,
    val system: String,
    val material: String,
    val description: String,
    val application: String,
    val woodReason: String,
    val preparation: List<String>,
    val components: List<String>,
    val considerations: List<String>,
    val tutorial: List<TutorialStep>,
    val resources: List<TechnicalResource>,
    val projectId: String,
    val species: String,
    val origin: String,
    val conditions: List<String>,
    val tools: List<String>,
    val care: List<String>,
    val relatedIds: List<String>,
    val section: String = "construction",
    val accessoryTitle: String = "",
    val accessoryMaterials: List<String> = emptyList(),
    val accessorySteps: List<TutorialStep> = emptyList()
)


data class ConstructionProject(val id: String, val category: String, val name: String, val need: String, val system: String, val description: String, val section: String = "construction")

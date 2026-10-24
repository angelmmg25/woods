package com.example.woods.data.model

data class Observation(
    val id: Long = 0,
    val title: String,
    val treeId: String? = null,
    val notes: String,
    val photoPath: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAccuracyMeters: Float? = null,
    val createdAt: Long = System.currentTimeMillis()
)
package com.example.woods.data.model

data class ObservationLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float? = null
) {
    init {
        require(latitude.isFinite() && latitude in -90.0..90.0)
        require(longitude.isFinite() && longitude in -180.0..180.0)
        require(accuracyMeters == null || (accuracyMeters.isFinite() && accuracyMeters >= 0f))
    }

    companion object {
        fun fromOrNull(latitude: Double?, longitude: Double?, accuracyMeters: Float?): ObservationLocation? {
            if (latitude == null || longitude == null) return null
            return runCatching { ObservationLocation(latitude, longitude, accuracyMeters) }.getOrNull()
        }
    }
}

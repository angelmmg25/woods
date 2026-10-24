package com.example.woods

import com.example.woods.data.model.ObservationLocation
import org.junit.Assert.*
import org.junit.Test

class ObservationLocationTest {
    @Test fun acceptsZeroAndCoordinateLimits() {
        assertNotNull(ObservationLocation.fromOrNull(0.0, 0.0, null))
        assertNotNull(ObservationLocation.fromOrNull(-90.0, -180.0, 0f))
        assertNotNull(ObservationLocation.fromOrNull(90.0, 180.0, 5000f))
    }

    @Test fun rejectsIncompleteAndOutOfRangeCoordinates() {
        assertNull(ObservationLocation.fromOrNull(null, -70.0, null))
        assertNull(ObservationLocation.fromOrNull(-33.0, null, null))
        assertNull(ObservationLocation.fromOrNull(90.1, 0.0, null))
        assertNull(ObservationLocation.fromOrNull(0.0, -180.1, null))
    }

    @Test fun rejectsNonFiniteCoordinatesAndInvalidAccuracy() {
        assertNull(ObservationLocation.fromOrNull(Double.NaN, 0.0, null))
        assertNull(ObservationLocation.fromOrNull(0.0, Double.POSITIVE_INFINITY, null))
        assertNull(ObservationLocation.fromOrNull(0.0, 0.0, -1f))
        assertNull(ObservationLocation.fromOrNull(0.0, 0.0, Float.NaN))
    }
}

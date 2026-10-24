package com.example.woods

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.WoodsDatabase
import com.example.woods.data.model.ObservationLocation
import com.example.woods.data.repository.ObservationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ObservationLocationPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var databaseName: String
    private lateinit var database: WoodsDatabase

    @Before fun setup() {
        databaseName = "woods_location_test_${UUID.randomUUID()}.db"
        database = openDatabase()
    }

    private fun openDatabase(): WoodsDatabase =
        Room.databaseBuilder(context, WoodsDatabase::class.java, databaseName).build()

    @After fun cleanup() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    private fun repository() = ObservationRepository(database.observationDao(), ObservationPhotoStore(context))

    @Test fun locationSurvivesReopenAndRemainsScopedToItsSolution() = runBlocking {
        // Synthetic coordinates for a persistence test, not the user's live location.
        val location = ObservationLocation(-33.45, -70.66, 1500f)
        repository().save("solution-a", "Ubicación de prueba", "Descripción de prueba", location = location)
        database.close()
        database = openDatabase()
        val saved = repository().observeForSolution("solution-a").first().single()
        assertEquals(location.latitude, requireNotNull(saved.latitude), 0.000001)
        assertEquals(location.longitude, requireNotNull(saved.longitude), 0.000001)
        assertEquals(location.accuracyMeters, saved.locationAccuracyMeters)
        assertTrue(repository().observeForSolution("solution-b").first().isEmpty())
    }

    @Test fun observationsWithoutLocationContinueToWork() = runBlocking {
        repository().save("solution-a", "Sin ubicación", "Descripción de prueba")
        val saved = repository().observeForSolution("solution-a").first().single()
        assertNull(saved.latitude)
        assertNull(saved.longitude)
        assertNull(saved.locationAccuracyMeters)
    }
}

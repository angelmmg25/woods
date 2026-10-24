package com.example.woods

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.woods.data.local.WoodsDatabase
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.toEntity
import com.example.woods.data.model.Observation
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
class ObservationPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var databaseName: String
    private lateinit var database: WoodsDatabase

    @Before
    fun createDatabase() {
        // A separate database: these tests never modify the user's observations.
        databaseName = "woods_observations_test_${UUID.randomUUID()}.db"
        database = openDatabase()
    }

    private fun openDatabase(): WoodsDatabase =
        Room.databaseBuilder(context, WoodsDatabase::class.java, databaseName).build()

    @After
    fun deleteTestDatabase() {
        database.close()
        context.deleteDatabase(databaseName)
    }

    @Test
    fun savedObservationSurvivesClosingAndReopeningDatabase() = runBlocking {
        var repository = ObservationRepository(database.observationDao(), ObservationPhotoStore(context))
        val id = repository.save("solution-a", "  Muro del patio  ", "  Revisar la humedad del muro.  ")
        database.close()
        database = openDatabase()
        repository = ObservationRepository(database.observationDao(), ObservationPhotoStore(context))
        val saved = repository.observeForSolution("solution-a").first().single()
        assertEquals(id, saved.id)
        assertEquals("Muro del patio", saved.title)
        assertEquals("Revisar la humedad del muro.", saved.notes)
        assertEquals("solution-a", saved.treeId)
    }

    @Test
    fun observationsAreFilteredBySolutionAndOrderedNewestFirst() = runBlocking {
        val dao = database.observationDao()
        val first = dao.insert(Observation(title = "Primera", treeId = "solution-a",
            notes = "Descripción de prueba", createdAt = 1000L).toEntity())
        val second = dao.insert(Observation(title = "Segunda", treeId = "solution-a",
            notes = "Descripción de prueba", createdAt = 1000L).toEntity())
        dao.insert(Observation(title = "Otra ficha", treeId = "solution-b",
            notes = "Descripción de prueba", createdAt = 2000L).toEntity())
        val saved = ObservationRepository(dao, ObservationPhotoStore(context)).observeForSolution("solution-a").first()
        assertEquals(listOf(second, first), saved.map { it.id })
    }

    @Test
    fun deletionIsScopedAndRemainsDeletedAfterReopening() = runBlocking {
        var repository = ObservationRepository(database.observationDao(), ObservationPhotoStore(context))
        val id = repository.save("solution-a", "Eliminar", "Descripción de prueba")
        val retainedId = repository.save("solution-a", "Conservar", "Otra descripción de prueba")
        assertFalse(repository.delete("solution-b", id))
        assertEquals(2, repository.observeForSolution("solution-a").first().size)
        assertTrue(repository.delete("solution-a", id))
        database.close()
        database = openDatabase()
        repository = ObservationRepository(database.observationDao(), ObservationPhotoStore(context))
        assertEquals(listOf(retainedId), repository.observeForSolution("solution-a").first().map { it.id })
    }
}

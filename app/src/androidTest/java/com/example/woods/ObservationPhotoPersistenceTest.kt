package com.example.woods

import android.graphics.Bitmap
import android.graphics.Color
import android.media.ExifInterface
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.WoodsDatabase
import com.example.woods.data.repository.ObservationRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ObservationPhotoPersistenceTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var databaseName: String
    private lateinit var database: WoodsDatabase
    private lateinit var store: ObservationPhotoStore
    private val createdPaths = mutableListOf<String>()
    private val otherFiles = mutableListOf<File>()

    @Before
    fun setup() {
        databaseName = "woods_photo_test_${UUID.randomUUID()}.db"
        database = openDatabase()
        store = ObservationPhotoStore(context)
    }

    private fun openDatabase(): WoodsDatabase =
        Room.databaseBuilder(context, WoodsDatabase::class.java, databaseName).build()

    private fun createPhoto(): String {
        val target = store.prepareCapture()
        createdPaths.add(target.path)
        assertEquals("content", target.uri.scheme)
        assertEquals("${context.packageName}.observation.files", target.uri.authority)
        val bitmap = Bitmap.createBitmap(80, 40, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.GREEN)
        try {
            // Exercise the same content URI that the camera receives.
            val output = requireNotNull(context.contentResolver.openOutputStream(target.uri))
            output.use { assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
        } finally { bitmap.recycle() }
        assertTrue(store.isReady(target.path))
        return target.path
    }

    @After
    fun cleanup() {
        database.close()
        context.deleteDatabase(databaseName)
        createdPaths.forEach { store.deletePhoto(it) }
        otherFiles.forEach { it.delete() }
    }

    @Test
    fun photoAndItsAssociationSurviveDatabaseReopen() = runBlocking<Unit> {
        val path = createPhoto()
        ObservationRepository(database.observationDao(), store)
            .save("solution-a", "Foto del muro", "Descripción de prueba", path)
        database.close()
        database = openDatabase()
        val saved = ObservationRepository(database.observationDao(), store)
            .observeForSolution("solution-a").first().single()
        assertEquals(path, saved.photoPath)
        assertTrue(File(path).isFile)
        val preview = store.loadPreview(path)
        assertNotNull(preview)
        preview?.recycle()
    }

    @Test
    fun scopedDeleteRemovesOnlyTheAttachedFile() = runBlocking {
        val first = createPhoto()
        val retained = createPhoto()
        val repository = ObservationRepository(database.observationDao(), store)
        val id = repository.save("solution-a", "Eliminar foto", "Descripción de prueba", first)
        repository.save("solution-b", "Conservar foto", "Otra descripción de prueba", retained)
        assertFalse(repository.delete("solution-b", id))
        assertTrue(File(first).exists())
        assertTrue(repository.delete("solution-a", id))
        assertFalse(File(first).exists())
        assertTrue(File(retained).exists())
    }

    @Test
    fun emptyCaptureIsNotAcceptedAndCanBeDiscarded() {
        val target = store.prepareCapture()
        createdPaths.add(target.path)
        assertFalse(store.isReady(target.path))
        assertNull(store.loadPreview(target.path))
        assertTrue(store.deletePhoto(target.path))
        assertFalse(File(target.path).exists())
    }

    @Test
    fun filesOutsidePhotoDirectoryCannotBeReadOrDeleted() {
        val outside = File.createTempFile("outside_observation_", ".jpg", context.cacheDir)
        otherFiles.add(outside)
        outside.writeText("Do not delete this file")
        assertFalse(store.isReady(outside.absolutePath))
        assertNull(store.loadPreview(outside.absolutePath))
        assertFalse(store.deletePhoto(outside.absolutePath))
        assertTrue(outside.exists())
    }

    @Test
    fun portraitExifIsAppliedToPreview() {
        val path = createPhoto()
        ExifInterface(path).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_ROTATE_90.toString())
            saveAttributes()
        }
        val preview = requireNotNull(store.loadPreview(path))
        try {
            assertEquals(40, preview.width)
            assertEquals(80, preview.height)
        } finally { preview.recycle() }
    }
}

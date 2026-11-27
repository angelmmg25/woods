package com.example.woods

import com.example.woods.data.model.TutorialStep
import com.example.woods.data.repository.SolutionRepository
import org.junit.Assert.*
import org.junit.Test

class SolutionRepositoryTest {
    private val repository = SolutionRepository()

    @Test fun eighteenProjectsWithThreeValidAlternativesEach() {
        assertEquals(18, repository.projects.size)
        val all = repository.search("", null, null)
        assertEquals(54, all.size)
        assertEquals(54, all.map { it.id }.distinct().size)
        repository.projects.forEach { project ->
            val options = repository.options(project.id)
            assertEquals(3, options.size)
            assertEquals(3, options.map { it.species }.distinct().size)
            assertTrue(options.all { it.category == project.category })
            assertEquals(project, repository.project(project.id))
        }
    }

    @Test fun categoryNeverLeaksOtherProjects() {
        repository.categories.forEach { category ->
            val result = repository.search("", category, null)
            assertEquals(6, result.size)
            assertTrue(result.all { it.category == category })
            assertEquals(2, result.map { it.projectId }.distinct().size)
        }
        assertTrue(repository.search("atico", "Muros", null).isEmpty())
    }

    @Test fun searchIgnoresAccentsCaseAndExtraSpaces() {
        assertEquals(repository.search("ÁTICO", null, null), repository.search("  atico  ", null, null))
        assertEquals(3, repository.search("piso flotante", "Pisos", null).size)
        assertEquals(1, repository.search("flotante nogal", "Pisos", null).size)
        assertTrue(repository.search("zzzz-no-existe", null, null).isEmpty())
    }

    @Test fun allFiltersApplyTogether() {
        val project = repository.project("muro_exterior")!!
        assertEquals(3, repository.search("", project.category, project.system, project.need).size)
        assertTrue(repository.search("", "Pisos", project.system, project.need).isEmpty())
    }

    @Test fun detailsAndRelatedLinksAreCompleteAndStayInProject() {
        repository.search("", null, null).forEach { option ->
            assertEquals(option, repository.findById(option.id))
            val expectedSteps = if (option.projectId == "muro_interior") 6 else 4
            assertEquals(expectedSteps, option.tutorial.size)
            assertIllustrated(option.tutorial)
            assertTrue(option.conditions.isNotEmpty())
            assertTrue(option.tools.isNotEmpty())
            assertTrue(option.care.isNotEmpty())
            assertTrue(option.origin.isNotBlank())
            assertTrue(option.resources.all { it.url?.startsWith("https://") == true })
            assertEquals(2, option.relatedIds.size)
            option.relatedIds.forEach { id ->
                assertEquals(option.projectId, repository.findById(id)?.projectId)
                assertNotEquals(option.id, id)
            }
        }
        assertNull(repository.findById("missing"))
        assertNull(repository.project("missing"))
    }

    @Test fun catalogsAreSeparatedBySection() {
        val construction = repository.search("", null, null, section = "construction")
        val furniture = repository.search("", null, null, section = "furniture")
        assertEquals(18, construction.size)
        assertEquals(18, furniture.size)
        assertEquals(setOf("Muros", "Pisos", "Techos"), construction.map { it.category }.toSet())
        assertEquals(setOf("Puertas", "Armarios", "Camas"), furniture.map { it.category }.toSet())
        assertTrue(repository.search("", "Camas", null, section = "construction").isEmpty())
        assertTrue(repository.search("", "Muros", null, section = "furniture").isEmpty())
        assertTrue(repository.search("", null, null, section = "unknown").isEmpty())
    }

    @Test fun furnitureSearchAndRelatedLinksStayInTheirSection() {
        assertEquals(3, repository.search("cama cajones", "Camas", null, section = "furniture").size)
        assertEquals(3, repository.search("correderas", "Armarios", null, section = "furniture").size)
        assertEquals(3, repository.search("bastidor panel", "Puertas", null, section = "furniture").size)
        repository.search("", null, null, section = "furniture").forEach { option ->
            option.relatedIds.forEach { id ->
                assertEquals("furniture", repository.findById(id)?.section)
            }
        }
    }

    @Test fun personalCatalogHasOnlyItsThreeCategories() {
        val result = repository.search("", null, null, section = "personal")
        assertEquals(18, result.size)
        assertEquals(setOf("Ajedrez", "Casitas para pájaros", "Botes"), result.map { it.category }.toSet())
        assertEquals(3, repository.search("tres compartimentos", "Casitas para pájaros", null, section = "personal").size)
        assertEquals(3, repository.search("plegable", "Ajedrez", null, section = "personal").size)
        assertTrue(repository.search("", "Pisos", null, section = "personal").isEmpty())
        assertTrue(repository.search("", "Botes", null, section = "furniture").isEmpty())
    }

    @Test fun chessAndBoatsIncludeTheirCompanionInstructions() {
        repository.search("", null, null, section = "personal").forEach { option ->
            if (option.category == "Ajedrez" || option.category == "Botes") {
                assertTrue(option.accessoryTitle.isNotBlank())
                assertTrue(option.accessoryMaterials.isNotEmpty())
                assertEquals(4, option.accessorySteps.size)
                assertIllustrated(option.accessorySteps)
            } else {
                assertTrue(option.accessorySteps.isEmpty())
            }
        }
        repository.search("", null, null, section = "construction").forEach {
            assertTrue(it.accessorySteps.isEmpty())
        }
    }

    private fun assertIllustrated(steps: List<TutorialStep>) {
        val illustrations = steps.mapNotNull { it.illustration }
        assertEquals(steps.size, illustrations.size)
        assertEquals(steps.size, illustrations.distinctBy { it.drawable }.size)
        assertTrue(illustrations.all { it.description.isNotBlank() })
    }
}

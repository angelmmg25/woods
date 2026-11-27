package com.example.woods.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.woods.ui.components.*

@Composable
fun HomeScreen(onConstruction: () -> Unit, onFurniture: () -> Unit, onPersonal: () -> Unit,
               onCredits: () -> Unit = {}) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("¿Qué quieres hacer?", style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) }
        item { WoodsCoverCard("Construcción y mejoras del hogar", "facade", onConstruction, overlay = true) }
        item { WoodsCoverCard("Muebles y organización", "bed", onFurniture, overlay = true) }
        item { WoodsCoverCard("Proyectos personales", "chess", onPersonal, overlay = true) }
        item { TextButton(onClick = onCredits) { Text("Créditos de fotografías") } }
    }
}

@Composable
private fun CategoryHome(title: String, categories: List<Pair<String, String>>,
                         onCategory: (String) -> Unit, onExplore: () -> Unit, exploreLabel: String,
                         contenidoAdicional: (@Composable () -> Unit)? = null) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text("Elige lo que quieres construir.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
        }
        contenidoAdicional?.let { contenido -> item(key = "contenido_adicional") { contenido() } }
        categories.forEach { (category, photo) ->
            item(key = category) { WoodsCoverCard(category, photo, { onCategory(category) }) }
        }
        item { OutlinedButton(onClick = onExplore, modifier = Modifier.fillMaxWidth()) { Text(exploreLabel) } }
    }
}

@Composable
fun ConstructionHomeScreen(
    onCategory: (String) -> Unit,
    onExplore: () -> Unit,
    pronostico: EstadoPronostico,
    lugar: String,
    onConsultarPronostico: () -> Unit
) = CategoryHome(
    "Construcción y mejoras del hogar",
    listOf("Muros" to "wall", "Pisos" to "floor", "Techos" to "roof"),
    onCategory, onExplore, "Ver todos los proyectos de construcción"
) { PronosticoCard(lugar, pronostico, onConsultarPronostico) }

@Composable
fun FurnitureHomeScreen(onCategory: (String) -> Unit, onExplore: () -> Unit) =
    CategoryHome("Muebles y organización", listOf("Puertas" to "door_panel", "Armarios" to "wardrobe",
        "Camas" to "bed"), onCategory, onExplore, "Ver todos los proyectos de muebles")

@Composable
fun PersonalHomeScreen(onCategory: (String) -> Unit, onExplore: () -> Unit) =
    CategoryHome("Proyectos personales", listOf("Ajedrez" to "chess", "Casitas para pájaros" to "birdhouse",
        "Botes" to "canoe_strip"), onCategory, onExplore, "Ver todos los proyectos personales")

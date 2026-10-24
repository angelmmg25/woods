package com.example.woods.ui.screens.catalog

import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.woods.data.model.ConstructionProject
import com.example.woods.ui.components.*

@Composable
fun CatalogScreen(state: CatalogUiState, projects: List<ConstructionProject>, categories: List<String>,
                  lockedCategory: String?, section: String, onSearch: (String) -> Unit, onCategory: (String?) -> Unit,
                  onSystem: (String?) -> Unit, onNeed: (String?) -> Unit, onClear: () -> Unit,
                  onOpen: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val finishSearch: () -> Unit = { focusManager.clearFocus(); keyboard?.hide() }
    val category = lockedCategory ?: state.category
    val available = projects.filter { category == null || it.category == category }
    val systems = available.map { it.system }.distinct()
    val needs = available.map { it.need }.distinct()
    val visible = projects.filter { project -> state.solutions.any { it.projectId == project.id } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text(lockedCategory?.let { "Proyectos para ${it.lowercase()}" } ?: if (section == "furniture") "Todos los proyectos de muebles" else if (section == "personal") "Todos los proyectos personales" else "Todos los proyectos de construcción", style = MaterialTheme.typography.headlineMedium)
            Text("Elige el tipo de proyecto. Después podrás comparar sus materiales.", modifier = Modifier.padding(top = 8.dp)) }
        item { OutlinedTextField(state.query, onSearch, label = { Text(category?.let { "Buscar en ${it.lowercase()}" } ?: "Buscar proyectos o materiales") }, singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { finishSearch() }),
            modifier = Modifier.fillMaxWidth()) }
        if (lockedCategory == null) item {
            Text("Aplicación", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(state.category == null, { onCategory(null) }, label = { Text("Todas") }) }
                items(categories) { value -> FilterChip(state.category == value, { onCategory(value) }, label = { Text(value) }) }
            }
        }
        item { Text("¿Qué quieres resolver?", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(state.need == null, { onNeed(null) }, label = { Text("Todas las necesidades") }) }
                items(needs) { value -> FilterChip(state.need == value, { onNeed(if (state.need == value) null else value) }, label = { Text(value) }) }
            }
        }
        item { Text("Sistema", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(state.system == null, { onSystem(null) }, label = { Text("Todos") }) }
                items(systems) { value -> FilterChip(state.system == value, { onSystem(if (state.system == value) null else value) }, label = { Text(value) }) }
            }
        }
        item { Text("${visible.size} proyectos", style = MaterialTheme.typography.titleMedium)
            if (state.query.isNotBlank() || state.system != null || state.need != null || (lockedCategory == null && state.category != null))
                TextButton(onClick = onClear) { Text("Limpiar búsqueda y filtros") }
        }
        if (visible.isEmpty()) item { Text("No hay proyectos con estos criterios. Prueba otra búsqueda o limpia los filtros.") }
        items(visible, key = { it.id }) { project ->
            WoodsCoverCard(project.name, WoodsImages.projectKey(project.id), { onOpen(project.id) },
                modifier = Modifier.animateItem(fadeInSpec = tween(160), placementSpec = tween(220),
                    fadeOutSpec = tween(140)))
        }
    }
}

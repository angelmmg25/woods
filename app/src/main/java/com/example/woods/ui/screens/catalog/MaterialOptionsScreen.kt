package com.example.woods.ui.screens.catalog

import androidx.compose.animation.core.tween
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.woods.ui.components.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextOverflow
import com.example.woods.data.model.ConstructionProject
import com.example.woods.data.model.ConstructionSolution
import java.text.Normalizer
import java.util.Locale

@Composable
fun MaterialOptionsScreen(project: ConstructionProject?, options: List<ConstructionSolution>, onOpen: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val finishSearch: () -> Unit = { focusManager.clearFocus(); keyboard?.hide() }
    var query by rememberSaveable(project?.id) { mutableStateOf("") }
    if (project == null) { Text("Proyecto no disponible. Vuelve al catálogo.", Modifier.padding(24.dp)); return }
    fun normalized(value: String) = Normalizer.normalize(value, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
    val words = normalized(query).split(Regex("\\s+")).filter { it.isNotBlank() }
    val visible = options.filter { option -> words.all { it in normalized(option.name + " " + option.woodReason) } }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            WoodsPhoto(WoodsImages.projectKey(project.id), project.name,
                Modifier.fillMaxWidth().height(180.dp))
            Spacer(Modifier.height(16.dp))
            Text(project.category, color = MaterialTheme.colorScheme.primary)
            Text(project.name, style = MaterialTheme.typography.headlineMedium)
            Text(project.description, Modifier.padding(top = 10.dp)) }
        item { Text("Compara materiales", style = MaterialTheme.typography.titleLarge)
            Text("Cada alternativa requiere un producto adecuado al sistema. La especie por sí sola no define la instalación.") }
        item { OutlinedTextField(query, { query = it }, label = { Text("Buscar entre estas alternativas") }, singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { finishSearch() }),
            modifier = Modifier.fillMaxWidth())
            if (query.isNotBlank()) TextButton(onClick = { query = "" }) { Text("Limpiar búsqueda") } }
        item { Text("${visible.size} de ${options.size} alternativas") }
        if (visible.isEmpty()) item { Text("No hay coincidencias. Prueba otro nombre o limpia la búsqueda.") }
        items(visible, key = { it.id }) { option ->
            Card(onClick = { onOpen(option.id) },
                modifier = Modifier.animateItem(fadeInSpec = tween(160), placementSpec = tween(220),
                    fadeOutSpec = tween(140)).fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.width(108.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        WoodsMaterialPhoto(option.species, Modifier.fillMaxWidth().height(132.dp))
                        Text(WoodsImages.materialLabel(option.species), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(option.species, style = MaterialTheme.typography.titleMedium)
                        Text(option.woodReason, style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("Ver ficha  ›", style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

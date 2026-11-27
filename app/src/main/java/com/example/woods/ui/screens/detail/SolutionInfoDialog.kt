package com.example.woods.ui.screens.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.woods.R
import com.example.woods.data.model.ConstructionSolution
import com.example.woods.data.model.TutorialStep
import com.example.woods.ui.components.*

@Composable
fun SolutionInfoDialog(solution: ConstructionSolution, title: String, lines: List<String>, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val compact = configuration.screenHeightDp < 480
    val maxHeight = minOf(720.dp, configuration.screenHeightDp.dp * 0.86f)
    var linkError by rememberSaveable(solution.id, title) { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp) {
            Column(Modifier.fillMaxWidth().heightIn(max = maxHeight).padding(if (compact) 12.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(painterResource(WoodsImages.sectionIcon(title)), null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                    Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 2,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) { Icon(painterResource(R.drawable.ic_woods_close), "Cerrar ventana") }
                }
                Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    when (title) {
                        "Por qué elegir esta alternativa" -> {
                            WoodsMaterialPhoto(solution.species, Modifier.fillMaxWidth().height(168.dp))
                            Text(WoodsImages.materialLabel(solution.species), style = MaterialTheme.typography.bodySmall)
                            Text(solution.species, style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary)
                            Text(solution.woodReason)
                            WoodsNote("Comprueba el producto, el acabado y las condiciones del sistema elegido.")
                        }
                        "Herramientas y materiales" -> {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                WoodsPhoto("tools", "Herramientas de carpintería", Modifier.weight(1f).height(140.dp))
                                WoodsPhoto(WoodsImages.projectKey(solution.projectId), "Referencia del proyecto",
                                    Modifier.weight(1f).height(140.dp))
                            }
                            Text("Herramientas y equipo", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                            solution.tools.forEach { InformationBullet(it) }
                            Text("Materiales y componentes", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary)
                            solution.components.forEach { InformationBullet(it) }
                            WoodsNote("Consulta las indicaciones del fabricante y utiliza protección adecuada.")
                        }
                        "Tutorial ilustrado" -> {
                            WoodsNote("Para ejecutar, sigue el proyecto y las instrucciones de los productos seleccionados.")
                            solution.tutorial.forEachIndexed { index, step -> NumberedStep(index + 1, step) }
                        }
                        "Maderas y origen" -> {
                            WoodsPhoto(WoodsImages.originKey(solution.species), "Origen de ${solution.species}",
                                Modifier.fillMaxWidth().height(170.dp))
                            Text(solution.species, style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary)
                            Text(solution.origin)
                            if (!WoodsImages.materialKeys(solution.species).first().startsWith("origin_")) {
                                WoodsMaterialPhoto(solution.species, Modifier.fillMaxWidth().height(145.dp))
                                Text(WoodsImages.materialLabel(solution.species), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        "Fuentes técnicas" -> {
                            solution.resources.forEach { resource ->
                                Text(resource.title, style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary)
                                Text(resource.content)
                                resource.url?.let { url ->
                                    OutlinedButton(onClick = {
                                        linkError = null
                                        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                        catch (_: ActivityNotFoundException) { linkError = "No hay un navegador disponible para abrir este recurso." }
                                        catch (_: SecurityException) { linkError = "No se pudo abrir este recurso. Revisa el navegador del dispositivo." }
                                    }, modifier = Modifier.fillMaxWidth()) { Text("Abrir referencia") }
                                }
                                HorizontalDivider()
                            }
                            linkError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        }
                        solution.accessoryTitle -> {
                            Text("Materiales complementarios", style = MaterialTheme.typography.titleMedium)
                            solution.accessoryMaterials.forEach { InformationBullet(it) }
                            solution.accessorySteps.forEachIndexed { index, step -> NumberedStep(index + 1, step) }
                        }
                        else -> {
                            WoodsPhoto(WoodsImages.projectKey(solution.projectId), solution.application,
                                Modifier.fillMaxWidth().height(if (compact) 100.dp else 150.dp))
                            Text("Referencia visual del proyecto", style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            lines.forEach { line ->
                                if (line == "Preparación" || line == "Alcance y limitaciones") {
                                    Text(line, style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary)
                                } else InformationBullet(line)
                            }
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Button(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) { Text("Cerrar") }
            }
        }
    }
}

@Composable
private fun InformationBullet(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("•", color = MaterialTheme.colorScheme.primary)
        Text(text, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun NumberedStep(number: Int, step: TutorialStep) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(color = MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.extraLarge) {
                Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Text(number.toString(), color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleMedium)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(step.title, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(step.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
        step.illustration?.let { illustration ->
            Image(
                painter = painterResource(illustration.drawable),
                contentDescription = illustration.description,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.medium)
            )
        }
    }
}

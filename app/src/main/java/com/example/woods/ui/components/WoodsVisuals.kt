package com.example.woods.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WoodsPhoto(key: String, description: String?, modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop) {
    Image(painterResource(WoodsImages.resource(key)), contentDescription = description,
        contentScale = contentScale, modifier = modifier)
}

@Composable
fun WoodsCoverCard(title: String, photoKey: String, onClick: () -> Unit,
    modifier: Modifier = Modifier, overlay: Boolean = false) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        if (overlay) {
            Box(Modifier.fillMaxWidth().height(206.dp)) {
                WoodsPhoto(photoKey, null, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))))
                Text(title, style = MaterialTheme.typography.headlineSmall,
                    color = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(18.dp))
            }
        } else {
            WoodsPhoto(photoKey, title, Modifier.fillMaxWidth().height(174.dp))
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("›", style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun WoodsMaterialPhoto(species: String, modifier: Modifier = Modifier) {
    val keys = WoodsImages.materialKeys(species)
    Row(modifier.clip(MaterialTheme.shapes.small), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        keys.forEach { key ->
            WoodsPhoto(key, WoodsImages.materialCaption(key), Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
fun WoodsSectionRow(title: String, icon: Int, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(painterResource(icon), contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(9.dp).size(22.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
fun WoodsNote(text: String) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small) {
        Text(text, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(14.dp))
    }
}

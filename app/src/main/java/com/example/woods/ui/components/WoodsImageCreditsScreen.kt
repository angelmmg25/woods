package com.example.woods.ui.components

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private data class PhotoCredit(val key: String, val label: String, val title: String,
    val author: String, val source: String, val license: String, val licenseUrl: String, val changes: String)
private val photoCredits = listOf(
    PhotoCredit("attic", "Ático con vigas", "Ático en obra con vigas de madera", "Castorly Stock", "https://www.pexels.com/photo/wooden-beams-in-an-attic-9043415/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("bed", "Estructura de cama de madera", "Estructura de cama de madera", "Autor indicado en la página fuente", "https://www.pexels.com/photo/a-bed-with-wooden-slats-and-a-wooden-headboard-17219683/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("bed_drawers", "Cama con cajones · referencia", "Cama con cajones · referencia", "Autor indicado en la página fuente", "https://www.pexels.com/photo/drawers-under-the-bed-9646748/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("birdhouse", "Caja nido de madera", "Wooden Birdhouse on Birch Tree.jpg", "Yamola48", "https://commons.wikimedia.org/wiki/File:Wooden_Birdhouse_on_Birch_Tree.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("birdhouses", "Cajas nido independientes · referencia de conjunto", "Bird Houses on the Wood Pole", "Autor indicado en la página fuente", "https://www.pexels.com/photo/bird-houses-on-the-wood-pole-5505972/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("canoe_plywood", "Canoa de contrachapado en construcción", "Canoe stitch and glue.jpg", "Kevin Saff", "https://commons.wikimedia.org/wiki/File:Canoe_stitch_and_glue.jpg", "CC BY-SA 2.0", "https://creativecommons.org/licenses/by-sa/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("canoe_strip", "Canoa de tiras de madera", "Wood strip canoe 16 foot.jpg", "Dan Bollinger", "https://commons.wikimedia.org/wiki/File:Wood_strip_canoe_16_foot.jpg", "CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("chess", "Tablero de ajedrez de madera", "Chess game Staunton No. 6 perfil view 8.jpg", "Wilfredor", "https://commons.wikimedia.org/wiki/File:Chess_game_Staunton_No._6_perfil_view_8.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("chess_fold", "Tablero de ajedrez tipo caja", "Empty wooden chessboard.jpg", "Paul Lloyd", "https://commons.wikimedia.org/wiki/File:Empty_wooden_chessboard.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("door_flat", "Puerta de madera · referencia", "Puerta de madera · referencia", "Autor indicado en la página fuente", "https://www.pexels.com/photo/a-wooden-door-near-the-mirror-8135108/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("door_panel", "Puerta de madera con paneles", "Puerta de madera con paneles", "Autor indicado en la página fuente", "https://www.pexels.com/photo/wooden-door-and-wall-19132769/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("facade", "Fachada de madera", "Fachada de madera", "Autor indicado en la página fuente", "https://www.pexels.com/photo/modern-wooden-facade-building-with-large-windows-35570918/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("floor", "Piso de madera", "Piso de madera", "Autor indicado en la página fuente", "https://www.pexels.com/photo/brown-wooden-parquet-floor-in-the-room-8146323/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("floor_detail", "Parquet de madera", "Parquet de madera", "Autor indicado en la página fuente", "https://www.pexels.com/photo/wooden-floor-tiles-7789867/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("origin_ash", "Especie de origen · Fresno", "Fraxinus excelsior.jpg", "No machine-readable author provided. MPF assumed (based on copyright claims).", "https://commons.wikimedia.org/wiki/File:Fraxinus_excelsior.jpg", "CC BY 2.5", "https://creativecommons.org/licenses/by/2.5", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_birch", "Especie de origen · Abedul", "Betula pendula Finland.jpg", "Percita at Flickr", "https://commons.wikimedia.org/wiki/File:Betula_pendula_Finland.jpg", "CC BY-SA 2.0", "https://creativecommons.org/licenses/by-sa/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_cedar", "Especie de origen · Cedro rojo occidental", "Thuja plicata Vancouver.jpg", "abdallahh from Montréal, Canada", "https://commons.wikimedia.org/wiki/File:Thuja_plicata_Vancouver.jpg", "CC BY 2.0", "https://creativecommons.org/licenses/by/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_cypress", "Especie de origen · Ciprés", "Εθνικός Δρυμός Σαμαριάς.jpg", "Andloukakis", "https://commons.wikimedia.org/wiki/File:%CE%95%CE%B8%CE%BD%CE%B9%CE%BA%CF%8C%CF%82_%CE%94%CF%81%CF%85%CE%BC%CF%8C%CF%82_%CE%A3%CE%B1%CE%BC%CE%B1%CF%81%CE%B9%CE%AC%CF%82.jpg", "CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_cypress_au", "Especie de origen · Ciprés blanco australiano", "Callitris glaucophylla DSC 2465.jpg", "Margaret Donald", "https://commons.wikimedia.org/wiki/File:Callitris_glaucophylla_DSC_2465.jpg", "CC BY-SA 2.0", "https://creativecommons.org/licenses/by-sa/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_douglas", "Especie de origen · Douglas fir", "Pseudotsuga menziesii 4584.JPG", "Walter Siegmund (talk)", "https://commons.wikimedia.org/wiki/File:Pseudotsuga_menziesii_4584.JPG", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_maple", "Especie de origen · Arce duro", "Acer saccharum 1-jgreenlee (5098070608).jpg", "Superior National Forest", "https://commons.wikimedia.org/wiki/File:Acer_saccharum_1-jgreenlee_(5098070608).jpg", "CC BY 2.0", "https://creativecommons.org/licenses/by/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_meranti", "Especie de origen · Shorea · referencia del grupo meranti", "Shorea roxburghii.jpg", "Ahoerstemeier", "https://commons.wikimedia.org/wiki/File:Shorea_roxburghii.jpg", "CC BY-SA 3.0", "http://creativecommons.org/licenses/by-sa/3.0/", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_oak", "Especie de origen · Roble europeo", "Quercus robur.jpg", "Autoría indicada en la fuente", "https://commons.wikimedia.org/wiki/File:Quercus_robur.jpg", "CC BY-SA 3.0", "http://creativecommons.org/licenses/by-sa/3.0/", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_okoume", "Especie de origen · Okumé", "MPADN0021.jpg", "Unknown authorUnknown author", "https://commons.wikimedia.org/wiki/File:MPADN0021.jpg", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_pine", "Especie de origen · Pino radiata", "Pinus radiata BigSur.jpg", "dalvenjah on Flickr", "https://commons.wikimedia.org/wiki/File:Pinus_radiata_BigSur.jpg", "CC BY-SA 2.0", "https://creativecommons.org/licenses/by-sa/2.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_sapele", "Especie de origen · Sapeli", "Sapele Tree Congo Brazzaville.jpg", "Robert Sharp", "https://commons.wikimedia.org/wiki/File:Sapele_Tree_Congo_Brazzaville.jpg", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_spruce", "Especie de origen · Pícea europea", "Kuusk Keila-Paldiski rdt ääres.jpg", "Ivar Leidus", "https://commons.wikimedia.org/wiki/File:Kuusk_Keila-Paldiski_rdt_%C3%A4%C3%A4res.jpg", "CC BY-SA 3.0 ee", "https://creativecommons.org/licenses/by-sa/3.0/ee/deed.en", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_walnut", "Especie de origen · Nogal americano", "Black Walnut nut and leave detail.JPG", "Autoría indicada en la fuente", "https://commons.wikimedia.org/wiki/File:Black_Walnut_nut_and_leave_detail.JPG", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_whitecedar", "Especie de origen · Cedro blanco oriental", "Thuja occidentalis.jpg", "Autoría indicada en la fuente", "https://commons.wikimedia.org/wiki/File:Thuja_occidentalis.jpg", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_whiteoak", "Especie de origen · Roble blanco americano", "Keeler Oak Tree - distance photo, May 2013.jpg", "Marty Aligata at English Wikipedia", "https://commons.wikimedia.org/wiki/File:Keeler_Oak_Tree_-_distance_photo,_May_2013.jpg", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("origin_yellowcedar", "Especie de origen · Cedro amarillo de Alaska", "Cupressus nootkatensis 5879.JPG", "Walter Siegmund (talk)", "https://commons.wikimedia.org/wiki/File:Cupressus_nootkatensis_5879.JPG", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("plywood_edge", "Contrachapado de abedul · referencia de capas", "Birke Multiplex.JPG", "Lutzeputz", "https://commons.wikimedia.org/wiki/File:Birke_Multiplex.JPG", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("roof", "Cerchas de madera", "Wooden roof structure.jpg", "Riisipuuro", "https://commons.wikimedia.org/wiki/File:Wooden_roof_structure.jpg", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("tools", "Herramientas de carpintería", "Herramientas de carpintería", "Autor indicado en la página fuente", "https://www.pexels.com/photo/tools-of-joiner-placed-on-wooden-table-5973908/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("wall", "Revestimiento interior", "Revestimiento interior", "Matheus Bertelli", "https://www.pexels.com/photo/a-wooden-wall-inside-the-bedroom-9056676/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("wardrobe", "Armario de madera", "Armario de madera", "Autor indicado en la página fuente", "https://www.pexels.com/photo/large-bed-in-bedroom-with-wooden-wardrobe-19878516/", "Pexels License", "https://www.pexels.com/license/", "Redimensionada y comprimida para uso local en la aplicación."),
    PhotoCredit("wardrobe_slide", "Armario de puertas correderas", "Sliding-wardrobe.jpg", "Spaceslide", "https://commons.wikimedia.org/wiki/File:Sliding-wardrobe.jpg", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_ash", "Madera de fresno", "16 wood samples.jpg", "Anonimski", "https://commons.wikimedia.org/wiki/File:16_wood_samples.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Recorte de la muestra correspondiente de 16 wood samples; redimensionada y comprimida. Se conserva CC0."),
    PhotoCredit("wood_birch", "Madera de abedul", "16 wood samples.jpg", "Anonimski", "https://commons.wikimedia.org/wiki/File:16_wood_samples.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Recorte de la muestra correspondiente de 16 wood samples; redimensionada y comprimida. Se conserva CC0."),
    PhotoCredit("wood_cedar", "Madera de cedro rojo occidental", "Radial section of a WRC wood specimen (Thuja plicata).jpg", "G-Lignum", "https://commons.wikimedia.org/wiki/File:Radial_section_of_a_WRC_wood_specimen_(Thuja_plicata).jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_cedar_white", "Sección de cedro blanco oriental", "2025-03-17 14 13 19 A recently-cut Arborvitae log along Mercer County Route 579 (Bear Tavern Road) in the Mountainview section of Ewing Township, Mercer County, New Jersey.jpg", "Famartin", "https://commons.wikimedia.org/wiki/File:2025-03-17_14_13_19_A_recently-cut_Arborvitae_log_along_Mercer_County_Route_579_(Bear_Tavern_Road)_in_the_Mountainview_section_of_Ewing_Township,_Mercer_County,_New_Jersey.jpg", "CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_douglas", "Sección de Douglas fir", "Douglasie2.jpg", "User:Petwoe modified by User:B.navez", "https://commons.wikimedia.org/wiki/File:Douglasie2.jpg", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_maple", "Madera de arce duro americano", "Quartersawn White Hard Sugar Maple wood blank.jpg", "Stephen Ondich", "https://commons.wikimedia.org/wiki/File:Quartersawn_White_Hard_Sugar_Maple_wood_blank.jpg", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_oak", "Madera de roble europeo", "16 wood samples.jpg", "Anonimski", "https://commons.wikimedia.org/wiki/File:16_wood_samples.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Recorte de la muestra correspondiente de 16 wood samples; redimensionada y comprimida. Se conserva CC0."),
    PhotoCredit("wood_sapele", "Madera de sapeli", "Sapele 001.jpg", "Villanueva", "https://commons.wikimedia.org/wiki/File:Sapele_001.jpg", "Public domain", "", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada."),
    PhotoCredit("wood_spruce", "Madera de pícea europea", "16 wood samples.jpg", "Anonimski", "https://commons.wikimedia.org/wiki/File:16_wood_samples.jpg", "CC0", "http://creativecommons.org/publicdomain/zero/1.0/deed.en", "Recorte de la muestra correspondiente de 16 wood samples; redimensionada y comprimida. Se conserva CC0."),
    PhotoCredit("wood_walnut", "Sección de nogal americano", "Juglans nigra MHNT.BOT.2018.6.22.jpg", "Roger Culos", "https://commons.wikimedia.org/wiki/File:Juglans_nigra_MHNT.BOT.2018.6.22.jpg", "CC BY-SA 3.0", "https://creativecommons.org/licenses/by-sa/3.0", "Redimensionada y comprimida; recorte de presentación en la interfaz. La imagen derivada conserva la licencia indicada.")
)

@Composable
fun WoodsImageCreditsScreen() {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    fun open(url: String) {
        error = null
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: ActivityNotFoundException) { error = "No hay un navegador disponible para abrir el enlace." }
        catch (_: SecurityException) { error = "No se pudo abrir el enlace." }
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Fotografías", style = MaterialTheme.typography.headlineMedium)
            Text("Imágenes de referencia guardadas en la aplicación. Cada fotografía conserva su autoría y licencia.",
                modifier = Modifier.padding(top = 8.dp))
        }
        error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
        items(photoCredits, key = { it.key }) { credit ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WoodsPhoto(credit.key, credit.label, Modifier.fillMaxWidth().height(130.dp))
                    Text(credit.label, style = MaterialTheme.typography.titleMedium)
                    Text(credit.title, style = MaterialTheme.typography.bodySmall)
                    Text("${credit.author} · ${credit.license}", style = MaterialTheme.typography.bodyMedium)
                    Text(credit.changes, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { open(credit.source) }) { Text("Ver fotografía original") }
                    if (credit.licenseUrl.isNotBlank()) {
                        TextButton(onClick = { open(credit.licenseUrl) }) { Text("Consultar licencia") }
                    }
                }
            }
        }
    }
}

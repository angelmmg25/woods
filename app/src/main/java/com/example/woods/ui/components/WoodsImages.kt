package com.example.woods.ui.components

import com.example.woods.R
import java.util.Locale

/** Local photographs: no network requests or image-loading dependencies. */
object WoodsImages {
    private val photographs = mapOf(
        "attic" to R.drawable.woods_attic,
        "bed" to R.drawable.woods_bed,
        "bed_drawers" to R.drawable.woods_bed_drawers,
        "birdhouse" to R.drawable.woods_birdhouse,
        "birdhouses" to R.drawable.woods_birdhouses,
        "canoe_plywood" to R.drawable.woods_canoe_plywood,
        "canoe_strip" to R.drawable.woods_canoe_strip,
        "chess" to R.drawable.woods_chess,
        "chess_fold" to R.drawable.woods_chess_fold,
        "door_flat" to R.drawable.woods_door_flat,
        "door_panel" to R.drawable.woods_door_panel,
        "facade" to R.drawable.woods_facade,
        "floor" to R.drawable.woods_floor,
        "floor_detail" to R.drawable.woods_floor_detail,
        "origin_ash" to R.drawable.woods_origin_ash,
        "origin_birch" to R.drawable.woods_origin_birch,
        "origin_cedar" to R.drawable.woods_origin_cedar,
        "origin_cypress" to R.drawable.woods_origin_cypress,
        "origin_cypress_au" to R.drawable.woods_origin_cypress_au,
        "origin_douglas" to R.drawable.woods_origin_douglas,
        "origin_maple" to R.drawable.woods_origin_maple,
        "origin_meranti" to R.drawable.woods_origin_meranti,
        "origin_oak" to R.drawable.woods_origin_oak,
        "origin_okoume" to R.drawable.woods_origin_okoume,
        "origin_pine" to R.drawable.woods_origin_pine,
        "origin_sapele" to R.drawable.woods_origin_sapele,
        "origin_spruce" to R.drawable.woods_origin_spruce,
        "origin_walnut" to R.drawable.woods_origin_walnut,
        "origin_whitecedar" to R.drawable.woods_origin_whitecedar,
        "origin_whiteoak" to R.drawable.woods_origin_whiteoak,
        "origin_yellowcedar" to R.drawable.woods_origin_yellowcedar,
        "plywood_edge" to R.drawable.woods_plywood_edge,
        "roof" to R.drawable.woods_roof,
        "tools" to R.drawable.woods_tools,
        "wall" to R.drawable.woods_wall,
        "wardrobe" to R.drawable.woods_wardrobe,
        "wardrobe_slide" to R.drawable.woods_wardrobe_slide,
        "wood_ash" to R.drawable.woods_wood_ash,
        "wood_birch" to R.drawable.woods_wood_birch,
        "wood_cedar" to R.drawable.woods_wood_cedar,
        "wood_cedar_white" to R.drawable.woods_wood_cedar_white,
        "wood_douglas" to R.drawable.woods_wood_douglas,
        "wood_maple" to R.drawable.woods_wood_maple,
        "wood_oak" to R.drawable.woods_wood_oak,
        "wood_sapele" to R.drawable.woods_wood_sapele,
        "wood_spruce" to R.drawable.woods_wood_spruce,
        "wood_walnut" to R.drawable.woods_wood_walnut
    )
    fun resource(key: String): Int = photographs.getValue(key)
    fun projectKey(id: String): String = when (id) {
        "muro_interior" -> "wall"
        "muro_exterior" -> "facade"
        "piso_flotante" -> "floor"
        "piso_macizo" -> "floor_detail"
        "techo_cerchas" -> "roof"
        "techo_atico" -> "attic"
        "puerta_panel" -> "door_panel"
        "puerta_plana" -> "door_flat"
        "armario_abatible" -> "wardrobe"
        "armario_corredera" -> "wardrobe_slide"
        "cama_listones" -> "bed"
        "cama_cajones" -> "bed_drawers"
        "ajedrez_macizo" -> "chess"
        "ajedrez_plegable" -> "chess_fold"
        "nido_simple" -> "birdhouse"
        "nido_triple" -> "birdhouses"
        "canoa_tiras" -> "canoe_strip"
        "canoa_tableros" -> "canoe_plywood"
        else -> "wall"
    }

    private fun speciesKey(species: String): String {
        val name = species.lowercase(Locale.ROOT)
        return when {
            "douglas" in name || "oregón" in name -> "douglas"
            "cedro rojo" in name -> "cedar"
            "cedro blanco" in name -> "whitecedar"
            "cedro amarillo" in name -> "yellowcedar"
            "ciprés blanco" in name -> "cypress_au"
            "ciprés" in name -> "cypress"
            "pino" in name -> "pine"
            "pícea" in name -> "spruce"
            "roble blanco" in name -> "whiteoak"
            "roble" in name -> "oak"
            "arce" in name -> "maple"
            "abedul" in name -> "birch"
            "fresno" in name -> "ash"
            "nogal" in name -> "walnut"
            "okumé" in name -> "okoume"
            "meranti" in name -> "meranti"
            "sapeli" in name -> "sapele"
            else -> "pine"
        }
    }
    fun originKey(species: String): String = "origin_${speciesKey(species)}"

    fun materialKeys(species: String): List<String> {
        val name = species.lowercase(Locale.ROOT)
        if ("contrachapado" in name) return listOf("plywood_edge")
        val first = when (speciesKey(species)) {
            "cedar" -> "wood_cedar"
            "whitecedar" -> "wood_cedar_white"
            "douglas" -> "wood_douglas"
            "spruce" -> "wood_spruce"
            "oak" -> "wood_oak"
            "maple" -> "wood_maple"
            "ash" -> "wood_ash"
            "walnut" -> "wood_walnut"
            "birch" -> "wood_birch"
            "sapele" -> "wood_sapele"
            else -> originKey(species)
        }
        return if ("+" in name && "nogal" in name) listOf(first, "wood_walnut") else listOf(first)
    }
    fun materialLabel(species: String): String = when {
        materialKeys(species).first().startsWith("origin_") -> "Especie de origen"
        "contrachapado" in species.lowercase(Locale.ROOT) -> "Capas del tablero · referencia"
        "+" in species -> "Maderas clara y oscura"
        else -> "Referencia de la madera"
    }
    fun materialCaption(key: String): String = when (key) {
        "wall" -> "Revestimiento interior"
        "facade" -> "Fachada de madera"
        "floor" -> "Piso de madera"
        "floor_detail" -> "Parquet de madera"
        "roof" -> "Cerchas de madera"
        "attic" -> "Ático con vigas"
        "door_panel" -> "Puerta de madera con paneles"
        "door_flat" -> "Puerta de madera · referencia"
        "bed" -> "Estructura de cama de madera"
        "bed_drawers" -> "Cama con cajones · referencia"
        "wardrobe" -> "Armario de madera"
        "wardrobe_slide" -> "Armario de puertas correderas"
        "chess" -> "Tablero de ajedrez de madera"
        "chess_fold" -> "Tablero de ajedrez tipo caja"
        "birdhouse" -> "Caja nido de madera"
        "birdhouses" -> "Cajas nido independientes · referencia de conjunto"
        "canoe_strip" -> "Canoa de tiras de madera"
        "canoe_plywood" -> "Canoa de contrachapado en construcción"
        "tools" -> "Herramientas de carpintería"
        "plywood_edge" -> "Contrachapado de abedul · referencia de capas"
        "wood_oak" -> "Madera de roble europeo"
        "wood_birch" -> "Madera de abedul"
        "wood_ash" -> "Madera de fresno"
        "wood_spruce" -> "Madera de pícea europea"
        "wood_maple" -> "Madera de arce duro americano"
        "wood_walnut" -> "Sección de nogal americano"
        "wood_cedar" -> "Madera de cedro rojo occidental"
        "wood_cedar_white" -> "Sección de cedro blanco oriental"
        "wood_douglas" -> "Sección de Douglas fir"
        "wood_sapele" -> "Madera de sapeli"
        "origin_pine" -> "Especie de origen · Pino radiata"
        "origin_cedar" -> "Especie de origen · Cedro rojo occidental"
        "origin_douglas" -> "Especie de origen · Douglas fir"
        "origin_oak" -> "Especie de origen · Roble europeo"
        "origin_whiteoak" -> "Especie de origen · Roble blanco americano"
        "origin_maple" -> "Especie de origen · Arce duro"
        "origin_ash" -> "Especie de origen · Fresno"
        "origin_walnut" -> "Especie de origen · Nogal americano"
        "origin_birch" -> "Especie de origen · Abedul"
        "origin_spruce" -> "Especie de origen · Pícea europea"
        "origin_cypress_au" -> "Especie de origen · Ciprés blanco australiano"
        "origin_yellowcedar" -> "Especie de origen · Cedro amarillo de Alaska"
        "origin_whitecedar" -> "Especie de origen · Cedro blanco oriental"
        "origin_cypress" -> "Especie de origen · Ciprés"
        "origin_okoume" -> "Especie de origen · Okumé"
        "origin_meranti" -> "Especie de origen · Shorea · referencia del grupo meranti"
        "origin_sapele" -> "Especie de origen · Sapeli"
        else -> "Referencia visual"
    }
    fun sectionIcon(title: String): Int = when (title) {
        "Por qué elegir esta alternativa" -> R.drawable.ic_woods_leaf
        "Herramientas y materiales" -> R.drawable.ic_woods_tools
        "Tutorial ilustrado" -> R.drawable.ic_woods_list
        "Cuidados y mantenimiento" -> R.drawable.ic_woods_care
        "Maderas y origen" -> R.drawable.ic_woods_origin
        "Proyecto y sistema" -> R.drawable.ic_woods_home
        else -> R.drawable.ic_woods_info
    }
}

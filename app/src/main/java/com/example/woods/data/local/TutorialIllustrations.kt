package com.example.woods.data.local

import com.example.woods.R
import com.example.woods.data.model.ConstructionSolution
import com.example.woods.data.model.TutorialIllustration
import com.example.woods.data.model.TutorialStep

internal object TutorialIllustrations {
    fun applyTo(solution: ConstructionSolution): ConstructionSolution {
        val main = projects[solution.projectId]
        val accessory = accessories[solution.accessoryTitle]
        return solution.copy(
            tutorial = if (main == null) solution.tutorial else attach(solution.tutorial, main),
            accessorySteps = if (accessory == null) solution.accessorySteps
                else attach(solution.accessorySteps, accessory)
        )
    }

    private fun attach(
        steps: List<TutorialStep>,
        illustrations: List<TutorialIllustration>
    ): List<TutorialStep> = steps.mapIndexed { index, step ->
        step.copy(illustration = illustrations.getOrNull(index))
    }

    private val projects = mapOf(
        "muro_exterior" to listOf(
            TutorialIllustration(R.drawable.tutorial_muro_exterior_1,
                "Barrera de agua alrededor de una ventana y flecha hacia una salida de drenaje."),
            TutorialIllustration(R.drawable.tutorial_muro_exterior_2,
                "Perfiles de madera con los extremos marcados para su preparación."),
            TutorialIllustration(R.drawable.tutorial_muro_exterior_3,
                "Listones separados con flechas que muestran los recorridos de aire y agua."),
            TutorialIllustration(R.drawable.tutorial_muro_exterior_4,
                "Tablas fijadas sobre los listones, con remates superior e inferior.")
        ),
        "piso_flotante" to listOf(
            TutorialIllustration(R.drawable.tutorial_piso_flotante_1,
                "Nivel sobre la base y lupa de inspección junto a una marca de humedad."),
            TutorialIllustration(R.drawable.tutorial_piso_flotante_2,
                "Manta extendida parcialmente sobre la base, con el rollo al borde."),
            TutorialIllustration(R.drawable.tutorial_piso_flotante_3,
                "Filas de tablas con juntas alternadas y una tabla lista para encajar."),
            TutorialIllustration(R.drawable.tutorial_piso_flotante_4,
                "Piso flotante con transición y guardapolvo en sus bordes.")
        ),
        "piso_macizo" to listOf(
            TutorialIllustration(R.drawable.tutorial_piso_macizo_1,
                "Base del recinto bajo un nivel, con puntos de inspección de superficie y humedad."),
            TutorialIllustration(R.drawable.tutorial_piso_macizo_2,
                "Líneas de distribución de las filas marcadas sobre la base."),
            TutorialIllustration(R.drawable.tutorial_piso_macizo_3,
                "Tablas instaladas con puntos de fijación señalados a modo de ejemplo."),
            TutorialIllustration(R.drawable.tutorial_piso_macizo_4,
                "Rodillo de acabado representado sobre las tablas instaladas.")
        ),
        "techo_cerchas" to listOf(
            TutorialIllustration(R.drawable.tutorial_techo_cerchas_1,
                "Vista esquemática de la cercha en el plano con diagonales interiores."),
            TutorialIllustration(R.drawable.tutorial_techo_cerchas_2,
                "Cerchas con diagonales interiores, apoyadas para la revisión previa."),
            TutorialIllustration(R.drawable.tutorial_techo_cerchas_3,
                "Cerchas sobre sus apoyos con elementos de unión y arriostramiento resaltados."),
            TutorialIllustration(R.drawable.tutorial_techo_cerchas_4,
                "Cubierta colocada sobre parte del conjunto, con símbolo de inspección.")
        ),
        "techo_atico" to listOf(
            TutorialIllustration(R.drawable.tutorial_techo_atico_1,
                "Vista esquemática de la cercha en el plano con espacio central para el ático."),
            TutorialIllustration(R.drawable.tutorial_techo_atico_2,
                "Cerchas con espacio central para el ático, apoyadas para la revisión previa."),
            TutorialIllustration(R.drawable.tutorial_techo_atico_3,
                "Cerchas sobre sus apoyos con elementos de unión y arriostramiento resaltados."),
            TutorialIllustration(R.drawable.tutorial_techo_atico_4,
                "Cubierta colocada sobre parte del conjunto, con símbolo de inspección.")
        ),
        "puerta_panel" to listOf(
            TutorialIllustration(R.drawable.tutorial_puerta_panel_1,
                "Plano de la hoja y el marco con puntos para bisagras y cerradura."),
            TutorialIllustration(R.drawable.tutorial_puerta_panel_2,
                "Piezas del bastidor separadas y panel central antes de ensamblar."),
            TutorialIllustration(R.drawable.tutorial_puerta_panel_3,
                "Bastidor con panel y diagonales marcadas para revisar escuadra."),
            TutorialIllustration(R.drawable.tutorial_puerta_panel_4,
                "Puerta de panel con bisagras montadas y flecha de apertura.")
        ),
        "puerta_plana" to listOf(
            TutorialIllustration(R.drawable.tutorial_puerta_plana_1,
                "Esquema de la hoja con bastidor, núcleo y caras representados por capas."),
            TutorialIllustration(R.drawable.tutorial_puerta_plana_2,
                "Bastidor con núcleo y refuerzo en el área de cerradura."),
            TutorialIllustration(R.drawable.tutorial_puerta_plana_3,
                "Conjunto de caras y núcleo con flechas que representan la presión."),
            TutorialIllustration(R.drawable.tutorial_puerta_plana_4,
                "Hoja plana montada en su marco, con herrajes y sentido de apertura.")
        ),
        "armario_abatible" to listOf(
            TutorialIllustration(R.drawable.tutorial_armario_abatible_1,
                "Dos laterales, base, techo y división cortados según el plano."),
            TutorialIllustration(R.drawable.tutorial_armario_abatible_2,
                "Cuerpo del armario con respaldo y diagonales de escuadra."),
            TutorialIllustration(R.drawable.tutorial_armario_abatible_3,
                "Puertas abatibles abiertas con los puntos de bisagra señalados."),
            TutorialIllustration(R.drawable.tutorial_armario_abatible_4,
                "Cuerpo con baldas, barra y un punto de anclaje a la pared destacado.")
        ),
        "armario_corredera" to listOf(
            TutorialIllustration(R.drawable.tutorial_armario_corredera_1,
                "Dos hojas correderas con la zona de solape señalada."),
            TutorialIllustration(R.drawable.tutorial_armario_corredera_2,
                "Cuerpo con respaldo, líneas de escuadra y nivel."),
            TutorialIllustration(R.drawable.tutorial_armario_corredera_3,
                "Hoja corredera con rieles colocados y carros marcados."),
            TutorialIllustration(R.drawable.tutorial_armario_corredera_4,
                "Recorrido de las hojas y punto de anclaje del armario destacado.")
        ),
        "cama_listones" to listOf(
            TutorialIllustration(R.drawable.tutorial_cama_listones_1,
                "Plano de la base del colchón con las posiciones de las patas señaladas."),
            TutorialIllustration(R.drawable.tutorial_cama_listones_2,
                "Bastidor de largueros y cabeceros con sus patas y diagonales de escuadra."),
            TutorialIllustration(R.drawable.tutorial_cama_listones_3,
                "Listones transversales montados sobre los apoyos laterales y central."),
            TutorialIllustration(R.drawable.tutorial_cama_listones_4,
                "Base de listones completa con un símbolo de verificación de estabilidad.")
        ),
        "cama_cajones" to listOf(
            TutorialIllustration(R.drawable.tutorial_cama_cajones_1,
                "Plano de los módulos de apoyo con los huecos para almacenar señalados."),
            TutorialIllustration(R.drawable.tutorial_cama_cajones_2,
                "Base de cama ensamblada con divisiones que sostienen el conjunto."),
            TutorialIllustration(R.drawable.tutorial_cama_cajones_3,
                "Dos cajones separados de la base con flechas que indican su recorrido."),
            TutorialIllustration(R.drawable.tutorial_cama_cajones_4,
                "Base terminada con soporte ventilado y cajones instalados.")
        ),
        "ajedrez_macizo" to listOf(
            TutorialIllustration(R.drawable.tutorial_ajedrez_macizo_1,
                "Tiras de madera clara y oscura ordenadas para encolar el panel."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_macizo_2,
                "Filas del damero con desplazamientos señalados para alternar las casillas."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_macizo_3,
                "Damero sobre su base durante la comprobación de nivel."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_macizo_4,
                "Caja abierta con espacio para el tablero y las piezas.")
        ),
        "ajedrez_plegable" to listOf(
            TutorialIllustration(R.drawable.tutorial_ajedrez_plegable_1,
                "Casillas claras y oscuras de chapa ordenadas antes del pegado."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_plegable_2,
                "Dos mitades del tablero con flechas de presión sobre el enchapado."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_plegable_3,
                "Mitades de la caja con divisiones interiores y dos bisagras visibles."),
            TutorialIllustration(R.drawable.tutorial_ajedrez_plegable_4,
                "Tablero plegable abierto con la unión central y la alineación destacadas.")
        ),
        "nido_simple" to listOf(
            TutorialIllustration(R.drawable.tutorial_nido_simple_1,
                "Plano de una cámara con la entrada y el acceso de limpieza señalados."),
            TutorialIllustration(R.drawable.tutorial_nido_simple_2,
                "Panel de la caja con perforaciones de acceso, ventilación y drenaje."),
            TutorialIllustration(R.drawable.tutorial_nido_simple_3,
                "Caja armada con techo protector y acceso para mantenimiento señalado."),
            TutorialIllustration(R.drawable.tutorial_nido_simple_4,
                "Caja nido sujeta a un soporte, con un símbolo de comprobación.")
        ),
        "nido_triple" to listOf(
            TutorialIllustration(R.drawable.tutorial_nido_triple_1,
                "Plano con tres cámaras completas y separadas."),
            TutorialIllustration(R.drawable.tutorial_nido_triple_2,
                "Tres paneles con entradas y perforaciones marcadas por separado."),
            TutorialIllustration(R.drawable.tutorial_nido_triple_3,
                "Conjunto de tres cámaras con techo y acceso de mantenimiento señalado."),
            TutorialIllustration(R.drawable.tutorial_nido_triple_4,
                "Conjunto de tres cámaras instalado sobre un soporte para su revisión.")
        ),
        "canoa_tiras" to listOf(
            TutorialIllustration(R.drawable.tutorial_canoa_tiras_1,
                "Bancada con los moldes de la canoa alineados sobre un eje."),
            TutorialIllustration(R.drawable.tutorial_canoa_tiras_2,
                "Casco de canoa con tiras incorporadas sobre los moldes."),
            TutorialIllustration(R.drawable.tutorial_canoa_tiras_3,
                "Zona del casco con el refuerzo de fibra representado como trama."),
            TutorialIllustration(R.drawable.tutorial_canoa_tiras_4,
                "Canoa terminada con bordes, asientos y elementos de flotación representados.")
        ),
        "canoa_tableros" to listOf(
            TutorialIllustration(R.drawable.tutorial_canoa_tableros_1,
                "Dos paneles del casco trazados a partir de plantillas."),
            TutorialIllustration(R.drawable.tutorial_canoa_tableros_2,
                "Paneles presentados y sujetados provisionalmente a lo largo del casco."),
            TutorialIllustration(R.drawable.tutorial_canoa_tableros_3,
                "Unión del casco resaltada con una zona de refuerzo laminado."),
            TutorialIllustration(R.drawable.tutorial_canoa_tableros_4,
                "Casco de paneles terminado con accesorios y símbolo de inspección.")
        )
    )

    private val accessories = mapOf(
        "Fabricar las 32 piezas" to listOf(
            TutorialIllustration(R.drawable.tutorial_piezas_ajedrez_1,
                "Ejemplos de patrones para dibujar las siluetas de las piezas."),
            TutorialIllustration(R.drawable.tutorial_piezas_ajedrez_2,
                "Siluetas marcadas en una tabla y una pieza recortada con base."),
            TutorialIllustration(R.drawable.tutorial_piezas_ajedrez_3,
                "Piezas claras y oscuras organizadas en dos grupos."),
            TutorialIllustration(R.drawable.tutorial_piezas_ajedrez_4,
                "Piezas de los dos bandos colocadas sobre el damero para la comprobación.")
        ),
        "Fabricar la pala de canoa" to listOf(
            TutorialIllustration(R.drawable.tutorial_pala_canoa_1,
                "Plantilla de la pala con empuñadura, pértiga y hoja sobre un eje."),
            TutorialIllustration(R.drawable.tutorial_pala_canoa_2,
                "Contorno trazado en la tabla con marcas de corte alrededor de la pala."),
            TutorialIllustration(R.drawable.tutorial_pala_canoa_3,
                "Perfil de la hoja y línea central para comprobar su simetría."),
            TutorialIllustration(R.drawable.tutorial_pala_canoa_4,
                "Pala completa con un símbolo de acabado y otro de inspección.")
        )
    )
}

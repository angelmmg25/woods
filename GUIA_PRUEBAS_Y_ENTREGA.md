# Woods: pruebas y preparación de entrega

Este documento acompaña la versión con los bloques 1 a 6. No cambia código ni configuración. Primero verificamos las pruebas; después completamos la evidencia y, como se acordó, viene el diseño visual. El envío definitivo debe incluir ese diseño y sus verificaciones finales.

## 1. Dónde ejecutar los comandos

En Android Studio, abre la ventana Terminal. Debes estar en la carpeta que contiene `gradlew.bat`, `settings.gradle.kts` y `app`.

En el ZIP original había varias carpetas Woods anidadas; la carpeta real del proyecto estaba en `Woods 1.1/Woods/Woods`. Si ya la reorganizaste, guíate por los archivos, no por el nombre de la carpeta.

## 2. Primero: pruebas unitarias

Ejecuta en la terminal de PowerShell:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Si prefieres usar los botones de Android Studio:

1. Abre `app/src/test/java/com/example/woods`.
2. Abre `SolucionRepositoryTest.kt`. Aunque el archivo tiene ese nombre, la clase se llama `SolutionRepositoryTest`.
3. Pulsa el triángulo verde junto a la clase y elige Run.
4. Repite con `ObservationValidatorTest.kt` y `ObservationLocationTest.kt`.

| Clase | Pruebas incluidas | Qué comprueba |
| --- | ---: | --- |
| SolutionRepositoryTest | 9 | Catálogo, filtros, búsqueda, separación y relaciones entre fichas |
| ObservationValidatorTest | 4 | Campos vacíos, mínimos, máximos y espacios |
| ObservationLocationTest | 3 | Coordenadas válidas, límites y datos inválidos |
| Total | 16 | Pruebas locales JUnit |

Lo esperado es que todas pasen. En una ejecución normal, Gradle termina con BUILD SUCCESSFUL. No marques resultados como aprobados si la ejecución indicó un fallo, NO-SOURCE o tareas que no llegaron a ejecutarse. Si dice UP-TO-DATE, conserva también el informe existente; para forzar una nueva ejecución cuando necesites evidencia actual puedes agregar `--rerun-tasks` al comando.

El informe suele estar en `app/build/reports/tests/testDebugUnitTest/index.html`. Puedes abrirlo desde el explorador del computador.

Si hay un error, comparte la salida desde la primera línea relevante del fallo hasta el final. No reemplaces archivos ni actualices dependencias al azar.

## 3. Después: pruebas instrumentadas en el teléfono

Estas pruebas requieren un teléfono o emulador conectado y reconocido por Android Studio. Deja un solo dispositivo de prueba para que resulte más sencillo identificar los resultados.

Ejecuta:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

También puedes abrir cada clase en `app/src/androidTest/java/com/example/woods`, usar su triángulo verde y seleccionar el teléfono.

| Clase | Pruebas incluidas | Qué comprueba |
| --- | ---: | --- |
| ObservationPersistenceTest | 3 | Guardado, reapertura, orden, separación y borrado |
| ObservationPhotoPersistenceTest | 5 | Archivo compartido, persistencia, limpieza, límites de rutas y orientación |
| ObservationLocationPersistenceTest | 2 | Persistencia de coordenadas y compatibilidad sin ubicación |
| Total | 10 | Pruebas Android |

Cada clase utiliza bases con nombres de prueba independientes. Las pruebas de fotos generan sus propios archivos y los limpian. Estas pruebas no abren la cámara ni obtienen la ubicación real del usuario.

Busca el informe `index.html` dentro de `app/build/reports/androidTests/connected/`, según la estructura de tu versión de Gradle. Revisa los resultados de cada clase y conserva una captura de la ejecución real.

## 4. Evidencia manual del flujo

Después de las pruebas automáticas, realiza este recorrido en la misma versión que entregarás:

1. Abrir una sección, una categoría, un proyecto y una ficha; volver sin pantallas vacías.
2. Buscar texto, aplicar filtros y recuperar resultados al limpiar una búsqueda sin coincidencias.
3. Abrir una tarjeta informativa y recorrer su contenido, también con el teléfono horizontal.
4. Enviar el formulario vacío, ver mensajes e íconos y corregir el campo enfocado.
5. Tomar una foto con permiso concedido y cancelar otra captura sin perder el borrador.
6. Adjuntar ubicación con permiso aproximado o preciso; probar también rechazo y ubicación del teléfono desactivada.
7. Guardar una observación con foto y ubicación, cerrar Woods y volver a la misma ficha.
8. Entrar a otra ficha para comprobar la separación de los registros.
9. Cancelar una eliminación y después confirmarla; comprobar el resultado al reabrir.
10. Revisar teclado, texto grande, desplazamiento, botones y animaciones.

Guarda evidencia real de las funciones que el equipo demostró. No uses una captura de código como sustituto de una prueba de ejecución.

## 5. Matriz de rúbrica y evidencia

| Indicador | Implementación relacionada | Evidencia a reunir |
| --- | --- | --- |
| IE 2.1.1: interfaz y navegación, 15% | Inicio, categorías, catálogo, alternativas, fichas y adaptación | Recorrido completo en teléfono y capturas legibles |
| IE 2.1.2: formularios, 15% | Título, descripción, errores e íconos por campo y foco | Capturas de errores y de un registro válido |
| IE 2.2.1: lógica desacoplada, 10% | ObservationValidator y ViewModel con estado observable | Explicación de archivos y resultados de validación |
| IE 2.2.2: animaciones, 10% | Navegación, filtros, vista previa y lista | Demostración breve en ejecución |
| IE 2.3.1: modularidad y persistencia, 15% | MVVM, repositorios, Room y archivos privados | Estructura del proyecto, cierre/reapertura y pruebas |
| IE 2.3.2: colaboración, 20% | Repositorio y planificación del equipo | Commits, issues, tareas y participación real |
| IE 2.4.1: recursos nativos, 15% | Cámara y ubicación con permisos | Uso real y manejo del rechazo |

La matriz identifica dónde está el trabajo; no certifica una calificación ni reemplaza la revisión del docente. Las pruebas automáticas son evidencia adicional y no sustituyen GitHub ni la planificación.

## 6. GitHub y planificación

Falta proporcionar el enlace al repositorio y al tablero para revisarlos.

Antes de cerrar esa evidencia, comprueba:

- Repositorio público con acceso según las instrucciones del docente.
- Código fuente actual y README en la carpeta real del proyecto.
- Historial de commits con mensajes técnicos sobre cambios reales.
- Participación verificable del equipo y tareas con responsables y estado.
- Issues o incidencias reales, con su resolución cuando corresponda.

Si aún no existe historial, empieza a registrar el trabajo real desde ahora. No inventes fechas, autores ni actividad previa para completar la evidencia.

Una planificación sencilla puede usar las columnas Pendiente, En curso, En validación y Terminado. Las tareas que todavía pueden registrar trabajo real incluyen: ejecutar las pruebas unitarias, ejecutar las instrumentadas, revisar adaptación, aplicar diseño visual, revisar el README y preparar la versión de entrega. Asigna responsables reales y adjunta los resultados que obtengan.

## 7. Datos que faltan en el README

Completar antes de entregar:

- Nombres y apellidos de los integrantes.
- Número de equipo.
- Enlace al repositorio público.
- Enlace al tablero de planificación.
- Resultados y fecha real de las pruebas finales.

No se han inventado estos datos en el README suministrado.

## 8. Preparar la versión definitiva después del diseño

1. Aplicar y revisar el diseño visual acordado.
2. Ejecutar de nuevo las comprobaciones afectadas por esos cambios y registrar los resultados de la versión final.
3. Completar el README y confirmar que la versión del repositorio coincide con la que se entregará.
4. Conservar `app/src`, configuraciones de Gradle, `gradle/` con su wrapper, `gradlew`, `gradlew.bat`, pruebas y esquemas de Room si están generados.
5. No incluir cachés `.gradle`, `.idea`, `.kotlin`, carpetas `build` ni `local.properties` en el paquete fuente. Esto se refiere a excluirlos del paquete, no a borrar tu proyecto de trabajo.
6. Verificar que el ZIP tiene una raíz clara del proyecto y no otra copia del proyecto dentro de ella.
7. Confirmar las condiciones y el plazo comunicados por el docente y hacer la entrega fuente en AVA según corresponda.
8. Completar también la activación individual exigida por la pauta, con nombre, equipo y aplicación.

La pauta advierte sobre cambios en el repositorio después de la fecha de entrega y antes de la evaluación. Por eso el envío definitivo queda para después del diseño y de la validación final, dentro del plazo autorizado por el docente.

## Registro de resultados

| Comprobación | Estado actual de esta documentación |
| --- | --- |
| 16 pruebas unitarias | Incluidas; ejecución final pendiente de registrar |
| 10 pruebas instrumentadas | Incluidas; ejecución final pendiente de registrar |
| Recorrido de los bloques | Revisado por etapas con el teléfono del equipo; registrar la versión final |
| GitHub y planificación | Enlaces y evidencia pendientes de revisar |
| Diseño visual final | Pendiente, siguiente etapa acordada |
| Envío definitivo | Pendiente del diseño y las verificaciones finales |

Este entorno no tiene el SDK Android configurado, por lo que no ha ejecutado ni aprobado las pruebas de Android del proyecto.

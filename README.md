# Woods

MVP académico de Android para explorar proyectos en madera, comparar alternativas de materiales y consultar fichas con condiciones de uso, herramientas, preparación, pasos de trabajo, cuidados y recursos técnicos.

Proyecto de Desarrollo de Aplicaciones Móviles, DSY1105, basado en el caso de búsqueda móvil de soluciones constructivas en madera de Diseña Madera / CIM UC.

## Datos del equipo

Pendiente antes de la entrega: completar nombres y apellidos de los integrantes, número de equipo, enlace al repositorio público y enlace al tablero de planificación. Estos datos no se han proporcionado para esta documentación.

## Funcionalidades

- Tres secciones: construcción y mejoras del hogar, muebles y organización, y proyectos personales.
- Catálogo académico de 18 proyectos y 54 alternativas, tres por proyecto.
- Búsqueda por texto y filtros por categoría, necesidad y sistema.
- Comparación de alternativas mediante sus tarjetas y fichas individuales.
- Información técnica en ventanas consultables sin abandonar la ficha.
- Navegación a otras alternativas del mismo proyecto y a fuentes externas.
- Formulario de observaciones con validaciones, mensajes e íconos por campo.
- Foto opcional desde la cámara y ubicación puntual opcional desde el dispositivo.
- Solicitud de permisos, manejo del rechazo y acceso a los ajustes cuando corresponde.
- Guardado y consulta local de observaciones, con fecha, foto y coordenadas si fueron adjuntadas.
- Eliminación con confirmación y separación de las observaciones por ficha.
- Transiciones de navegación, filtros, vista previa, guardado y cambios de la lista.
- Ajustes de teclado, foco y ventanas informativas para el espacio disponible.

## Alcance

Es una demostración educativa con una muestra acotada. Las fichas no sustituyen un proyecto técnico, la normativa aplicable ni el cálculo estructural. La cámara documenta una observación; no reconoce especies ni identifica maderas automáticamente. La ubicación adjunta coordenadas; no incluye un mapa ni seguimiento continuo.

El catálogo viene incorporado en la aplicación. Las observaciones se guardan en el dispositivo mediante Room; no existe backend, sincronización en la nube ni sistema de cuentas. Las fotos se guardan en el espacio privado de Woods y no se publican en la galería. Las fuentes externas requieren una aplicación capaz de abrir sus enlaces y, normalmente, conexión a internet.

## Tecnologías y arquitectura

Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, SavedStateHandle, StateFlow, corrutinas, Room y KSP. El proyecto utiliza MVVM y un contenedor manual de dependencias.

| Parte | Responsabilidad |
| --- | --- |
| `ui/screens` | Pantallas y componentes visuales |
| `ui/navigation` | Rutas, navegación y transiciones |
| `ui/theme` | Tema, colores y tipografía |
| `data/model` | Modelos de soluciones, observaciones y ubicación |
| `data/repository` | Consulta del catálogo y operaciones de observaciones |
| `data/local` | Catálogos, Room, archivos de fotos y servicio de ubicación |
| `AppContainer.kt` | Construcción y conexión de las dependencias |

Los ViewModels gestionan estado y acciones. `ObservationValidator` concentra las reglas del formulario. La interfaz muestra sus resultados y gestiona foco y teclado. Room conserva las observaciones; `SavedStateHandle` conserva el estado de pantalla y el borrador durante la restauración compatible de Android, sin sustituir el guardado permanente.

Los archivos `TreeDetailScreen.kt`, `TreeDetailViewModel.kt` y `TreeDetailUiState.kt` mantienen sus nombres históricos, aunque sus declaraciones actuales corresponden al detalle de soluciones (`SolutionDetail...`).

## Ejecutar el proyecto

1. Abrir en Android Studio la carpeta que contiene `settings.gradle.kts`, `app`, `gradlew.bat` y `gradle/`.
2. Esperar la sincronización de Gradle y disponer del SDK requerido por el proyecto (compilación Android 36, minor API 1). Mantener el JDK y el SDK con los que el equipo ya compila correctamente.
3. Conectar un teléfono Android con depuración USB y autorizar el computador, o iniciar un emulador. La versión mínima declarada es Android 7.0, API 24.
4. Seleccionar la configuración `app`, elegir el dispositivo y pulsar Run.
5. Abrir una sección, elegir un proyecto y una alternativa para consultar su ficha.

No se necesita iniciar sesión ni configurar credenciales o claves de servicios externos.

## Permisos y recursos nativos

La aplicación solicita `CAMERA` al tomar una foto y `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` al solicitar una ubicación. Se admite ubicación aproximada. La captura utiliza la aplicación de cámara mediante Activity Result y un `FileProvider` privado con acceso temporal al archivo de destino.

La ubicación se obtiene de forma puntual mediante los proveedores del dispositivo y se cancela al detener la pantalla o al solicitarlo el usuario. No se declara ubicación en segundo plano. Rechazar los permisos permite continuar guardando solo texto.

## Pruebas

El código incluye 16 pruebas unitarias en `app/src/test` y 10 pruebas instrumentadas en `app/src/androidTest`. Este conteo describe las pruebas incluidas; no afirma que se hayan ejecutado o aprobado.

Desde PowerShell, en la carpeta que contiene `gradlew.bat`:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Con un teléfono o emulador conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Las pruebas instrumentadas usan bases temporales propias y fotos de prueba. No consultan ubicación real ni abren automáticamente la cámara. Los permisos, el teclado, la navegación, las animaciones y los recursos nativos deben comprobarse también mediante pruebas manuales.

Ver `GUIA_PRUEBAS_Y_ENTREGA.md` para instrucciones detalladas, resultados y evidencia pendiente.

## Estado de verificación

La ejecución manual de los bloques de funcionalidad se ha ido revisando durante el desarrollo con el teléfono del equipo. La compilación y los resultados de las pruebas automáticas de la versión final están pendientes de registrar desde Android Studio. El entorno de preparación de esta documentación no dispone del SDK Android configurado.

La evidencia de GitHub y de planificación debe completarse con los enlaces y la actividad real del equipo. El envío definitivo se prepara después de incorporar y validar el diseño visual final.

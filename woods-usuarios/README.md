# Usuarios de Woods

El servicio usa Java 21, Spring Boot y H2. Desde esta carpeta ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

El servicio escucha en `http://127.0.0.1:8087/` y crea `data/woods-usuarios.mv.db` si se inicia con la configuración predeterminada y una base nueva. El emulador usa `http://10.0.2.2:8087/`.

## Conservar las cuentas existentes

Detén el servicio anterior y guarda una copia de su base antes de iniciar esta versión. Si vas a extraer Woods en otra carpeta, usa la base anterior con `WOODS_DB_URL` en la terminal donde ejecutarás Maven. Escribe la ruta real y omite la extensión `.mv.db`.

```powershell
$env:WOODS_DB_URL = 'jdbc:h2:file:C:/ruta/al/Woods-anterior/woods-usuarios/data/woods-usuarios'
.\mvnw.cmd spring-boot:run
```

Si ya tienes `WOODS_DB_URL` configurada, usa ese mismo valor. El arranque agrega los campos de ciudad y foto a la base existente. Las cuentas anteriores entran con su correo y contraseña de siempre y completan país y ciudad al iniciar sesión por primera vez con esta versión. La base de trabajo anterior se conserva en tu equipo.

## Probar en el Huawei por USB

Con el servicio en marcha, habilita depuración USB, conecta el Huawei y acepta la autorización de depuración. Ejecuta `adb reverse tcp:8087 tcp:8087`. Desde la raíz de Woods instala la variante debug:

```powershell
.\gradlew.bat :app:installDebug "-PwoodsDebugUrl=http://127.0.0.1:8087/"
```

La búsqueda de ciudades y el pronóstico requieren internet en el teléfono. Haz estas pruebas con el permiso de ubicación de Woods denegado al principio:

1. Crea una cuenta con país y ciudad. Elige una imagen desde el selector de Android. Cierra sesión y vuelve a entrar con correo y contraseña para comprobar que se guardaron la foto y los datos.
2. Entra con una cuenta de la base anterior. Completa el lugar, cierra sesión y entra de nuevo. Woods debe abrir directamente el inicio.
3. Abre **Mi perfil**, cambia el nombre, la foto y el lugar. Prueba **Springfield** en **Estados Unidos** para comprobar que puedes distinguir candidatos por región. Guarda la opción elegida.
4. Abre **Construcción y mejoras del hogar**. Consulta el pronóstico, verifica que la tarjeta indica el lugar guardado y prueba **Ocultar pronóstico** y **Mostrar pronóstico**. Cambia a otra ciudad desde el perfil y consulta nuevamente.
5. Desde **Cambiar contraseña**, prueba una confirmación distinta, una contraseña actual incorrecta y un cambio válido. Cierra sesión y comprueba que puedes entrar con la nueva contraseña.
6. Abre una ficha y entra al formulario de observación. El permiso debe aparecer al pulsar **Adjuntar ubicación actual**. Deniega el permiso y comprueba que todavía puedes guardar la observación.

Ejecuta `.\mvnw.cmd test` desde esta carpeta para la suite HTTP y `.\gradlew.bat :app:testDebugUnitTest` desde la raíz para las pruebas unitarias Android.

## Configuración de entrega

La variante release toma la dirección del servicio desde la propiedad Gradle `woodsReleaseUrl` y requiere una URL base HTTPS alcanzable desde el Huawei. La dirección USB de debug sirve para las pruebas locales. La comprobación de la variante de entrega depende de que esté disponible la URL HTTPS del servicio.

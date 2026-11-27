package cl.woods.usuarios;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:usuarios-test;DB_CLOSE_DELAY=-1")
class UsuariosApiTest {
    @LocalServerPort int port;
    @Autowired ObjectMapper json;
    @Autowired JdbcClient db;
    private final HttpClient client = HttpClient.newHttpClient();

    private static final Map<String, Object> VALDIVIA = Map.of("id", 3868626, "ciudad", "Valdivia",
            "pais", "Chile", "codigoPais", "CL", "region", "Los Ríos", "latitud", -39.81, "longitud", -73.25);

    @Test
    void registroLoginActualizacionYRevocacion() throws Exception {
        String correo = "demo@example.com";
        String clave = "clave-de-prueba";
        var registro = Map.of("nombre", "Ángel", "correo", correo, "contrasena", clave, "lugar", VALDIVIA);
        var alta = enviar("POST", "/api/auth/registro", registro, null);
        assertThat(alta.statusCode()).isEqualTo(201);
        assertThat(alta.headers().firstValue("Cache-Control")).contains("no-store");
        assertThat(enviar("POST", "/api/auth/registro", registro, null).statusCode()).isEqualTo(409);
        assertThat(enviar("POST", "/api/auth/login", Map.of("correo", correo, "contrasena", "incorrecta"), null)
                .statusCode()).isEqualTo(401);
        var login = enviar("POST", "/api/auth/login", Map.of("correo", correo.toUpperCase(java.util.Locale.ROOT),
                "contrasena", clave), null);
        assertThat(login.statusCode()).isEqualTo(200);
        String token = json.readTree(login.body()).path("token").asText();
        assertThat(token).isNotBlank();
        assertThat(db.sql("SELECT secreto FROM usuarios WHERE correo = ?").param(correo).query(String.class).single()).isNotEqualTo(clave);
        assertThat(db.sql("SELECT COUNT(*) FROM sesiones WHERE huella = ?").param(token)
                .query(Integer.class).single()).isZero();
        assertThat(enviar("GET", "/api/usuarios/me", null, null).statusCode()).isEqualTo(401);

        var actualizado = enviar("PATCH", "/api/usuarios/me", Map.of("nombre", "Ángel M."), token);
        assertThat(actualizado.statusCode()).isEqualTo(200);
        var perfil = enviar("GET", "/api/usuarios/me", null, token);
        assertThat(perfil.statusCode()).isEqualTo(200);
        JsonNode datos = json.readTree(perfil.body());
        assertThat(datos.path("nombre").asText()).isEqualTo("Ángel M.");
        assertThat(datos.path("correo").asText()).isEqualTo(correo);
        assertThat(datos.path("lugar").path("ciudad").asText()).isEqualTo("Valdivia");
        assertThat(datos.has("secreto")).isFalse();

        assertThat(enviar("POST", "/api/auth/logout", null, token).statusCode()).isEqualTo(204);
        assertThat(enviar("GET", "/api/usuarios/me", null, token).statusCode()).isEqualTo(401);
        db.sql("UPDATE sesiones SET vence = 0 WHERE usuario_id = ?").param(UUID.fromString(datos.path("id").asText())).update();
        String tokenExpirado = json.readTree(alta.body()).path("token").asText();
        assertThat(enviar("GET", "/api/usuarios/me", null, tokenExpirado).statusCode()).isEqualTo(401);
    }

    @Test
    void completaCuentaAnteriorYConservaElLugarYLaFotoAlEntrarDeNuevo() throws Exception {
        String correo = "anterior@example.com";
        String clave = "clave-anterior";
        UUID id = UUID.randomUUID();
        db.sql("INSERT INTO usuarios(id, nombre, correo, secreto) VALUES (?, ?, ?, ?)")
                .params(id, "Cuenta anterior", correo, Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8().encode(clave))
                .update();

        JsonNode sesion = login(correo, clave);
        assertThat(sesion.path("perfil").path("lugar").isNull()).isTrue();
        String token = sesion.path("token").asText();
        var salida = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(12, 12, BufferedImage.TYPE_INT_RGB), "jpg", salida);
        String foto = Base64.getEncoder().encodeToString(salida.toByteArray());
        var respuesta = enviar("PATCH", "/api/usuarios/me",
                Map.of("nombre", "Nombre nuevo", "lugar", VALDIVIA, "foto", foto), token);
        assertThat(respuesta.statusCode()).isEqualTo(200);

        var cambioInvalido = enviar("PATCH", "/api/usuarios/me",
                Map.of("nombre", "Nombre inválido", "foto", "archivo-invalido"), token);
        assertThat(cambioInvalido.statusCode()).isEqualTo(400);
        var cambioCiudad = enviar("PATCH", "/api/usuarios/me", Map.of("nombre", "Nombre nuevo",
                "lugar", Map.of("id", 3869657, "ciudad", "Temuco", "pais", "Chile", "codigoPais", "CL",
                        "region", "La Araucanía", "latitud", -38.74, "longitud", -72.60)), token);
        assertThat(cambioCiudad.statusCode()).isEqualTo(200);

        JsonNode perfil = login(correo, clave).path("perfil");
        assertThat(perfil.path("id").asText()).isEqualTo(id.toString());
        assertThat(perfil.path("nombre").asText()).isEqualTo("Nombre nuevo");
        assertThat(perfil.path("lugar").path("ciudad").asText()).isEqualTo("Temuco");
        assertThat(perfil.path("foto").asText()).isEqualTo(foto);
    }

    @Test
    void exigeLugarEnElRegistroYValidaSusCoordenadas() throws Exception {
        var registro = new java.util.HashMap<String, Object>(Map.of("nombre", "Demo", "correo",
                "sin-lugar@example.com", "contrasena", "clave larga"));
        assertThat(enviar("POST", "/api/auth/registro", registro, null).statusCode()).isEqualTo(400);
        var lugarInvalido = new java.util.HashMap<>(VALDIVIA);
        lugarInvalido.put("latitud", 200);
        registro.put("lugar", lugarInvalido);
        assertThat(enviar("POST", "/api/auth/registro", registro, null).statusCode()).isEqualTo(400);
    }

    @Test
    void cambiaContrasenaConConfirmacionYRevocaLasOtrasSesiones() throws Exception {
        String correo = "cambio@example.com";
        String actual = "clave anterior";
        String nueva = " clave nueva ";
        var alta = enviar("POST", "/api/auth/registro",
                Map.of("nombre", "Demo", "correo", correo, "contrasena", actual, "lugar", VALDIVIA), null);
        assertThat(alta.statusCode()).isEqualTo(201);
        String tokenOtro = json.readTree(alta.body()).path("token").asText();
        String token = login(correo, actual).path("token").asText();
        String ruta = "/api/usuarios/me/contrasena";

        assertThat(enviar("PATCH", ruta, Map.of("actual", "incorrecta", "nueva", nueva, "confirmacion", nueva), token)
                .statusCode()).isEqualTo(403);
        assertThat(enviar("PATCH", ruta, Map.of("actual", actual, "nueva", nueva, "confirmacion", "otra clave"), token)
                .statusCode()).isEqualTo(400);
        var cambio = Map.of("actual", actual, "nueva", nueva, "confirmacion", nueva);
        assertThat(enviar("PATCH", ruta, cambio, null).statusCode()).isEqualTo(401);
        assertThat(enviar("PATCH", ruta, cambio, token).statusCode()).isEqualTo(204);
        assertThat(enviar("GET", "/api/usuarios/me", null, token).statusCode()).isEqualTo(200);
        assertThat(enviar("GET", "/api/usuarios/me", null, tokenOtro).statusCode()).isEqualTo(401);
        assertThat(enviar("POST", "/api/auth/login", Map.of("correo", correo, "contrasena", actual), null)
                .statusCode()).isEqualTo(401);
        assertThat(login(correo, nueva).path("perfil").path("correo").asText()).isEqualTo(correo);
    }

    @Test
    void esquemaMigraUnaCopiaDeLaBaseAnteriorYConservaSusCredenciales(@TempDir Path carpeta) throws Exception {
        Path archivoOriginal = carpeta.resolve("original.mv.db");
        var origen = new DriverManagerDataSource("jdbc:h2:file:" + carpeta.resolve("original"), "sa", "");
        var anterior = JdbcClient.create(origen);
        anterior.sql("""
            CREATE TABLE usuarios (
                id UUID PRIMARY KEY,
                nombre VARCHAR(80) NOT NULL,
                correo VARCHAR(254) NOT NULL UNIQUE,
                secreto VARCHAR(255) NOT NULL
            )
            """).update();
        String correo = "migracion@example.com";
        String clave = " clave anterior ";
        UUID id = UUID.randomUUID();
        String secreto = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8().encode(clave);
        anterior.sql("INSERT INTO usuarios VALUES (?, ?, ?, ?)")
                .params(id, "Anterior", correo, secreto).update();
        byte[] original = Files.readAllBytes(archivoOriginal);
        Files.copy(archivoOriginal, carpeta.resolve("copia.mv.db"));
        var copia = new DriverManagerDataSource(
                "jdbc:h2:file:" + carpeta.resolve("copia") + ";IFEXISTS=TRUE", "sa", "");
        var migrado = JdbcClient.create(copia);

        var esquema = new ResourceDatabasePopulator(new ClassPathResource("schema.sql"));
        esquema.execute(copia);
        esquema.execute(copia);
        var servicio = new UsuariosService(migrado, json);
        var credenciales = new UsuariosController.Login(correo, clave);
        var sesion = servicio.iniciarSesion(credenciales);
        assertThat(sesion.perfil().id()).isEqualTo(id);
        assertThat(sesion.perfil().correo()).isEqualTo(correo);
        assertThat(sesion.perfil().lugar()).isNull();
        assertThat(sesion.perfil().foto()).isNull();
        assertThatThrownBy(() -> servicio.iniciarSesion(new UsuariosController.Login(correo, clave.strip())))
                .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);

        var lugar = new UsuariosController.Lugar(3868626, "Valdivia", "Chile", "CL", "Los Ríos", -39.81, -73.25);
        servicio.actualizar("Bearer " + sesion.token(), new UsuariosController.Actualizacion("Anterior", lugar, null));
        esquema.execute(copia);
        var perfil = servicio.iniciarSesion(credenciales).perfil();
        assertThat(perfil.id()).isEqualTo(id);
        assertThat(perfil.correo()).isEqualTo(correo);
        assertThat(perfil.lugar()).isEqualTo(lugar);
        assertThat(migrado.sql("SELECT secreto FROM usuarios WHERE id = ?").param(id)
                .query(String.class).single()).isEqualTo(secreto);
        assertThat(Files.readAllBytes(archivoOriginal)).isEqualTo(original);
    }

    private JsonNode login(String correo, String clave) throws Exception {
        var respuesta = enviar("POST", "/api/auth/login", Map.of("correo", correo, "contrasena", clave), null);
        assertThat(respuesta.statusCode()).isEqualTo(200);
        return json.readTree(respuesta.body());
    }

    private HttpResponse<String> enviar(String metodo, String ruta, Map<String, ?> datos, String token)
            throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + ruta));
        if (token != null) request.header("Authorization", "Bearer " + token);
        if (datos != null) request.header("Content-Type", "application/json");
        var body = datos == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(datos));
        return client.send(request.method(metodo, body).build(), HttpResponse.BodyHandlers.ofString());
    }
}

package cl.woods.usuarios;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import static cl.woods.usuarios.UsuariosController.*;

@Service
class UsuariosService {
    private static final Duration DURACION_SESION = Duration.ofHours(8);
    private static final Pattern AUTORIZACION = Pattern.compile("(?i)Bearer ([A-Za-z0-9_-]{43})");
    private final JdbcClient db;
    private final ObjectMapper json;
    private final SecureRandom aleatorio = new SecureRandom();
    private final Pbkdf2PasswordEncoder encoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String secretoPrueba = encoder.encode(UUID.randomUUID().toString());

    UsuariosService(JdbcClient db, ObjectMapper json) {
        this.db = db;
        this.json = json;
    }

    @Transactional
    public Sesion registrar(Registro registro) {
        validarFoto(registro.foto());
        var perfil = new Perfil(UUID.randomUUID(), registro.nombre().strip(), correoNormalizado(registro.correo()),
            registro.lugar(), registro.foto());
        try {
            db.sql("INSERT INTO usuarios(id, nombre, correo, secreto, lugar, foto) VALUES (?, ?, ?, ?, ?, ?)")
                .params(perfil.id(), perfil.nombre(), perfil.correo(), encoder.encode(registro.contrasena()),
                    guardarLugar(perfil.lugar()), perfil.foto()).update();
        } catch (DuplicateKeyException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return abrirSesion(perfil);
    }

    @Transactional
    public Sesion iniciarSesion(Login login) {
        var cuenta = db.sql("SELECT id, nombre, correo, secreto, lugar, foto FROM usuarios WHERE correo = ? FOR UPDATE")
            .param(correoNormalizado(login.correo()))
            .query((row, index) -> new Cuenta(perfil(row), row.getString("secreto")))
            .optional().orElse(null);
        boolean coincide = encoder.matches(login.contrasena(), cuenta == null ? secretoPrueba : cuenta.secreto());
        if (cuenta == null || !coincide) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return abrirSesion(cuenta.perfil());
    }

    public Perfil perfil(String autorizacion) {
        return db.sql("""
            SELECT u.id, u.nombre, u.correo, u.lugar, u.foto FROM usuarios u
            JOIN sesiones s ON s.usuario_id = u.id
            WHERE s.huella = ? AND s.vence > ?
            """).params(huellaAutorizada(autorizacion), Instant.now().getEpochSecond())
            .query((row, index) -> perfil(row)).optional()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @Transactional
    public Perfil actualizar(String autorizacion, Actualizacion datos) {
        var perfil = perfil(autorizacion);
        validarFoto(datos.foto());
        db.sql("""
            UPDATE usuarios SET nombre = ?, lugar = COALESCE(?, lugar), foto = COALESCE(?, foto)
            WHERE id = ?
            """).params(datos.nombre().strip(), guardarLugar(datos.lugar()), datos.foto(), perfil.id()).update();
        return perfil(autorizacion);
    }

    @Transactional
    public void cambiarContrasena(String autorizacion, CambioContrasena datos) {
        var perfil = perfil(autorizacion);
        String huella = huellaAutorizada(autorizacion);
        String secreto = db.sql("SELECT secreto FROM usuarios WHERE id = ? FOR UPDATE")
            .param(perfil.id()).query(String.class).single();
        perfil(autorizacion);
        if (!encoder.matches(datos.actual(), secreto)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!datos.nueva().equals(datos.confirmacion()) || datos.nueva().equals(datos.actual())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        db.sql("UPDATE usuarios SET secreto = ? WHERE id = ?")
            .params(encoder.encode(datos.nueva()), perfil.id()).update();
        db.sql("DELETE FROM sesiones WHERE usuario_id = ? AND huella <> ?")
            .params(perfil.id(), huella).update();
    }

    private static void validarFoto(String foto) {
        if (foto == null) return;
        try {
            byte[] bytes = Base64.getDecoder().decode(foto);
            try (var stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes))) {
                var formatos = ImageIO.getImageReaders(stream);
                if (formatos.hasNext()) {
                    var lector = formatos.next();
                    try {
                        lector.setInput(stream);
                        if ("JPEG".equals(lector.getFormatName()) && lector.getWidth(0) <= 1024
                            && lector.getHeight(0) <= 1024 && lector.read(0) != null) return;
                    } finally {
                        lector.dispose();
                    }
                }
            }
        } catch (IllegalArgumentException | IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    private String guardarLugar(Lugar lugar) {
        if (lugar == null) return null;
        try {
            return json.writeValueAsString(lugar);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("No se pudo guardar el lugar", exception);
        }
    }

    public void cerrarSesion(String autorizacion) {
        db.sql("DELETE FROM sesiones WHERE huella = ?").param(huellaAutorizada(autorizacion)).update();
    }

    private Sesion abrirSesion(Perfil perfil) {
        var ahora = Instant.now();
        var bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        db.sql("DELETE FROM sesiones WHERE vence <= ?").param(ahora.getEpochSecond()).update();
        db.sql("INSERT INTO sesiones(huella, usuario_id, vence) VALUES (?, ?, ?)")
            .params(huella(token), perfil.id(), ahora.plus(DURACION_SESION).getEpochSecond()).update();
        return new Sesion(token, perfil);
    }

    private static String huellaAutorizada(String autorizacion) {
        var patron = AUTORIZACION.matcher(autorizacion == null ? "" : autorizacion);
        if (!patron.matches()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return huella(patron.group(1));
    }

    private static String huella(String token) {
        try {
            var algoritmo = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(algoritmo.digest(token.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 debe estar disponible en Java", exception);
        }
    }

    private static String correoNormalizado(String correo) {
        return correo.strip().toLowerCase(Locale.ROOT);
    }

    private Perfil perfil(java.sql.ResultSet row) throws java.sql.SQLException {
        String lugar = row.getString("lugar");
        try {
            return new Perfil(row.getObject("id", UUID.class), row.getString("nombre"), row.getString("correo"),
                lugar == null ? null : json.readValue(lugar, Lugar.class), row.getString("foto"));
        } catch (JsonProcessingException exception) {
            throw new java.sql.SQLException("No se pudo leer el lugar", exception);
        }
    }

    private record Cuenta(Perfil perfil, String secreto) {}
}

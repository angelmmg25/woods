package cl.woods.usuarios;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
class UsuariosController {
    private final UsuariosService service;

    UsuariosController(UsuariosService service) {
        this.service = service;
    }

    @ModelAttribute
    void evitarCache(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void datosInvalidos() {
        // Evita registrar los valores rechazados, que pueden incluir contraseñas o una foto.
    }

    @PostMapping("/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    Sesion registrar(@Valid @RequestBody Registro datos) {
        return service.registrar(datos);
    }

    @PostMapping("/auth/login")
    Sesion iniciarSesion(@Valid @RequestBody Login datos) {
        return service.iniciarSesion(datos);
    }

    @GetMapping("/usuarios/me")
    Perfil perfil(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorizacion) {
        return service.perfil(autorizacion);
    }

    @PatchMapping("/usuarios/me")
    Perfil actualizar(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorizacion,
                       @Valid @RequestBody Actualizacion datos) {
        return service.actualizar(autorizacion, datos);
    }

    @PatchMapping("/usuarios/me/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cambiarContrasena(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorizacion,
                           @Valid @RequestBody CambioContrasena datos) {
        service.cambiarContrasena(autorizacion, datos);
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cerrarSesion(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String autorizacion) {
        service.cerrarSesion(autorizacion);
    }

    record Lugar(@Positive long id,
                 @NotBlank @Size(max = 120) String ciudad,
                 @NotBlank @Size(max = 120) String pais,
                 @NotBlank @Pattern(regexp = "[A-Z]{2}") String codigoPais,
                 @Size(max = 400) String region,
                 @NotNull @DecimalMin("-90") @DecimalMax("90") Double latitud,
                 @NotNull @DecimalMin("-180") @DecimalMax("180") Double longitud) {}

    record Perfil(UUID id, String nombre, String correo, Lugar lugar, String foto) {}
    record Sesion(String token, Perfil perfil) {}
    record Registro(@NotBlank @Size(max = 80) String nombre,
                    @NotBlank @Email @Size(max = 254) String correo,
                    @NotBlank @Size(min = 8, max = 128) String contrasena,
                    @NotNull @Valid Lugar lugar,
                    @Size(max = 350_000) String foto) {}
    record Login(@NotBlank @Email @Size(max = 254) String correo,
                 @NotBlank @Size(max = 128) String contrasena) {}
    record Actualizacion(@NotBlank @Size(max = 80) String nombre,
                         @Valid Lugar lugar,
                         @Size(max = 350_000) String foto) {}
    record CambioContrasena(@NotBlank @Size(max = 128) String actual,
                            @NotBlank @Size(min = 8, max = 128) String nueva,
                            @NotBlank @Size(max = 128) String confirmacion) {}
}

package cl.frutis.agroalerta.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Objetos JSON que entran y salen de la API. Nunca exponen el hash de la contraseña. */
public final class UsuarioDtos {

    private UsuarioDtos() {}

    /** Usuario tal como lo ve la app. */
    public record UsuarioResponse(Long id, String email, String nombre, String cargo,
                                  String turno, Rol rol, boolean activo) {
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getEmail(), u.getNombre(), u.getCargo(),
                    u.getTurno(), u.getRol(), u.isActivo());
        }
    }

    /** Respuesta de login y registro: token de sesión + datos del usuario. */
    public record SesionResponse(String token, UsuarioResponse usuario) {}

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio.") @Size(max = 100) String nombre,
            @NotBlank(message = "El correo es obligatorio.") @Email(message = "Ingresa un correo válido.") @Size(max = 120) String email,
            @NotBlank(message = "La contraseña es obligatoria.")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.") String password,
            @NotBlank(message = "El cargo es obligatorio.") @Size(max = 100) String cargo,
            @Size(max = 60) String turno,
            Rol rol) {}

    public record LoginRequest(
            @NotBlank(message = "Ingresa tu correo y contraseña.") String email,
            @NotBlank(message = "Ingresa tu correo y contraseña.") String password) {}

    public record PerfilRequest(
            @NotBlank(message = "El nombre es obligatorio.") @Size(max = 100) String nombre,
            @NotBlank(message = "El cargo es obligatorio.") @Size(max = 100) String cargo,
            @NotBlank(message = "El turno es obligatorio.") @Size(max = 60) String turno) {}

    public record CambioPasswordRequest(
            @NotBlank(message = "Ingresa tu contraseña actual.") String actual,
            @NotBlank @Size(min = 8, max = 72, message = "La nueva contraseña debe tener entre 8 y 72 caracteres.") String nueva) {}

    public record CambioRolRequest(@NotNull(message = "Indica el rol.") Rol rol) {}

    public record CambioEstadoRequest(@NotNull(message = "Indica si la cuenta queda activa.") Boolean activo) {}
}

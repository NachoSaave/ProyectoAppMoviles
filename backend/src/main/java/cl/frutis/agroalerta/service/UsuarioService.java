package cl.frutis.agroalerta.service;

import cl.frutis.agroalerta.comun.ApiException;
import cl.frutis.agroalerta.repository.UsuarioRepository;
import cl.frutis.agroalerta.usuario.Rol;
import cl.frutis.agroalerta.usuario.Usuario;
import cl.frutis.agroalerta.usuario.UsuarioDtos;
import cl.frutis.agroalerta.usuario.UsuarioDtos.CambioPasswordRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.LoginRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.PerfilRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.RegistroRequest;
import cl.frutis.agroalerta.usuario.UsuarioDtos.SesionResponse;
import cl.frutis.agroalerta.usuario.UsuarioDtos.UsuarioResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private static final String CREDENCIALES_INVALIDAS = "Correo o contraseña incorrectos.";

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final SesionService sesiones;

    /** Hash de una clave cualquiera, para que el login tarde lo mismo exista o no el correo. */
    private final String hashFicticio;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder encoder, SesionService sesiones) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.sesiones = sesiones;
        this.hashFicticio = encoder.encode("clave-ficticia-agroalerta");
    }

    // ---------- Registro e inicio de sesión ----------

    @Transactional
    public SesionResponse registrar(RegistroRequest req) {
        exigirLargoBcrypt(req.password());
        String email = normalizarEmail(req.email());
        if (usuarios.existsByEmailIgnoreCase(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        }
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setNombre(req.nombre().trim());
        u.setCargo(req.cargo().trim());
        u.setTurno(req.turno() == null || req.turno().isBlank() ? "Sin turno asignado" : req.turno().trim());
        u.setRol(req.rol() == null ? Rol.TECNICO : req.rol());
        try {
            u = usuarios.saveAndFlush(u);
        } catch (DataIntegrityViolationException e) {
            // Dos registros simultáneos con el mismo correo: lo ataja el índice UNIQUE.
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        }
        return new SesionResponse(sesiones.crear(u), UsuarioResponse.de(u));
    }

    @Transactional
    public SesionResponse login(LoginRequest req) {
        if (!cabeEnBcrypt(req.password())) throw new ApiException(HttpStatus.UNAUTHORIZED, CREDENCIALES_INVALIDAS);
        Usuario u = usuarios.findByEmailIgnoreCase(normalizarEmail(req.email())).orElse(null);
        String hash = u != null ? u.getPasswordHash() : hashFicticio;
        boolean claveOk = encoder.matches(req.password(), hash);
        if (u == null || !claveOk || !u.isActivo()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, CREDENCIALES_INVALIDAS);
        }
        return new SesionResponse(sesiones.crear(u), UsuarioResponse.de(u));
    }

    // ---------- Cuenta propia ----------

    @Transactional
    public UsuarioResponse actualizarPerfil(Usuario actual, PerfilRequest req) {
        Usuario u = cargar(actual.getId());
        u.setNombre(req.nombre().trim());
        u.setCargo(req.cargo().trim());
        u.setTurno(req.turno().trim());
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public void cambiarPassword(Usuario actual, String tokenActual, CambioPasswordRequest req) {
        exigirLargoBcrypt(req.nueva());
        Usuario u = cargar(actual.getId());
        if (!cabeEnBcrypt(req.actual()) || !encoder.matches(req.actual(), u.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña actual no es correcta.");
        }
        u.setPasswordHash(encoder.encode(req.nueva()));
        usuarios.save(u);
        sesiones.cerrarOtras(u, tokenActual); // los demás dispositivos deben volver a ingresar
    }

    // ---------- Administración (Supervisor / Gerente) ----------

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Usuario solicitante) {
        exigirRol(solicitante, Rol.SUPERVISOR, Rol.GERENTE);
        return usuarios.findAllByOrderByNombreAsc().stream().map(UsuarioResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Usuario solicitante, Long id) {
        if (!solicitante.getId().equals(id)) exigirRol(solicitante, Rol.SUPERVISOR, Rol.GERENTE);
        return UsuarioResponse.de(cargar(id));
    }

    @Transactional
    public UsuarioResponse cambiarRol(Usuario solicitante, Long id, Rol nuevoRol) {
        exigirRol(solicitante, Rol.SUPERVISOR, Rol.GERENTE);
        if (solicitante.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes cambiar tu propio rol.");
        }
        Usuario u = cargar(id);
        u.setRol(nuevoRol);
        return UsuarioResponse.de(usuarios.save(u));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Usuario solicitante, Long id, boolean activo) {
        exigirRol(solicitante, Rol.SUPERVISOR, Rol.GERENTE);
        if (solicitante.getId().equals(id)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes desactivar tu propia cuenta.");
        }
        Usuario u = cargar(id);
        u.setActivo(activo);
        u = usuarios.save(u);
        if (!activo) sesiones.cerrarTodas(u);
        return UsuarioResponse.de(u);
    }

    // ---------- Apoyo ----------

    private Usuario cargar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado."));
    }

    private static void exigirRol(Usuario u, Rol... permitidos) {
        for (Rol r : permitidos) if (u.getRol() == r) return;
        throw ApiException.prohibido();
    }

    /** BCrypt solo usa los primeros 72 bytes; las claves más largas se rechazan en vez de truncarse. */
    private static boolean cabeEnBcrypt(String clave) {
        return clave.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private static void exigirLargoBcrypt(String clave) {
        if (!cabeEnBcrypt(clave)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La contraseña es demasiado larga (máximo 72 bytes).");
        }
    }

    static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}

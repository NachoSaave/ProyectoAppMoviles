package cl.frutis.agroalerta.service;

import cl.frutis.agroalerta.comun.ApiException;
import cl.frutis.agroalerta.repository.SesionRepository;
import cl.frutis.agroalerta.sesion.Sesion;
import cl.frutis.agroalerta.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

/** Emite, valida y revoca los tokens de sesión que la app envía en "Authorization: Bearer ...". */
@Service
public class SesionService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SesionRepository sesiones;
    private final Duration duracion;

    public SesionService(SesionRepository sesiones, @Value("${agroalerta.sesion.dias:30}") long dias) {
        this.sesiones = sesiones;
        this.duracion = Duration.ofDays(dias);
    }

    /** Crea una sesión nueva y devuelve el token en claro (solo esta vez; en la base queda su hash). */
    @Transactional
    public String crear(Usuario usuario) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant ahora = Instant.now();
        sesiones.save(new Sesion(hash(token), usuario, ahora, ahora.plus(duracion)));
        return token;
    }

    /** Devuelve el usuario dueño del token o lanza 401 si no existe, expiró o la cuenta está desactivada. */
    @Transactional(readOnly = true)
    public Usuario validar(String token) {
        if (token == null || token.isBlank()) throw ApiException.noAutorizado();
        Sesion sesion = sesiones.findById(hash(token)).orElseThrow(ApiException::noAutorizado);
        if (sesion.getExpiraEn().isBefore(Instant.now()) || !sesion.getUsuario().isActivo()) {
            throw ApiException.noAutorizado();
        }
        return sesion.getUsuario();
    }

    @Transactional
    public void cerrar(String token) {
        if (token != null && !token.isBlank()) sesiones.deleteById(hash(token));
    }

    /** Cierra las sesiones de otros dispositivos (p. ej. tras cambiar la contraseña). */
    @Transactional
    public void cerrarOtras(Usuario usuario, String tokenActual) {
        sesiones.borrarOtrasDeUsuario(usuario, hash(tokenActual));
    }

    @Transactional
    public void cerrarTodas(Usuario usuario) {
        sesiones.borrarDeUsuario(usuario);
    }

    /** Limpieza diaria de sesiones vencidas. */
    @Scheduled(cron = "0 15 3 * * *")
    @Transactional
    public void limpiarExpiradas() {
        sesiones.borrarExpiradas(Instant.now());
    }

    static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

package cl.frutis.agroalerta.config;

import cl.frutis.agroalerta.repository.UsuarioRepository;
import cl.frutis.agroalerta.usuario.Rol;
import cl.frutis.agroalerta.usuario.Usuario;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Crea las mismas cuentas de demostración que usa la app, si aún no existen. */
@Component
@org.springframework.core.annotation.Order(1)
@ConditionalOnProperty(name = "agroalerta.demo.crear-usuarios", havingValue = "true", matchIfMissing = true)
public class UsuariosDemo implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(UsuariosDemo.class);

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public UsuariosDemo(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        crear("operaciones@frutis.cl", "Frutis.2026!", "Camila Rojas", "Jefa de operaciones", "Turno mañana", Rol.SUPERVISOR);
        crear("tecnico@frutis.cl", "Tecnico.2026!", "Diego Soto", "Técnico de campo", "Turno tarde", Rol.TECNICO);
        crear("gerente@frutis.cl", "Gerente.2026!", "Roberto Méndez", "Gerente general", "Administrativo", Rol.GERENTE);
    }

    private void crear(String email, String clave, String nombre, String cargo, String turno, Rol rol) {
        if (usuarios.existsByEmailIgnoreCase(email)) return;
        Usuario u = new Usuario();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(clave));
        u.setNombre(nombre);
        u.setCargo(cargo);
        u.setTurno(turno);
        u.setRol(rol);
        usuarios.save(u);
        log.info("Cuenta de demostración creada: {} ({})", email, rol);
    }
}

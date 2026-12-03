package cl.frutis.agroalerta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.frutis.agroalerta.usuario.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findAllByOrderByNombreAsc();
}

package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.sesion.Sesion;
import cl.frutis.agroalerta.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface SesionRepository extends JpaRepository<Sesion, String> {

    @Modifying
    @Query("delete from Sesion s where s.usuario = :usuario")
    void borrarDeUsuario(@Param("usuario") Usuario usuario);

    @Modifying
    @Query("delete from Sesion s where s.usuario = :usuario and s.tokenHash <> :conservar")
    void borrarOtrasDeUsuario(@Param("usuario") Usuario usuario, @Param("conservar") String conservar);

    @Modifying
    @Query("delete from Sesion s where s.expiraEn < :ahora")
    int borrarExpiradas(@Param("ahora") Instant ahora);
}

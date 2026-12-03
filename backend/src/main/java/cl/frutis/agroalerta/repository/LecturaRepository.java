package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.Lectura;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface LecturaRepository extends JpaRepository<Lectura, Long> {

    /** Últimas lecturas de un sensor, de la más nueva a la más antigua. */
    @Query("select l from Lectura l where l.sensor.id = :sensorId order by l.registradaEn desc, l.id desc")
    List<Lectura> ultimas(@Param("sensorId") String sensorId, Pageable pagina);

    @Modifying
    @Query("delete from Lectura l where l.registradaEn < :limite")
    int borrarAnterioresA(@Param("limite") Instant limite);
}

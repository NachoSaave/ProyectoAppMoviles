package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.EventoActuador;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoActuadorRepository extends JpaRepository<EventoActuador, Long> {

    List<EventoActuador> findByActuadorIdOrderByCreadoEnDescIdDesc(String actuadorId, Pageable pagina);
}

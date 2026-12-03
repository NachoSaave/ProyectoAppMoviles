package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.EventoTecnico;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoTecnicoRepository extends JpaRepository<EventoTecnico, Long> {

    List<EventoTecnico> findAllByOrderByCreadoEnDescIdDesc(Pageable pagina);
}

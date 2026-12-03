package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.Actuador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActuadorRepository extends JpaRepository<Actuador, String> {

    List<Actuador> findAllByOrderByCuartelEstacionAscIdAsc();

    List<Actuador> findByCuartelIdOrderByIdAsc(String cuartelId);
}

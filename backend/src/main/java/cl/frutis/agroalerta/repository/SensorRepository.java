package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.EstadoTecnico;
import cl.frutis.agroalerta.predio.Sensor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, String> {

    List<Sensor> findAllByOrderByCuartelEstacionAscIdAsc();

    List<Sensor> findByCuartelIdOrderByIdAsc(String cuartelId);

    List<Sensor> findByEstadoTecnicoNot(EstadoTecnico estado);
}

package cl.frutis.agroalerta.repository;

import cl.frutis.agroalerta.predio.Cuartel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuartelRepository extends JpaRepository<Cuartel, String> {

    List<Cuartel> findAllByOrderByEstacionAsc();
}

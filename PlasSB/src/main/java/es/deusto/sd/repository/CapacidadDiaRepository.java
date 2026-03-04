package es.deusto.sd.repository;

import es.deusto.sd.entity.CapacidadDia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CapacidadDiaRepository extends JpaRepository<CapacidadDia, Long> {

    Optional<CapacidadDia> findByPlantaIdAndFecha(Long plantaId, String fecha);

    List<CapacidadDia> findByPlantaId(Long plantaId);
}

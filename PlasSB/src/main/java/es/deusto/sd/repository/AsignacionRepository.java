package es.deusto.sd.repository;

import es.deusto.sd.entity.AsignacionContenedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AsignacionRepository extends JpaRepository<AsignacionContenedor, Long> {

    List<AsignacionContenedor> findByPlantaIdAndFecha(Long plantaId, String fecha);

    List<AsignacionContenedor> findByPlantaId(Long plantaId);
}

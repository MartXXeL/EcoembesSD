package es.deusto.sd.ecoembes.repository;

import es.deusto.sd.ecoembes.entity.PlantaR;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlantaRepository extends JpaRepository<PlantaR, Long> {
    
    Optional<PlantaR> findByPlantCode(String plantCode);
}
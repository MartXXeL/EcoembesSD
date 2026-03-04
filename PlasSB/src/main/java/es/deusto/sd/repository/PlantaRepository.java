package es.deusto.sd.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.deusto.sd.entity.Planta;

public interface PlantaRepository extends JpaRepository<Planta, Long> {}

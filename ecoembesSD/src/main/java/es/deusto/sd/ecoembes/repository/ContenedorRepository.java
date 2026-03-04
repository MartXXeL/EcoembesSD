package es.deusto.sd.ecoembes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import es.deusto.sd.ecoembes.entity.Contenedor;
import java.util.List;

public interface ContenedorRepository extends JpaRepository<Contenedor, Integer> {

    List<Contenedor> findBycPostal(int cPostal);

    @Modifying
    @Transactional
    @Query("UPDATE Contenedor c SET c.cantidadActual = :cantidad WHERE c.id = :id")
    void updateCantidadActual(@Param("id") int id, @Param("cantidad") int cantidad);
}

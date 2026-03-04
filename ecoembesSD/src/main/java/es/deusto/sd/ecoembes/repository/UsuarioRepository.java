package es.deusto.sd.ecoembes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import es.deusto.sd.ecoembes.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
}

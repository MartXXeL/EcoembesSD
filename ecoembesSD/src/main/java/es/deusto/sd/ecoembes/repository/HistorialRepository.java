package es.deusto.sd.ecoembes.repository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@Repository
public class HistorialRepository {

    private final JdbcTemplate jdbcTemplate;

    public HistorialRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void insertarHistorial(String fecha, int id, String nivel) {
        String sql = "INSERT INTO historial (fecha, contenedor_id, nivel) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, fecha, id, nivel);
    }

    public List<Object[]> cargarHistorial(int id) {
        String sql = "SELECT fecha, nivel FROM historial WHERE contenedor_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Object[]{ rs.getString("fecha"), rs.getString("nivel") }
        , id);
    }
}

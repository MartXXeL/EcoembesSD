package es.deusto.sd.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class AsignacionContenedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long plantaId;
    private Long idContenedor;

    @Column(name = "fecha", columnDefinition = "TEXT")
    private String fecha;

    public AsignacionContenedor() {}

    public AsignacionContenedor(Long plantaId, LocalDate fecha, Long idContenedor) {
        this.plantaId = plantaId;
        this.fecha = fecha.toString();
        this.idContenedor = idContenedor;
    }

    public LocalDate getFecha() { return LocalDate.parse(fecha); }

    public Long getPlantaId() { return plantaId; }
    public Long getIdContenedor() { return idContenedor; }

    // =====================================================
    //  DEVUELVE CARGA REAL: hoy → cantidadActual, futuro → capacidad
    // =====================================================
    public double getCargaReal(LocalDate fechaConsulta) {
        // Ecoembes decide si usa cantidadActual o capacidad
        // En PlasSB solo sabemos que el cliente ya envió lo correcto.
        return 0; // lo calcula PlantaService usando el DTO real
    }
}

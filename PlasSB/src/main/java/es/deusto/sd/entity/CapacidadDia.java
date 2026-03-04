package es.deusto.sd.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class CapacidadDia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long plantaId;

    @Column(name = "fecha", columnDefinition = "TEXT")
    private String fecha;

    private double capacidadTotal; // <-- ANTES era capacidadDisponible

    public CapacidadDia() {}

    public CapacidadDia(Long plantaId, LocalDate fecha, double capacidadTotal) {
        this.plantaId = plantaId;
        this.fecha = fecha.toString();
        this.capacidadTotal = capacidadTotal;
    }

    public LocalDate getFecha() { return LocalDate.parse(fecha); }

    public Long getPlantaId() { return plantaId; }

    public double getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(double capacidadTotal) { this.capacidadTotal = capacidadTotal; }
}

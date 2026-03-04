package es.deusto.sd.dto;

import java.time.LocalDate;
import java.util.List;

public class PlantaInfoDTO {

    private Long idPlanta;
    private String nombre;
    private double capacidadTotal;
    private double capacidadDisponible;
    private LocalDate fecha;

    private List<Long> contenedoresAsignados;

    public PlantaInfoDTO() {}

    public PlantaInfoDTO(Long idPlanta, String nombre,
                         double capacidadTotal, double capacidadDisponible,
                         LocalDate fecha, List<Long> contenedoresAsignados) {
        this.idPlanta = idPlanta;
        this.nombre = nombre;
        this.capacidadTotal = capacidadTotal;
        this.capacidadDisponible = capacidadDisponible;
        this.fecha = fecha;
        this.contenedoresAsignados = contenedoresAsignados;
    }

    public Long getIdPlanta() { return idPlanta; }
    public String getNombre() { return nombre; }
    public double getCapacidadTotal() { return capacidadTotal; }
    public double getCapacidadDisponible() { return capacidadDisponible; }
    public LocalDate getFecha() { return fecha; }
    public List<Long> getContenedoresAsignados() { return contenedoresAsignados; }
}

package es.deusto.sd.ecoembes.dto;

import java.util.List;

public class PlantaInfoPlasSbDTO {

    private Long idPlanta;
    private String nombre;
    private double capacidadTotal;
    private double capacidadDisponible;
    private String fecha; // PlasSB te lo manda como String
    private List<Long> contenedoresAsignados;

    public Long getIdPlanta() { return idPlanta; }
    public void setIdPlanta(Long idPlanta) { this.idPlanta = idPlanta; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(double capacidadTotal) { this.capacidadTotal = capacidadTotal; }

    public double getCapacidadDisponible() { return capacidadDisponible; }
    public void setCapacidadDisponible(double capacidadDisponible) { this.capacidadDisponible = capacidadDisponible; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public List<Long> getContenedoresAsignados() { return contenedoresAsignados; }
    public void setContenedoresAsignados(List<Long> contenedoresAsignados) {
        this.contenedoresAsignados = contenedoresAsignados;
    }
}

package es.deusto.sd.ecoembes.dto;

import java.util.List;

public class PlantaInfoDTO {

    private String nombre;
    private String fecha;
    private double capacidadDia;      // capacidad total del día
    private double capacidadActual;   // capacidad disponible en ese día
    private List<ContenedorCargaDTO> asignados;

    public PlantaInfoDTO() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public double getCapacidadDia() { return capacidadDia; }
    public void setCapacidadDia(double capacidadDia) { this.capacidadDia = capacidadDia; }

    public double getCapacidadActual() { return capacidadActual; }
    public void setCapacidadActual(double capacidadActual) { this.capacidadActual = capacidadActual; }

    public List<ContenedorCargaDTO> getAsignados() { return asignados; }
    public void setAsignados(List<ContenedorCargaDTO> asignados) { this.asignados = asignados; }
}

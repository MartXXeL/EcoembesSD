package es.deusto.sd.contsocket.model;

import java.util.List;

public class PlantaInfo {
    private String nombre;
    private String fecha;
    private double capacidadDia;
    private double capacidadActual;
    private List<ContenedorCarga> asignados;

    public PlantaInfo(String nombre, String fecha, double capacidadDia, double capacidadActual, List<ContenedorCarga> asignados) {
        this.nombre = nombre;
        this.fecha = fecha;
        this.capacidadDia = capacidadDia;
        this.capacidadActual = capacidadActual;
        this.asignados = asignados;
    }

    // Getters
    public String getNombre() { return nombre; }
    public String getFecha() { return fecha; }
    public double getCapacidadDia() { return capacidadDia; }
    public double getCapacidadActual() { return capacidadActual; }
    public List<ContenedorCarga> getAsignados() { return asignados; }
}

package es.deusto.sd.contsocket.model;

import java.util.ArrayList;
import java.util.List;

public class PlantaDia {

    private double capacidadTotal = 150;      // Puedes ajustar este valor
    private double capacidadDia;                // Capacidad asignada al día (80–100%)
    private double capacidadActual;             // Lo que queda
    private String nombrePlanta = "Planta-Socket";

    private List<ContenedorCarga> asignados = new ArrayList<>();

    public PlantaDia(double capacidadDia) {
        this.capacidadDia = capacidadDia;
        this.capacidadActual = capacidadDia;
    }

    // GETTERS
    public double getCapacidadDia() { return capacidadDia; }
    public double getCapacidadActual() { return capacidadActual; }
    public double getCapacidadTotal() { return capacidadTotal; }
    public String getNombrePlanta() { return nombrePlanta; }
    public List<ContenedorCarga> getAsignados() { return asignados; }

    // RESTAR CAPACIDAD
    public void descontarCapacidad(double cantidad) {
        this.capacidadActual -= cantidad;
    }
}

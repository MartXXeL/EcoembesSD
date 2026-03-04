package es.deusto.sd.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class Planta {

    @Id
    private Long id;

    private String nombre;
    private double capacidadTotal;

    public Planta() {}

    public Planta(Long id, String nombre, double capacidadTotal) {
        this.id = id;
        this.nombre = nombre;
        this.capacidadTotal = capacidadTotal;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getCapacidadTotal() { return capacidadTotal; }
    public void setCapacidadTotal(double capacidadTotal) { this.capacidadTotal = capacidadTotal; }
}

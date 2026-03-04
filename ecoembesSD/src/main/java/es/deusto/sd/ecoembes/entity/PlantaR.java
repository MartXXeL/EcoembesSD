package es.deusto.sd.ecoembes.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "plantas")
public class PlantaR {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    
    @Column(name = "nombre", nullable = false)
    private String nombre;
    
    @Column(name = "capacidad_total", nullable = false)
    private double capacidadTotal;
    
    @Transient  // NO se persiste en BD
    private Map<LocalDate, Double> capacidadPorDia = new HashMap<>();
    
    @Column(name = "tipo_comunicacion", nullable = false)
    private String tipoComunicacion;
    
    @Column(name = "host")
    private String host;
    
    @Column(name = "puerto")
    private Integer puerto;
    
    @Column(name = "plant_code", unique = true, nullable = false)
    private String plantCode;

    public PlantaR() {}

    public PlantaR(String nombre, double capacidadTotal, Map<LocalDate, Double> capacidadPorDia) {
        this.nombre = nombre;
        this.capacidadTotal = capacidadTotal;
        this.capacidadPorDia = capacidadPorDia != null ? capacidadPorDia : new HashMap<>();
    }

    public PlantaR(String nombre, double capacidadTotal, Map<LocalDate, Double> capacidadPorDia,
                   String tipoComunicacion, String host, Integer puerto, String plantCode) {
        this.nombre = nombre;
        this.capacidadTotal = capacidadTotal;
        this.capacidadPorDia = capacidadPorDia != null ? capacidadPorDia : new HashMap<>();
        this.tipoComunicacion = tipoComunicacion;
        this.host = host;
        this.puerto = puerto;
        this.plantCode = plantCode;
    }

    public double consultarCapacidad(LocalDate fecha) {
        return capacidadPorDia.getOrDefault(fecha, capacidadTotal);
    }

    // ========= GETTERS Y SETTERS =========
    
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getNombre() { 
        return nombre; 
    }
    
    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public double getCapacidadTotal() { 
        return capacidadTotal; 
    }
    
    public void setCapacidadTotal(double capacidadTotal) { 
        this.capacidadTotal = capacidadTotal; 
    }

    public Map<LocalDate, Double> getCapacidadPorDia() { 
        return capacidadPorDia; 
    }
    
    public void setCapacidadPorDia(Map<LocalDate, Double> capacidadPorDia) { 
        this.capacidadPorDia = capacidadPorDia; 
    }

    public String getTipoComunicacion() { 
        return tipoComunicacion; 
    }
    
    public void setTipoComunicacion(String tipoComunicacion) { 
        this.tipoComunicacion = tipoComunicacion; 
    }

    public String getHost() { 
        return host; 
    }
    
    public void setHost(String host) { 
        this.host = host; 
    }

    public Integer getPuerto() { 
        return puerto; 
    }
    
    public void setPuerto(Integer puerto) { 
        this.puerto = puerto; 
    }

    public String getPlantCode() { 
        return plantCode; 
    }
    
    public void setPlantCode(String plantCode) { 
        this.plantCode = plantCode; 
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nombre, plantCode, capacidadTotal);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PlantaR other = (PlantaR) obj;
        return Objects.equals(id, other.id) && 
               Objects.equals(plantCode, other.plantCode);
    }

    @Override
    public String toString() {
        return "PlantaR [id=" + id + ", nombre=" + nombre + ", capacidadTotal=" + capacidadTotal 
                + ", plantCode=" + plantCode + ", tipoComunicacion=" + tipoComunicacion + "]";
    }
}
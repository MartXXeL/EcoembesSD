package es.deusto.sd.ecoembes.dto;

public class ContenedorCargaDTO {
    private Long id;
    private double capacidad;
    private double cantidadActual;
    
    // ✅ CONSTRUCTOR VACÍO (necesario para Jackson)
    public ContenedorCargaDTO() {}
    
    // Constructor con parámetros
    public ContenedorCargaDTO(long id, double capacidad, double cantidadActual) {
        this.id = id;
        this.capacidad = capacidad;
        this.cantidadActual = cantidadActual;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public double getCapacidad() {
        return capacidad;
    }
    
    public void setCapacidad(double capacidad) {
        this.capacidad = capacidad;
    }
    
    public double getCantidadActual() {
        return cantidadActual;
    }
    
    public void setCantidadActual(double cantidadActual) {
        this.cantidadActual = cantidadActual;
    }
}
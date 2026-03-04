package es.deusto.sd.ecoembes.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "contenedores")
public class Contenedor {

    public enum NivelLlenado { VERDE, NARANJA, ROJO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String ubicacion;
    private int cPostal;
    private int capacidad;
    private int cantidadActual;
    
    @Transient
    @Enumerated(EnumType.STRING)
    private NivelLlenado nivelLlenado;

    // NO se persiste → la BD lo guarda aparte en la tabla HISTORIAL
    @Transient
    private Map<LocalDate, NivelLlenado> historial = new HashMap<>();


    public Contenedor() {}

    public Contenedor(String ubicacion, int cPostal, int capacidad, int cantidadActual) {
        this.ubicacion = ubicacion;
        this.cPostal = cPostal;
        this.capacidad = capacidad;
        this.cantidadActual = cantidadActual;
    }

    // ------- Métodos de negocio (SE MANTIENEN IGUALES) -------

    public void inicializarHistorial() {
        LocalDate hoy = LocalDate.now();
        for (int i = 100; i >= 1; i--) {
            LocalDate fecha = hoy.minusDays(i);
            historial.put(fecha, generarNivelAleatorio());
        }
    }

    private NivelLlenado generarNivelAleatorio() {
        int r = (int) (Math.random() * 3);
        return switch (r) {
            case 0 -> NivelLlenado.VERDE;
            case 1 -> NivelLlenado.NARANJA;
            default -> NivelLlenado.ROJO;
        };
    }

    public void registrarLecturaHoy() {
        historial.put(LocalDate.now(), this.nivelLlenado);
    }

    public void actualizarNivelLlenado() {
        if (this.cantidadActual < this.capacidad * 0.5) {
            this.nivelLlenado = NivelLlenado.VERDE;
        } else if (this.cantidadActual < this.capacidad * 0.8) {
            this.nivelLlenado = NivelLlenado.NARANJA;
        } else {
            this.nivelLlenado = NivelLlenado.ROJO;
        }
    }


	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getUbicacion() {
		return ubicacion;
	}

	public void setUbicacion(String ubicacion) {
		this.ubicacion = ubicacion;
	}

	public int getcPostal() {
		return cPostal;
	}

	public void setcPostal(int cPostal) {
		this.cPostal = cPostal;
	}

	public int getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(int capacidad) {
		this.capacidad = capacidad;
	}

	public int getCantidadActual() {
		return cantidadActual;
	}

	public void setCantidadActual(int cantidadActual) {
		this.cantidadActual = cantidadActual;
	}

	public NivelLlenado getNivelLlenado() {
		return nivelLlenado;
	}

	public void setNivelLlenado(NivelLlenado nivelLlenado) {
		this.nivelLlenado = nivelLlenado;
	}
	
	public Map<LocalDate, NivelLlenado> getHistorial() {
	    return historial;
	}


	@Override
	public int hashCode() {
		return Objects.hash(cPostal, cantidadActual, capacidad, id, nivelLlenado,
				ubicacion);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Contenedor other = (Contenedor) obj;
		return cPostal == other.cPostal && cantidadActual == other.cantidadActual && capacidad == other.capacidad
				&& id == other.id
				&& Objects.equals(nivelLlenado, other.nivelLlenado)
				&& Objects.equals(ubicacion, other.ubicacion);
	}

	@Override
	public String toString() {
		return "Contenedor [id=" + id + ", ubicacion=" + ubicacion + ", cPostal=" + cPostal + ", capacidad=" + capacidad
				+ ", cantidadActual=" + cantidadActual + ", nivelLlenado=" + nivelLlenado
				+ ", sensor=" + "]";
	}
	
	
	
    
    
}

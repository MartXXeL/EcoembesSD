package es.deusto.sd.ecoembes.dto;

import es.deusto.sd.ecoembes.entity.Contenedor.NivelLlenado;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información de un contenedor del sistema")
public class ContenedorDTO {

    @Schema(description = "Identificador del contenedor", example = "1")
    private int id;

    @Schema(description = "Ubicación física", example = "Calle Bilbao 12")
    private String ubicacion;

    @Schema(description = "Código postal", example = "48001")
    private int cPostal;

    @Schema(description = "Capacidad máxima", example = "100")
    private int capacidad;

    @Schema(description = "Cantidad actual", example = "52")
    private int cantidadActual;

    @Schema(description = "Nivel de llenado actual")
    private NivelLlenado nivelLlenado;

    public ContenedorDTO() {}

    public ContenedorDTO(int id, String ubicacion, int cPostal, int capacidad,
                         int cantidadActual, NivelLlenado nivelLlenado) {
        this.id = id;
        this.ubicacion = ubicacion;
        this.cPostal = cPostal;
        this.capacidad = capacidad;
        this.cantidadActual = cantidadActual;
        this.nivelLlenado = nivelLlenado;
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
}

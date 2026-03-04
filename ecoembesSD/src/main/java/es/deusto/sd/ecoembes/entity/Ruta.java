package es.deusto.sd.ecoembes.entity;

import java.util.List;
import java.util.Objects;

public class Ruta {
    private String idRuta;
    private List<Contenedor> contenedores;
    private double distanciaTotal;
    private double duracionEstimada;

    public Ruta() {
    	   
    }

	public Ruta(String idRuta, List<Contenedor> contenedores, double distanciaTotal, double duracionEstimada) {
		super();
		this.idRuta = idRuta;
		this.contenedores = contenedores;
		this.distanciaTotal = distanciaTotal;
		this.duracionEstimada = duracionEstimada;
	}

	public String getIdRuta() {
		return idRuta;
	}

	public void setIdRuta(String idRuta) {
		this.idRuta = idRuta;
	}

	public List<Contenedor> getContenedores() {
		return contenedores;
	}

	public void setContenedores(List<Contenedor> contenedores) {
		this.contenedores = contenedores;
	}

	public double getDistanciaTotal() {
		return distanciaTotal;
	}

	public void setDistanciaTotal(double distanciaTotal) {
		this.distanciaTotal = distanciaTotal;
	}

	public double getDuracionEstimada() {
		return duracionEstimada;
	}

	public void setDuracionEstimada(double duracionEstimada) {
		this.duracionEstimada = duracionEstimada;
	}

	@Override
	public int hashCode() {
		return Objects.hash(contenedores, distanciaTotal, duracionEstimada, idRuta);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Ruta other = (Ruta) obj;
		return Objects.equals(contenedores, other.contenedores)
				&& Double.doubleToLongBits(distanciaTotal) == Double.doubleToLongBits(other.distanciaTotal)
				&& Double.doubleToLongBits(duracionEstimada) == Double.doubleToLongBits(other.duracionEstimada)
				&& Objects.equals(idRuta, other.idRuta);
	}

	@Override
	public String toString() {
		return "Ruta [idRuta=" + idRuta + ", contenedores=" + contenedores + ", distanciaTotal=" + distanciaTotal
				+ ", duracionEstimada=" + duracionEstimada + "]";
	}
    
    
       
       
}
   


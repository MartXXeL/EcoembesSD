package es.deusto.sd.ecoembes.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class Token {
	
	private String token;
	private LocalDateTime fechaCreacion;
	private boolean activo;
	
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public LocalDateTime getFechaCreacion() {
		return fechaCreacion;
	}
	public void setFechaCreacion(LocalDateTime fechaCreacion) {
		this.fechaCreacion = fechaCreacion;
	}
	public boolean isActivo() {
		return activo;
	}
	public void setActivo(boolean activo) {
		this.activo = activo;
	}
	@Override
	public int hashCode() {
		return Objects.hash(activo, fechaCreacion, token);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Token other = (Token) obj;
		return activo == other.activo && Objects.equals(fechaCreacion, other.fechaCreacion)
				&& Objects.equals(token, other.token);
	}
	@Override
	public String toString() {
		return "Token [token=" + token + ", fechaCreacion=" + fechaCreacion + ", activo=" + activo + "]";
	}
	
	
}

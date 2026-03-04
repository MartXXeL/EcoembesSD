package es.deusto.sd.ecoembes.dto;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token de autenticación generado para el usuario")
public class TokenDTO {

    @Schema(description = "Valor del token", example = "TKN-1699012345678")
    private String token;

    @Schema(description = "Fecha de creación del token")
    private LocalDateTime fechaCreacion;

    @Schema(description = "Indica si el token está activo")
    private boolean activo;

    public TokenDTO() {}

    public TokenDTO(String token, LocalDateTime fechaCreacion, boolean activo) {
        this.token = token;
        this.fechaCreacion = fechaCreacion;
        this.activo = activo;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}

package es.deusto.sd.ecoembes.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Información del usuario autenticado")
public class UsuarioDTO {

    @Schema(description = "Correo electrónico del usuario", example = "empleado@ecoembes.com")
    private String email;

    @Schema(description = "Nombre del usuario", example = "Empleado Ecoembes")
    private String nombre;

    public UsuarioDTO() {}

    public UsuarioDTO(String email, String nombre) {
        this.email = email;
        this.nombre = nombre;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}

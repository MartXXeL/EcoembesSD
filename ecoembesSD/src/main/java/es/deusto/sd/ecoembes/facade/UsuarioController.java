package es.deusto.sd.ecoembes.facade;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.deusto.sd.ecoembes.dto.UsuarioDTO;
import es.deusto.sd.ecoembes.entity.Token;
import es.deusto.sd.ecoembes.entity.Usuario;
import es.deusto.sd.ecoembes.service.UsuarioService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/ecoembes/usuario")
@Tag(name = "Usuario", description = "Gestión de autenticación y sesión")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // ============================================================
    // 🔥 LOGIN (URLENCODED)
    // ============================================================
    @Operation(summary = "Iniciar sesión")
    @ApiResponse(responseCode = "200", description = "Inicio correcto")
    @ApiResponse(responseCode = "400", description = "Credenciales inválidas")
    @PostMapping(
            value = "/login",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<?> login(
            @Parameter(example = "empleado@ecoembes.com")
            @RequestParam("email") String email,

            @Parameter(example = "1234")
            @RequestParam("password") String password) {

        Token token = usuarioService.login(email, password);

        if (token == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: credenciales incorrectas.");
        }

        return ResponseEntity.ok(usuarioService.toDTO(token));
    }

    // ============================================================
    // 🔥 LOGOUT (URLENCODED)
    // ============================================================
    @Operation(summary = "Cerrar sesión")
    @PostMapping(
            value = "/logout",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<?> logout(
            @RequestParam("token") String token) {

        if (!usuarioService.validarToken(token)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: token inválido o expirado.");
        }

        usuarioService.logout(token);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // ============================================================
    // 🔥 OBTENER USUARIO AUTENTICADO
    // ============================================================
    @Operation(summary = "Obtener usuario autenticado")
    @GetMapping
    public ResponseEntity<?> obtenerUsuario(
            @RequestParam("token") String token) {

        Usuario usuario = usuarioService.obtenerUsuario(token);

        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: token inválido o usuario no encontrado.");
        }

        UsuarioDTO dto = usuarioService.toDTO(usuario);
        return ResponseEntity.ok(dto);
    }
}

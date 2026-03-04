package es.deusto.sd.ecoembes.facade;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import es.deusto.sd.ecoembes.dto.ContenedorDTO;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.entity.Contenedor.NivelLlenado;
import es.deusto.sd.ecoembes.service.ContenedorService;
import es.deusto.sd.ecoembes.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/ecoembes/contenedores")
@Tag(name = "Contenedores", description = "Operaciones relacionadas con contenedores inteligentes")
public class ContenedorController {

    private final ContenedorService contenedorService;
    private final UsuarioService usuarioService;

    @Autowired
    public ContenedorController(ContenedorService contenedorService,
                                UsuarioService usuarioService) {
        this.contenedorService = contenedorService;
        this.usuarioService = usuarioService;
    }

    // ============================================================
    // 🔥 POST — CREAR CONTENEDOR (requiere token válido)
    // ============================================================
    @PostMapping(value = "", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> crearContenedor(
            @RequestParam("ubicacion") String ubicacion,
            @RequestParam("cPostal") int cPostal,
            @RequestParam("capacidad") int capacidad,
            @RequestParam("token") String token) {

        if (!usuarioService.validarToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token inválido o no proporcionado.");
        }

        Contenedor c = contenedorService.crearContenedor(ubicacion, cPostal, capacidad);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(c));
    }

    // ============================================================
    // 🔥 GET — MOSTRAR TODOS LOS CONTENEDORES
    // ============================================================
    @GetMapping("/todos")
    public ResponseEntity<List<ContenedorDTO>> obtenerTodos() {

        List<ContenedorDTO> dtos = contenedorService.obtenerTodos()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

 // ============================================================
 // 🔥 GET — CONTENEDORES POR ZONA EN UNA FECHA
 // URL → /ecoembes/contenedores/zona/48001/fecha/2025-11-12
 // ============================================================
 @GetMapping("/zona/{cPostal}/fecha/{fecha}")
 public ResponseEntity<?> obtenerPorZonaYFecha(
         @PathVariable("cPostal") int cPostal,
         @PathVariable("fecha") String fechaStr) {

     LocalDate fecha = LocalDate.parse(fechaStr);

     // 1. Conseguir todos los contenedores de la zona
     List<Contenedor> lista = contenedorService.consultarContenedoresPorZona(cPostal);

     if (lista.isEmpty()) {
         return ResponseEntity.status(HttpStatus.NOT_FOUND)
                 .body("No hay contenedores en la zona " + cPostal);
     }

     // 2. Convertirlos a DTO con el nivel en esa fecha
     List<Map<String, Object>> respuesta = lista.stream()
             .map(c -> {
                 Map<String, Object> obj = new HashMap<>();
                 obj.put("id", c.getId());
                 obj.put("ubicacion", c.getUbicacion());
                 obj.put("cPostal", c.getcPostal());
                 obj.put("capacidad", c.getCapacidad());
                 obj.put("cantidadActual", c.getCantidadActual());

                 // nivel en la fecha indicada (puede ser null)
                 NivelLlenado nivel = c.getHistorial().get(fecha);
                 obj.put("nivelEnFecha", nivel == null ? null : nivel.name());

                 return obj;
             })
             .collect(Collectors.toList());

     return ResponseEntity.ok(respuesta);
 }


    // ============================================================
    // 🔥 PUT — SIMULAR TODOS LOS SENSORES (token requerido)
    // ============================================================
    @PutMapping(value = "/simular", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<?> simularLecturas(@RequestParam("token") String token) {

        if (!usuarioService.validarToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Token inválido o no proporcionado.");
        }

        boolean ok = contenedorService.simularLecturaSensores();

        if (!ok) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Hoy ya se ha simulado. No se pueden generar datos de nuevo.");
        }

        return ResponseEntity.ok("Simulación de sensores completada.");
    }

    // ============================================================
    // 🔥 GET — HISTORIAL ENTRE FECHAS
    // ============================================================
    @GetMapping("/{id}/estado")
    public ResponseEntity<?> obtenerNivelesPorFechas(
            @PathVariable("id") int id,
            @RequestParam("fechaInicio") String inicio,
            @RequestParam("fechaFin") String fin) {

        Map<LocalDate, NivelLlenado> respuesta =
                contenedorService.obtenerNivelesEntreFechas(
                        id,
                        LocalDate.parse(inicio),
                        LocalDate.parse(fin)
                );

        if (respuesta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No existe el contenedor con ID " + id);
        }

        return ResponseEntity.ok(respuesta);
    }

    // ============================================================
    // 🔥 DTO Converter
    // ============================================================
    private ContenedorDTO convertToDTO(Contenedor c) {
        return new ContenedorDTO(
                c.getId(),
                c.getUbicacion(),
                c.getcPostal(),
                c.getCapacidad(),
                c.getCantidadActual(),
                c.getNivelLlenado()
        );
    }
}

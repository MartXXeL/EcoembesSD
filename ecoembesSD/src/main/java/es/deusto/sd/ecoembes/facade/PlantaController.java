package es.deusto.sd.ecoembes.facade;

import es.deusto.sd.ecoembes.dto.ContenedorCargaDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoDTO;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.gateway.PlantGateway;
import es.deusto.sd.ecoembes.gateway.PlantGatewayFactory;
import es.deusto.sd.ecoembes.service.ContenedorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/eco/plantas")
public class PlantaController {

    private final PlantGatewayFactory gatewayFactory;
    private final ContenedorService contenedorService;

    public PlantaController(PlantGatewayFactory gatewayFactory,
                           ContenedorService contenedorService) {
        this.gatewayFactory = gatewayFactory;
        this.contenedorService = contenedorService;
    }

    // =========================================================
    // POST - Asignar contenedores
    // Verifica que no estén asignados antes de enviar a la planta
    // =========================================================
    @PostMapping("/{plantaId}/asignar")
    public ResponseEntity<?> asignar(
            @PathVariable("plantaId") Long plantaId,
            @RequestParam("fecha") String fecha,
            @RequestParam("token") String token,
            @RequestBody List<ContenedorCargaDTO> contenedores) {

        try {
            // 1. Filtrar contenedores NO asignados
            List<Integer> idsOriginales = contenedores.stream()
                    .map(c -> c.getId().intValue())
                    .collect(Collectors.toList());
            
            List<Integer> idsNoAsignados = contenedorService.filtrarNoAsignados(idsOriginales, fecha);
            
            if (idsNoAsignados.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of(
                                "error", "Todos los contenedores ya están asignados para esa fecha",
                                "ignorados", idsOriginales
                        ));
            }
            
            // 2. Filtrar DTOs solo con contenedores no asignados
            List<ContenedorCargaDTO> contenedoresNoAsignados = contenedores.stream()
                    .filter(c -> idsNoAsignados.contains(c.getId().intValue()))
                    .collect(Collectors.toList());
            
            List<Integer> idsIgnorados = idsOriginales.stream()
                    .filter(id -> !idsNoAsignados.contains(id))
                    .collect(Collectors.toList());
            
            // 3. Asignar a la planta
            PlantGateway gateway = gatewayFactory.getGatewayById(plantaId);
            String respuesta = gateway.asignar(fecha, contenedoresNoAsignados, token);

            if (respuesta.contains("\"error\"")) {
                return ResponseEntity.badRequest().body(respuesta);
            }
            
            // 4. Marcar como asignados en Ecoembes
            contenedorService.marcarComoAsignados(idsNoAsignados, fecha);
            
            // 5. Respuesta con información de asignados e ignorados
            String resultado = String.format(
                    "{\"resultado\":\"Asignacion exitosa\",\"asignados\":%s,\"ignorados\":%s,\"respuestaPlanta\":\"%s\"}",
                    idsNoAsignados,
                    idsIgnorados,
                    respuesta.replace("\"", "'")
            );
            
            return ResponseEntity.ok(resultado);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno asignando contenedores: " + e.getMessage()));
        }
    }

    // =========================================================
    // GET - Obtener info planta por fecha
    // =========================================================
    @GetMapping("/{plantaId}/fecha/{fecha}")
    public ResponseEntity<?> obtenerInfo(
            @PathVariable("plantaId") Long plantaId,
            @PathVariable("fecha") String fecha) {

        try {
            PlantGateway gateway = gatewayFactory.getGatewayById(plantaId);
            PlantaInfoDTO dto = gateway.obtenerInfo(fecha);
            
            if (dto == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No hay información para esa fecha"));
            }
            
            return ResponseEntity.ok(dto);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno obteniendo información"));
        }
    }

    // =========================================================
    // POST - Asignar por IDs
    // Verifica que no estén asignados antes de enviar
    // =========================================================
    @PostMapping("/{plantaId}/asignar-ids")
    public ResponseEntity<?> asignarPorIds(
            @PathVariable("plantaId") Long plantaId,
            @RequestParam("fecha") String fecha,
            @RequestParam("token") String token,
            @RequestBody List<Integer> ids) {

        try {
            // 0. Eliminar duplicados
            List<Integer> idsUnicos = ids.stream()
                    .distinct()
                    .collect(Collectors.toList());

            // 1. Filtrar contenedores NO asignados
            List<Integer> idsNoAsignados =
                    contenedorService.filtrarNoAsignados(idsUnicos, fecha);

            if (idsNoAsignados.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Todos los contenedores ya están asignados para esa fecha",
                        "ignorados", idsUnicos
                ));
            }

            List<Integer> idsIgnorados = idsUnicos.stream()
                    .filter(id -> !idsNoAsignados.contains(id))
                    .collect(Collectors.toList());

            // 2. Obtener info de la planta
            PlantGateway gateway = gatewayFactory.getGatewayById(plantaId);
            PlantaInfoDTO infoPlanta = gateway.obtenerInfo(fecha);

            if (infoPlanta == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "No hay información de la planta para esa fecha"));
            }

            double capacidadDisponible = infoPlanta.getCapacidadActual();
            boolean esHoy = fecha.equals(java.time.LocalDate.now().toString());

            // 3. Mapear contenedores por ID
            Map<Integer, Contenedor> mapaContenedores =
                    contenedorService.obtenerTodos().stream()
                            .collect(Collectors.toMap(Contenedor::getId, c -> c));

            // 4. Calcular carga SOLO de los no asignados
            double cargaSolicitada = 0;

            for (Integer id : idsNoAsignados) {
                Contenedor c = mapaContenedores.get(id);

                if (c == null) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "Contenedor no encontrado: " + id));
                }

                cargaSolicitada += esHoy
                        ? c.getCantidadActual()
                        : c.getCapacidad();
            }

            // 5. Verificar capacidad
            if (cargaSolicitada > capacidadDisponible) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "Capacidad de la planta excedida",
                        "capacidadDisponible", capacidadDisponible,
                        "cargaSolicitada", cargaSolicitada
                ));
            }

            // 6. Asignar a la planta
            String respuesta = gateway.asignarPorIds(fecha, idsNoAsignados, token);

            if (respuesta.contains("\"error\"")) {
                return ResponseEntity.badRequest().body(respuesta);
            }

            // 7. Marcar como asignados
            contenedorService.marcarComoAsignados(idsNoAsignados, fecha);

            // 8. Respuesta final
            return ResponseEntity.ok(Map.of(
                    "resultado", "Asignación exitosa",
                    "asignados", idsNoAsignados,
                    "ignorados", idsIgnorados
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno asignando por IDs: " + e.getMessage()));
        }
    }

}
package es.deusto.sd.facade;

import es.deusto.sd.dto.ContenedorCargaDTO;
import es.deusto.sd.dto.PlantaInfoDTO;
import es.deusto.sd.service.PlantaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/plassb/plantas")
public class PlantaController {

    private final PlantaService plantaService;

    public PlantaController(PlantaService plantaService) {
        this.plantaService = plantaService;
    }

    // ----------------------------------------
    // ASIGNAR CONTENEDORES
    // ----------------------------------------
    @PostMapping("/asignar")
    public ResponseEntity<?> asignarContenedores(
            @RequestParam("fecha") String fecha,
            @RequestBody List<ContenedorCargaDTO> contenedores) {

        LocalDate f = LocalDate.parse(fecha);

        if (!plantaService.fechaEnRango(f))
            return ResponseEntity.badRequest().body("Fecha fuera de rango");

        boolean ok = plantaService.asignarContenedores(1L, contenedores, f);

        if (!ok)
            return ResponseEntity.badRequest().body("Capacidad insuficiente o error asignando");

        return ResponseEntity.ok("Asignación correcta");
    }

    // ----------------------------------------
    // INFORMACIÓN COMPLETA DE LA PLANTA EN UNA FECHA
    // ----------------------------------------
    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<?> plantaEnFecha(@PathVariable("fecha") String fecha) {

        LocalDate f = LocalDate.parse(fecha);

        PlantaInfoDTO dto = plantaService.obtenerPlantaEnFecha(1L, f);

        if (dto == null)
            return ResponseEntity.notFound().build();

        return ResponseEntity.ok(dto);
    }

    // ----------------------------------------
    // LISTAR ASIGNADOS (histórico)
    // ----------------------------------------
    @GetMapping("/asignados")
    public ResponseEntity<?> asignados() {
        return ResponseEntity.ok(plantaService.obtenerContenedoresAsignados(1L));
    }
}

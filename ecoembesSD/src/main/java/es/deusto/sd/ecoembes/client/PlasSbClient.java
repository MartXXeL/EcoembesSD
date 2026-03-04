package es.deusto.sd.ecoembes.client;

import es.deusto.sd.ecoembes.dto.ContenedorCargaDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoPlasSbDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(
        name = "plassb-client",
        url = "http://localhost:8080",
        path = "/plassb/plantas"
)
public interface PlasSbClient {

    // GET /plassb/plantas/capacidad/{fecha}
    @GetMapping("/capacidad/{fecha}")
    Double consultarCapacidad(@PathVariable("fecha") String fecha);

    // POST /plassb/plantas/asignar?fecha=YYYY-MM-DD&token=XXXX
    @PostMapping("/asignar")
    String asignarContenedores(
            @RequestParam("fecha") String fecha,
            @RequestParam("token") String token,
            @RequestBody List<ContenedorCargaDTO> contenedores
    );

    // GET /plassb/plantas/fecha/{fecha}
    @GetMapping("/fecha/{fecha}")
    PlantaInfoPlasSbDTO obtenerPlantaEnFecha(@PathVariable("fecha") String fecha);
}

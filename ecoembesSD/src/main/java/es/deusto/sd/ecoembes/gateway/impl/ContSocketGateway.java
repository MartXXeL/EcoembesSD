package es.deusto.sd.ecoembes.gateway.impl;

import com.google.gson.*;
import es.deusto.sd.ecoembes.client.ContSocketClient;
import es.deusto.sd.ecoembes.dto.ContenedorCargaDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoDTO;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.gateway.PlantGateway;
import es.deusto.sd.ecoembes.repository.ContenedorRepository;
import es.deusto.sd.ecoembes.service.UsuarioService;

import java.time.LocalDate;
import java.util.List;

/**
 * Gateway para comunicación con ContSocket usando TCP Sockets
 */
public class ContSocketGateway implements PlantGateway {

    private final String plantId;
    private final String plantName;
    private final ContSocketClient client;
    private final ContenedorRepository contenedorRepo;
    private final UsuarioService usuarioService;

    public ContSocketGateway(String plantId,
                             String plantName,
                             String host,
                             int port,
                             ContenedorRepository contenedorRepo,
                             UsuarioService usuarioService) {
        this.plantId = plantId;
        this.plantName = plantName;
        this.client = new ContSocketClient(host, port);
        this.contenedorRepo = contenedorRepo;
        this.usuarioService = usuarioService;
    }

    @Override
    public PlantaInfoDTO obtenerInfo(String fecha) {
        String respuesta = client.enviarMensaje("""
                { "action":"INFO", "fecha":"%s" }
                """.formatted(fecha));

        JsonObject raw = JsonParser.parseString(respuesta).getAsJsonObject();

        if (raw.has("error")) return null;

        PlantaInfoDTO dto = new PlantaInfoDTO();
        dto.setNombre(raw.get("nombre").getAsString());
        dto.setFecha(raw.get("fecha").getAsString());
        dto.setCapacidadDia(raw.get("capacidadDia").getAsDouble());

        JsonArray arr = raw.getAsJsonArray("asignados");

        List<ContenedorCargaDTO> contReal =
                arr.asList().stream()
                        .map(el -> el.getAsJsonObject())
                        .map(o -> {
                            int id = o.get("id").getAsInt();
                            Contenedor c = contenedorRepo.findById(id).orElse(null);
                            if (c == null) return null;

                            return new ContenedorCargaDTO(
                                    (long) c.getId(),
                                    c.getCapacidad(),
                                    c.getCantidadActual()
                            );
                        })
                        .filter(x -> x != null)
                        .toList();

        dto.setAsignados(contReal);
        dto.setCapacidadActual(calcularCapacidadDisponible(dto, fecha));

        return dto;
    }

    @Override
    public String asignar(String fecha, List<ContenedorCargaDTO> conts, String token) {
        if (!usuarioService.validarToken(token)) {
            return "{\"error\":\"Token inválido o expirado\"}";
        }

        JsonObject msg = new JsonObject();
        msg.addProperty("action", "ASIGNAR");
        msg.addProperty("fecha", fecha);
        msg.addProperty("token", token);

        JsonArray arr = new JsonArray();
        for (ContenedorCargaDTO c : conts) {
            JsonObject o = new JsonObject();
            o.addProperty("id", c.getId());
            o.addProperty("capacidad", c.getCapacidad());
            o.addProperty("cantidadRestante", c.getCantidadActual());
            arr.add(o);
        }
        msg.add("contenedores", arr);

        return client.enviarMensaje(msg.toString());
    }

    @Override
    public String asignarPorIds(String fecha, List<Integer> idsContenedores, String token) {
        if (!usuarioService.validarToken(token)) {
            return "{\"error\":\"Token inválido o expirado\"}";
        }

        List<Contenedor> contenedores = idsContenedores.stream()
                .map(id -> contenedorRepo.findById(id)
                        .orElseThrow(() -> new RuntimeException("Contenedor no encontrado: " + id)))
                .toList();

        JsonObject msg = new JsonObject();
        msg.addProperty("action", "ASIGNAR");
        msg.addProperty("fecha", fecha);
        msg.addProperty("token", token);

        JsonArray arr = new JsonArray();
        for (Contenedor c : contenedores) {
            JsonObject o = new JsonObject();
            o.addProperty("id", c.getId());
            o.addProperty("capacidad", c.getCapacidad());
            o.addProperty("cantidadRestante", c.getCantidadActual());
            arr.add(o);
        }
        msg.add("contenedores", arr);

        return client.enviarMensaje(msg.toString());
    }

    @Override
    public String getPlantId() {
        return plantId;
    }

    @Override
    public String getPlantName() {
        return plantName;
    }

    // ====== MÉTODOS AUXILIARES ======
    
    private double calcularCapacidadDisponible(PlantaInfoDTO dto, String fechaStr) {
        LocalDate fecha = LocalDate.parse(fechaStr);
        LocalDate hoy = LocalDate.now();

        double cargaAsignada = dto.getAsignados().stream()
                .map(a -> contenedorRepo.findById(a.getId().intValue()).orElse(null))
                .filter(c -> c != null)
                .mapToDouble(c -> fecha.isEqual(hoy)
                        ? c.getCantidadActual()
                        : c.getCapacidad())
                .sum();

        return Math.max(dto.getCapacidadDia() - cargaAsignada, 0);
    }
}
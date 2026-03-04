package es.deusto.sd.ecoembes.gateway.impl;

import es.deusto.sd.ecoembes.client.PlasSbClient;
import es.deusto.sd.ecoembes.dto.ContenedorCargaDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoPlasSbDTO;
import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.gateway.PlantGateway;
import es.deusto.sd.ecoembes.repository.ContenedorRepository;
import es.deusto.sd.ecoembes.service.UsuarioService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Gateway para comunicación con PlasSB usando Feign Client (REST/JPA)
 */
public class PlasSbGateway implements PlantGateway {

    private final String plantId;
    private final String plantName;
    private final PlasSbClient client;
    private final ContenedorRepository contenedorRepo;
    private final UsuarioService usuarioService;

    public PlasSbGateway(String plantId, 
                         String plantName,
                         PlasSbClient client,
                         ContenedorRepository contenedorRepo,
                         UsuarioService usuarioService) {
        this.plantId = plantId;
        this.plantName = plantName;
        this.client = client;
        this.contenedorRepo = contenedorRepo;
        this.usuarioService = usuarioService;
    }

    @Override
    public PlantaInfoDTO obtenerInfo(String fecha) {
        PlantaInfoPlasSbDTO old;
        try {
            old = client.obtenerPlantaEnFecha(fecha);
        } catch (Exception e) {
            return null;
        }
        if (old == null) return null;

        List<ContenedorCargaDTO> asignados =
                old.getContenedoresAsignados() == null ? List.of() :
                        old.getContenedoresAsignados().stream()
                                .map(id -> contenedorRepo.findById(id.intValue())
                                        .map(c -> new ContenedorCargaDTO(
                                                c.getId(),
                                                c.getCapacidad(),
                                                c.getCantidadActual()
                                        ))
                                        .orElse(null)
                                )
                                .filter(Objects::nonNull)
                                .toList();

        double capacidadDia = old.getCapacidadTotal();
        double capacidadDisponible = calcularCapacidadDisponible(old, fecha);

        PlantaInfoDTO nuevo = new PlantaInfoDTO();
        nuevo.setNombre(old.getNombre());
        nuevo.setFecha(old.getFecha());
        nuevo.setCapacidadDia(capacidadDia);
        nuevo.setCapacidadActual(capacidadDisponible);
        nuevo.setAsignados(asignados);

        return nuevo;
    }

    @Override
    public String asignar(String fecha, List<ContenedorCargaDTO> conts, String token) {
        if (!usuarioService.validarToken(token)) {
            return errorJson("Token inválido o expirado");
        }

        try {
            PlantaInfoPlasSbDTO info = client.obtenerPlantaEnFecha(fecha);
            Set<Long> yaAsignados = info != null && info.getContenedoresAsignados() != null
                    ? new HashSet<>(info.getContenedoresAsignados())
                    : new HashSet<>();

            List<ContenedorCargaDTO> nuevos = new ArrayList<>();
            List<Long> ignorados = new ArrayList<>();

            for (ContenedorCargaDTO c : conts) {
                if (yaAsignados.contains(c.getId())) {
                    ignorados.add(c.getId());
                } else {
                    nuevos.add(c);
                }
            }

            if (nuevos.isEmpty()) {
                String ign = ignorados.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                return "{"
                        + "\"resultado\":\"Sin cambios (todos ya estaban asignados)\","
                        + "\"asignados\":[],"
                        + "\"ignorados\":[" + ign + "]"
                        + "}";
            }

            String respuestaPlasSb = client.asignarContenedores(fecha, token, nuevos);

            String asignadosStr = nuevos.stream()
                    .map(ContenedorCargaDTO::getId)
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

            String ignoradosStr = ignorados.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

            return "{"
                    + "\"resultadoPlasSb\":\"" + respuestaPlasSb.replace("\"", "'") + "\","
                    + "\"asignados\":[" + asignadosStr + "],"
                    + "\"ignorados\":[" + ignoradosStr + "]"
                    + "}";
        } catch (Exception e) {
            return errorJson("Error comunicando con PlasSB");
        }
    }

    @Override
    public String asignarPorIds(String fecha, List<Integer> idsContenedores, String token) {
        if (!usuarioService.validarToken(token)) {
            return errorJson("Token inválido o expirado");
        }

        try {
            List<Contenedor> contenedores = idsContenedores.stream()
                    .map(id -> contenedorRepo.findById(id)
                            .orElseThrow(() -> new RuntimeException("Contenedor no encontrado: " + id)))
                    .toList();

            List<ContenedorCargaDTO> dtos = contenedores.stream()
                    .map(c -> new ContenedorCargaDTO(
                            c.getId(),
                            c.getCapacidad(),
                            c.getCantidadActual()
                    ))
                    .toList();

            return asignar(fecha, dtos, token);

        } catch (RuntimeException e) {
            return errorJson(e.getMessage());
        } catch (Exception e) {
            return errorJson("Error comunicando con PlasSB");
        }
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
    
    private double calcularCapacidadDisponible(PlantaInfoPlasSbDTO old, String fechaStr) {
        if (old.getContenedoresAsignados() == null) return old.getCapacidadTotal();

        LocalDate fechaConsulta = LocalDate.parse(fechaStr);
        LocalDate hoy = LocalDate.now();

        double cargaAsignada = old.getContenedoresAsignados().stream()
                .map(id -> contenedorRepo.findById(id.intValue()).orElse(null))
                .filter(Objects::nonNull)
                .mapToDouble(c -> fechaConsulta.isEqual(hoy)
                        ? c.getCantidadActual()
                        : c.getCapacidad())
                .sum();

        double disponible = old.getCapacidadTotal() - cargaAsignada;
        return Math.max(disponible, 0);
    }

    private String errorJson(String msg) {
        return "{\"error\":\"" + msg.replace("\"", "'") + "\"}";
    }
}
package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.client.PlasSbClient;
import es.deusto.sd.ecoembes.entity.PlantaR;
import es.deusto.sd.ecoembes.gateway.impl.ContSocketGateway;
import es.deusto.sd.ecoembes.gateway.impl.PlasSbGateway;
import es.deusto.sd.ecoembes.repository.ContenedorRepository;
import es.deusto.sd.ecoembes.repository.PlantaRepository;
import es.deusto.sd.ecoembes.service.UsuarioService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Factory para crear instancias de PlantGateway según el ID de la planta.
 * Lee la configuración desde la tabla plantas en BD.
 */
@Component
public class PlantGatewayFactory {

    private final Map<Long, PlantGateway> gatewaysPorId = new HashMap<>();
    private final Map<String, PlantGateway> gatewaysPorCode = new HashMap<>();
    
    private final PlantaRepository plantaRepo;
    private final PlasSbClient plasSbClient;
    private final ContenedorRepository contenedorRepo;
    private final UsuarioService usuarioService;

    public PlantGatewayFactory(PlantaRepository plantaRepo,
                               PlasSbClient plasSbClient,
                               ContenedorRepository contenedorRepo,
                               UsuarioService usuarioService) {
        this.plantaRepo = plantaRepo;
        this.plasSbClient = plasSbClient;
        this.contenedorRepo = contenedorRepo;
        this.usuarioService = usuarioService;
        
        cargarPlantasDesdeBD();
    }

    private void cargarPlantasDesdeBD() {
        List<PlantaR> plantas = plantaRepo.findAll();
        
        if (plantas.isEmpty()) {
            System.out.println("No hay plantas en la BD. Inicializando plantas por defecto...");
            inicializarPlantasPorDefecto();
            plantas = plantaRepo.findAll();
        }
        
        for (PlantaR planta : plantas) {
            // Inicializar el mapa de capacidades si es null
            if (planta.getCapacidadPorDia() == null) {
                planta.setCapacidadPorDia(new HashMap<>());
            }
            
            PlantGateway gateway = crearGateway(planta);
            gatewaysPorId.put(planta.getId(), gateway);
            gatewaysPorCode.put(planta.getPlantCode(), gateway);
        }
        
        System.out.println("Plantas cargadas: " + gatewaysPorId.size());
    }

    private PlantGateway crearGateway(PlantaR planta) {
        return switch (planta.getTipoComunicacion().toUpperCase()) {
            case "FEIGN" -> new PlasSbGateway(
                    planta.getPlantCode(),
                    planta.getNombre(),
                    plasSbClient,
                    contenedorRepo,
                    usuarioService
            );
            case "SOCKET" -> new ContSocketGateway(
                    planta.getPlantCode(),
                    planta.getNombre(),
                    planta.getHost(),
                    planta.getPuerto(),
                    contenedorRepo,
                    usuarioService
            );
            default -> throw new IllegalArgumentException(
                    "Tipo de comunicación no soportado: " + planta.getTipoComunicacion()
            );
        };
    }

    private void inicializarPlantasPorDefecto() {
        // Crear capacidades por defecto (10 días hacia adelante)
        Map<LocalDate, Double> capacidadesPlasSb = new HashMap<>();
        Map<LocalDate, Double> capacidadesContSocket = new HashMap<>();
        
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < 10; i++) {
            LocalDate fecha = hoy.plusDays(i);
            capacidadesPlasSb.put(fecha, 1000.0);
            capacidadesContSocket.put(fecha, 800.0);
        }
        
        PlantaR plasSb = new PlantaR(
                "PlasSB Ltd.",
                1000.0,
                capacidadesPlasSb,
                "FEIGN",
                "http://localhost:8080",
                null,
                "PLASSB"
        );
        
        PlantaR contSocket = new PlantaR(
                "ContSocket Ltd.",
                800.0,
                capacidadesContSocket,
                "SOCKET",
                "localhost",
                9200,
                "CONTSOCKET"
        );
        
        plantaRepo.save(plasSb);
        plantaRepo.save(contSocket);
        
        System.out.println("Plantas por defecto creadas en BD");
    }

    public PlantGateway getGatewayById(Long plantaId) {
        PlantGateway gateway = gatewaysPorId.get(plantaId);
        
        if (gateway == null) {
            throw new IllegalArgumentException(
                    "Planta no encontrada con ID: " + plantaId + ". " +
                    "IDs disponibles: " + gatewaysPorId.keySet()
            );
        }
        
        return gateway;
    }

    public PlantGateway getGatewayByCode(String plantCode) {
        PlantGateway gateway = gatewaysPorCode.get(plantCode.toUpperCase());
        
        if (gateway == null) {
            throw new IllegalArgumentException(
                    "Planta no registrada: " + plantCode + ". " +
                    "Códigos disponibles: " + gatewaysPorCode.keySet()
            );
        }
        
        return gateway;
    }

    public Map<Long, PlantGateway> getAllGateways() {
        return new HashMap<>(gatewaysPorId);
    }

    public boolean existsPlantById(Long plantaId) {
        return gatewaysPorId.containsKey(plantaId);
    }

    public void recargarPlantas() {
        gatewaysPorId.clear();
        gatewaysPorCode.clear();
        cargarPlantasDesdeBD();
    }
}
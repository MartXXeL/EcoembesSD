package es.deusto.sd.service;

import es.deusto.sd.dto.ContenedorCargaDTO;
import es.deusto.sd.dto.PlantaInfoDTO;
import es.deusto.sd.entity.AsignacionContenedor;
import es.deusto.sd.entity.CapacidadDia;
import es.deusto.sd.entity.Planta;
import es.deusto.sd.repository.AsignacionRepository;
import es.deusto.sd.repository.CapacidadDiaRepository;
import es.deusto.sd.repository.PlantaRepository;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlantaService {

    public static final double PLANTA_NO_EXISTE = -1.0;
    public static final double FECHA_FUERA_RANGO = -2.0;

    private final PlantaRepository plantaRepo;
    private final CapacidadDiaRepository capRepo;
    private final AsignacionRepository asignRepo;

    private final Random random = new Random();

    public PlantaService(PlantaRepository plantaRepo,
                         CapacidadDiaRepository capRepo,
                         AsignacionRepository asignRepo) {
        this.plantaRepo = plantaRepo;
        this.capRepo = capRepo;
        this.asignRepo = asignRepo;
    }

    // =====================================================
    //    INICIALIZAR Y LIMPIAR REGISTROS ANTIGUOS
    // =====================================================
    @PostConstruct
    public void inicializar() {

        if (!plantaRepo.existsById(1L)) {
            plantaRepo.save(new Planta(1L, "PlasSB", 100.0));
        }

        limpiarDatosPasados();

        LocalDate hoy = LocalDate.now();

        for (int i = 0; i < 10; i++) {
            LocalDate fecha = hoy.plusDays(i);

            if (capRepo.findByPlantaIdAndFecha(1L, fecha.toString()).isEmpty()) {

                double aleatoria = generarCapacidadAleatoria(100.0);

                capRepo.save(new CapacidadDia(
                        1L,
                        fecha,
                        aleatoria  // capacidad TOTAL del día
                ));
            }
        }
    }

    private void limpiarDatosPasados() {
        LocalDate hoy = LocalDate.now();

        capRepo.findAll().forEach(c -> {
            if (c.getFecha().isBefore(hoy)) capRepo.delete(c);
        });

        asignRepo.findAll().forEach(a -> {
            if (a.getFecha().isBefore(hoy)) asignRepo.delete(a);
        });
    }

    private double generarCapacidadAleatoria(double total) {
        double min = total * 0.8;
        return min + (total - min) * random.nextDouble();
    }

    public boolean fechaEnRango(LocalDate fecha) {
        LocalDate hoy = LocalDate.now();
        return !fecha.isBefore(hoy) && !fecha.isAfter(hoy.plusDays(9));
    }

    
    public double consultarCapacidad(Long plantaId, LocalDate fecha) {

        if (!plantaRepo.existsById(plantaId))
            return PLANTA_NO_EXISTE;

        if (!fechaEnRango(fecha))
            return FECHA_FUERA_RANGO;

        CapacidadDia cap = capRepo
                .findByPlantaIdAndFecha(plantaId, fecha.toString())
                .orElse(null);

        if (cap == null)
            return PLANTA_NO_EXISTE;

        // Obtener asignaciones del día
        List<AsignacionContenedor> asignados =
                asignRepo.findByPlantaIdAndFecha(plantaId, fecha.toString());

        double totalCargado = asignados.stream()
                .mapToDouble(a -> a.getCargaReal(fecha))
                .sum();

        return cap.getCapacidadTotal() - totalCargado;
    }

    // =====================================================
    //       ASIGNACIÓN DE CONTENEDORES (REAL)
    // =====================================================
    public boolean asignarContenedores(Long plantaId,
                                       List<ContenedorCargaDTO> conts,
                                       LocalDate fecha) {

        if (!fechaEnRango(fecha)) return false;

        CapacidadDia cap = capRepo
                .findByPlantaIdAndFecha(plantaId, fecha.toString())
                .orElse(null);

        if (cap == null) return false;

        double disponible = consultarCapacidad(plantaId, fecha);

        // Calcular carga real
        double cargaNueva = conts.stream()
                .mapToDouble(c -> fecha.isEqual(LocalDate.now())
                        ? c.getCantidadActual()
                        : c.getCapacidad())
                .sum();

        if (cargaNueva > disponible)
            return false;

        // Guardar asignaciones
        for (ContenedorCargaDTO c : conts) {
            asignRepo.save(new AsignacionContenedor(
                    plantaId,
                    fecha,
                    c.getId()
            ));
        }

        return true;
    }

    // =====================================================
    //     INFORMACIÓN COMPLETA EN UNA FECHA
    // =====================================================
    public PlantaInfoDTO obtenerPlantaEnFecha(Long plantaId, LocalDate fecha) {

        Planta p = plantaRepo.findById(plantaId).orElse(null);
        if (p == null || !fechaEnRango(fecha)) return null;

        CapacidadDia cap = capRepo
                .findByPlantaIdAndFecha(plantaId, fecha.toString())
                .orElse(null);
        if (cap == null) return null;

        List<Long> asignados =
                asignRepo.findByPlantaIdAndFecha(plantaId, fecha.toString())
                        .stream()
                        .map(AsignacionContenedor::getIdContenedor)
                        .collect(Collectors.toList());

        double disponible = consultarCapacidad(plantaId, fecha);

        return new PlantaInfoDTO(
                p.getId(),
                p.getNombre(),
                cap.getCapacidadTotal(),
                disponible,
                fecha,
                asignados
        );
    }

    // =====================================================
    //       HISTÓRICO COMPLETO
    // =====================================================
    public List<AsignacionContenedor> obtenerContenedoresAsignados(Long plantaId) {
        return asignRepo.findByPlantaId(plantaId);
    }
}

package es.deusto.sd.ecoembes.service;

import es.deusto.sd.ecoembes.entity.Contenedor;
import es.deusto.sd.ecoembes.entity.Contenedor.NivelLlenado;
import es.deusto.sd.ecoembes.repository.ContenedorRepository;
import es.deusto.sd.ecoembes.repository.HistorialRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class ContenedorService {

    private final ContenedorRepository contRepo;
    private final HistorialRepository histRepo;
    private final JdbcTemplate jdbcTemplate;

    // MEMORIA → Igual que antes
    private final Map<Integer, Contenedor> contenedores = new HashMap<>();

    // ============================
    // CONSTRUCTOR
    // ============================
    public ContenedorService(ContenedorRepository contRepo, 
                            HistorialRepository histRepo,
                            JdbcTemplate jdbcTemplate) {
        this.contRepo = contRepo;
        this.histRepo = histRepo;
        this.jdbcTemplate = jdbcTemplate;

        cargarDesdeBD();
        inicializarTablaAsignados();
    }

    private void cargarDesdeBD() {
        List<Contenedor> todos = contRepo.findAll();

        if (todos.isEmpty()) {
            System.out.println("⚠️ BD de contenedores vacía (no se generan datos).");
        }

        for (Contenedor c : todos) {
            // Cargar historial SQL
            List<Object[]> filas = histRepo.cargarHistorial(c.getId());

            for (Object[] fila : filas) {
                String fechaStr = (String) fila[0];
                String nivelStr = (String) fila[1];

                LocalDate fecha = LocalDate.parse(fechaStr);
                Contenedor.NivelLlenado nivel = Contenedor.NivelLlenado.valueOf(nivelStr);

                c.getHistorial().put(fecha, nivel);
            }

            // Recalcular nivel según cantidadActual y capacidad del contenedor
            c.actualizarNivelLlenado();

            contenedores.put(c.getId(), c);
        }

        System.out.println("✅ Contenedores cargados desde BD → memoria: " + contenedores.size());
    }

    // ============================================
    //   GESTIÓN DE TABLA ASIGNADOS
    // ============================================
    
    /**
     * Inicializa la tabla asignados:
     * - Elimina fechas pasadas
     * - Genera hoy + 9 días futuros con asignado=0
     */
    @Transactional
    public void inicializarTablaAsignados() {
        LocalDate hoy = LocalDate.now();
        
        // 1. Limpiar fechas pasadas
        String deleteSql = "DELETE FROM asignados WHERE fecha < ?";
        int deleted = jdbcTemplate.update(deleteSql, hoy.toString());
        System.out.println("🗑️ Fechas pasadas eliminadas de asignados: " + deleted);
        
        // 2. Obtener todos los IDs de contenedores
        List<Integer> idsContenedores = contenedores.keySet().stream().toList();
        
        if (idsContenedores.isEmpty()) {
            System.out.println("⚠️ No hay contenedores, no se generan asignaciones");
            return;
        }
        
        // 3. Generar registros para hoy + 9 días
        String insertSql = "INSERT OR IGNORE INTO asignados (id, fecha, asignado) VALUES (?, ?, 0)";
        
        for (int i = 0; i < 10; i++) {
            LocalDate fecha = hoy.plusDays(i);
            String fechaStr = fecha.toString();
            
            for (Integer idContenedor : idsContenedores) {
                jdbcTemplate.update(insertSql, idContenedor, fechaStr);
            }
        }
        
        System.out.println("✅ Tabla asignados inicializada para hoy + 9 días");
    }
    
    /**
     * Verifica si un contenedor está asignado en una fecha
     */
    public boolean estaAsignado(int idContenedor, String fecha) {
        String sql = "SELECT asignado FROM asignados WHERE id = ? AND fecha = ?";
        
        try {
            Integer asignado = jdbcTemplate.queryForObject(sql, Integer.class, idContenedor, fecha);
            return asignado != null && asignado == 1;
        } catch (Exception e) {
            // Si no existe el registro, no está asignado
            return false;
        }
    }
    
    /**
     * Marca contenedores como asignados para una fecha
     */
    @Transactional
    public void marcarComoAsignados(List<Integer> idsContenedores, String fecha) {
        String sql = "UPDATE asignados SET asignado = 1 WHERE id = ? AND fecha = ?";
        
        for (Integer id : idsContenedores) {
            jdbcTemplate.update(sql, id, fecha);
        }
        
        System.out.println("✅ Contenedores marcados como asignados: " + idsContenedores + " en fecha " + fecha);
    }
    
    /**
     * Filtra una lista de IDs, devolviendo solo los NO asignados en esa fecha
     */
    public List<Integer> filtrarNoAsignados(List<Integer> idsContenedores, String fecha) {
        List<Integer> noAsignados = new ArrayList<>();
        List<Integer> ignorados = new ArrayList<>();
        
        for (Integer id : idsContenedores) {
            if (estaAsignado(id, fecha)) {
                ignorados.add(id);
            } else {
                noAsignados.add(id);
            }
        }
        
        if (!ignorados.isEmpty()) {
            System.out.println("⚠️ Contenedores ya asignados (ignorados): " + ignorados);
        }
        
        return noAsignados;
    }

    // ============================================
    //   CREAR NUEVO CONTENEDOR
    // ============================================
    @Transactional
    public Contenedor crearContenedor(String ubicacion, int cPostal, int capacidad) {
        Contenedor c = new Contenedor(ubicacion, cPostal, capacidad, 0);
        c.actualizarNivelLlenado();

        Contenedor guardado = contRepo.save(c);
        contenedores.put(guardado.getId(), guardado);
        
        // Crear registros en asignados para los próximos 10 días
        LocalDate hoy = LocalDate.now();
        String insertSql = "INSERT OR IGNORE INTO asignados (id, fecha, asignado) VALUES (?, ?, 0)";
        
        for (int i = 0; i < 10; i++) {
            String fecha = hoy.plusDays(i).toString();
            jdbcTemplate.update(insertSql, guardado.getId(), fecha);
        }

        return guardado;
    }

    // ============================================
    //   SIMULAR SENSORES
    // ============================================
    @Transactional
    public boolean simularLecturaSensores() {
        LocalDate hoy = LocalDate.now();

        boolean yaSimulado = contenedores.values().stream()
                .anyMatch(c -> c.getHistorial().containsKey(hoy));

        if (yaSimulado)
            return false;

        Random r = new Random();

        for (Contenedor c : contenedores.values()) {
            int cantidad = r.nextInt(c.getCapacidad() + 1);
            c.setCantidadActual(cantidad);

            c.actualizarNivelLlenado();

            c.getHistorial().put(hoy, c.getNivelLlenado());

            // Guardar historial en SQL
            histRepo.insertarHistorial(
                    hoy.toString(),
                    c.getId(),
                    c.getNivelLlenado().name()
            );

            // ACTUALIZAR cantidadActual en la base de datos
            contRepo.updateCantidadActual(c.getId(), cantidad);
        }

        return true;
    }

    // ============================================
    //   CONSULTAR TODOS
    // ============================================
    public List<Contenedor> obtenerTodos() {
        return new ArrayList<>(contenedores.values());
    }

    // ============================================
    //   CONSULTAR POR ZONA
    // ============================================
    public List<Contenedor> consultarContenedoresPorZona(int cPostal) {
        return contenedores.values().stream()
                .filter(c -> c.getcPostal() == cPostal)
                .toList();
    }

    // ============================================
    //   HISTORIAL ENTRE FECHAS
    // ============================================
    public Map<LocalDate, NivelLlenado> obtenerNivelesEntreFechas(int id, LocalDate inicio, LocalDate fin) {
        Contenedor c = contenedores.get(id);
        if (c == null)
            return null;

        Map<LocalDate, NivelLlenado> salida = new TreeMap<>();

        LocalDate cur = inicio;
        while (!cur.isAfter(fin)) {
            salida.put(cur, c.getHistorial().get(cur));
            cur = cur.plusDays(1);
        }

        return salida;
    }
}
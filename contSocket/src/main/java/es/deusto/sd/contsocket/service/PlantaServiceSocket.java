package es.deusto.sd.contsocket.service;

import es.deusto.sd.contsocket.model.ContenedorCarga;
import es.deusto.sd.contsocket.model.PlantaDia;
import es.deusto.sd.contsocket.model.PlantaInfo;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class PlantaServiceSocket {

    private final Map<String, PlantaDia> calendario = new HashMap<>();

    // Capacidad máxima teórica de la planta
    private final double capacidadTotalPlanta = 150;

    public PlantaServiceSocket() {
        inicializarCalendario();
    }

    // ===============================
    // INICIALIZAR 10 DÍAS (80–100%)
    // ===============================
    private void inicializarCalendario() {
        LocalDate hoy = LocalDate.now();
        Random rand = new Random();

        for (int i = 0; i < 10; i++) {
            String fecha = hoy.plusDays(i).toString();

            double capacidadDia = (capacidadTotalPlanta * (0.80 + rand.nextDouble() * 0.20));
            calendario.put(fecha, new PlantaDia(capacidadDia));
        }
    }

    private boolean fechaEnRango(String fecha) {
        LocalDate hoy = LocalDate.now();
        LocalDate f = LocalDate.parse(fecha);
        return !f.isBefore(hoy) && !f.isAfter(hoy.plusDays(9));
    }

    private PlantaDia getDia(String fecha) {
        return calendario.get(fecha);
    }

    private String errorJson(String mensaje) {
        return "{\"error\":\"" + mensaje.replace("\"", "'") + "\"}";
    }

    // ===============================
    // CONSULTAR CAPACIDAD
    // ===============================
    public String consultarCapacidad(String fecha) {
        if (!fechaEnRango(fecha)) {
            return errorJson("Fecha fuera de rango");
        }

        PlantaDia dia = getDia(fecha);
        if (dia == null) {
            return errorJson("Fecha no inicializada en el calendario");
        }

        return "{"
                + "\"capacidadDia\":" + dia.getCapacidadDia() + ","
                + "\"capacidadActual\":" + dia.getCapacidadActual()
                + "}";
    }

    // ===============================
    // ASIGNAR CONTENEDORES
    // ===============================
    public String asignar(String fecha, List<ContenedorCarga> contenedores) {

        if (!fechaEnRango(fecha)) {
            return errorJson("Fecha fuera de rango");
        }

        PlantaDia dia = getDia(fecha);
        if (dia == null) {
            return errorJson("Fecha no inicializada en el calendario");
        }

        LocalDate hoy = LocalDate.now();
        LocalDate f = LocalDate.parse(fecha);

        // IDs ya asignados ese día
        Set<Integer> yaAsignados = dia.getAsignados().stream()
                .map(ContenedorCarga::getId)
                .collect(Collectors.toSet());

        List<Integer> ignorados = new ArrayList<>();
        List<ContenedorCarga> nuevos = new ArrayList<>();
        int totalARestar = 0;

        for (ContenedorCarga c : contenedores) {

            // Opción B → ignorar duplicados
            if (yaAsignados.contains(c.getId())) {
                ignorados.add(c.getId());
                continue;
            }

            int cantidad = f.isEqual(hoy) ? c.getCantidadActual() : c.getCapacidad();
            totalARestar += cantidad;
            nuevos.add(c);
        }

        if (totalARestar > dia.getCapacidadActual()) {
            return errorJson("Se supera la capacidad disponible en ese día");
        }

        // Aplicar asignación solo a los nuevos
        dia.getAsignados().addAll(nuevos);
        dia.descontarCapacidad(totalARestar);

        String asignadosStr = nuevos.stream()
                .map(c -> String.valueOf(c.getId()))
                .collect(Collectors.joining(","));

        String ignoradosStr = ignorados.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        return "{"
                + "\"resultado\":\"Asignación correcta\","
                + "\"capacidadRestante\":" + dia.getCapacidadActual() + ","
                + "\"asignados\":[" + asignadosStr + "],"
                + "\"ignorados\":[" + ignoradosStr + "]"
                + "}";
    }

    // ===============================
    // INFO COMPLETA
    // ===============================
    public PlantaInfo obtenerInfo(String fecha) {
        if (!fechaEnRango(fecha)) {
            return null;
        }

        PlantaDia dia = getDia(fecha);
        if (dia == null) {
            return null;
        }

        return new PlantaInfo(
                dia.getNombrePlanta(),
                fecha,
                dia.getCapacidadDia(),
                dia.getCapacidadActual(),
                dia.getAsignados()
        );
    }
}

package es.deusto.sd.contsocket.protocol;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonArray;

import es.deusto.sd.contsocket.model.ContenedorCarga;
import es.deusto.sd.contsocket.model.PlantaInfo;
import es.deusto.sd.contsocket.service.PlantaServiceSocket;
import es.deusto.sd.contsocket.util.JsonUtils;

import java.util.Arrays;
import java.util.List;

public class SocketProtocol {

    public static String procesarMensaje(String msg, PlantaServiceSocket service) {

        JsonObject json = JsonParser.parseString(msg).getAsJsonObject();

        String action = json.get("action").getAsString();
        String fecha  = json.get("fecha").getAsString();

        switch (action) {

            // ------------------------------------------------------------------
            case "CONSULTAR": {
                // Ya devuelve JSON si hay error o capacidad en String
                return service.consultarCapacidad(fecha);
            }

            // ------------------------------------------------------------------
            case "ASIGNAR": {

                JsonArray arr = json.getAsJsonArray("contenedores");
                ContenedorCarga[] array = JsonUtils.fromJson(arr.toString(), ContenedorCarga[].class);

                List<ContenedorCarga> lista = Arrays.asList(array);

                String respuesta = service.asignar(fecha, lista);

                return respuesta; // ya es JSON
            }

            // ------------------------------------------------------------------
            case "INFO": {
                PlantaInfo info = service.obtenerInfo(fecha);

                if (info == null)
                    return "{\"error\":\"Fecha fuera de rango\"}";

                return JsonUtils.toJson(info);
            }

            // ------------------------------------------------------------------
            default:
                return "{\"error\":\"Acción desconocida\"}";
        }
    }
}

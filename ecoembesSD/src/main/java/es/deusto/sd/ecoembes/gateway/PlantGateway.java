package es.deusto.sd.ecoembes.gateway;

import es.deusto.sd.ecoembes.dto.ContenedorCargaDTO;
import es.deusto.sd.ecoembes.dto.PlantaInfoDTO;

import java.util.List;

/**
 * Service Gateway para la comunicación con plantas de reciclaje externas.
 * Define el contrato que todas las plantas deben cumplir.
 */
public interface PlantGateway {
    
    /**
     * Obtiene información completa de la planta para una fecha específica
     * @param fecha Fecha en formato "yyyy-MM-dd"
     * @return Información de la planta con capacidad y contenedores asignados
     */
    PlantaInfoDTO obtenerInfo(String fecha);
    
    /**
     * Asigna contenedores a la planta para una fecha específica
     * @param fecha Fecha en formato "yyyy-MM-dd"
     * @param contenedores Lista de contenedores a asignar
     * @param token Token de autenticación
     * @return Respuesta JSON con resultado de la asignación
     */
    String asignar(String fecha, List<ContenedorCargaDTO> contenedores, String token);
    
    /**
     * Asigna contenedores usando solo sus IDs
     * @param fecha Fecha en formato "yyyy-MM-dd"
     * @param idsContenedores Lista de IDs de contenedores
     * @param token Token de autenticación
     * @return Respuesta JSON con resultado de la asignación
     */
    String asignarPorIds(String fecha, List<Integer> idsContenedores, String token);
    
    /**
     * Obtiene el ID único de la planta
     * @return ID de la planta
     */
    String getPlantId();
    
    /**
     * Obtiene el nombre de la planta
     * @return Nombre de la planta
     */
    String getPlantName();
}
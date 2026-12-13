package common.emergencias;

import cartago.*;
import java.util.HashMap;
import java.util.Map;

public class CentroDeEmergencias extends Artifact {
    //Codigo correcto, unicamente hubo cambios en los nombres de los archivos .asl para que al ejecutar coja correctamente los agentes.
    
    private static class Incidente {
        String id;
        String tipo;
        String ubicacion;
        int gravedad;
        String estado;

        Incidente(String id, String tipo, String ubicacion, int gravedad){
            this.id = id;
            this.tipo = tipo;
            this.ubicacion = ubicacion;
            this.gravedad = gravedad;
            this.estado = "ACTIVO";
        }
    }

    private Map<String, Incidente> registroIncidentes;
    private Map<String, String> agentesExtincion;

    void init(){
        registroIncidentes = new HashMap<>();
        agentesExtincion = new LinkedHashMap<>();
        agentesExtincion.put("david","LIBRE");
        defineObsProperty("total_activos", 0);
        defineObsProperty("foco_prioritario", "ninguno", 0);
        defineObsProperty("extincion_libres", 1);

        log("Artefacto CentroDeEmergencias incializado correctamente");
    }

    // Gestión y Priotización de Incendios
    @OPERATION
    void registrarIncidente(String id, String tipo, String ubicacion, int gravedad){
        Incidente inc = new Incidente(id, tipo, ubicacion, gravedad),
        registroIncidentes.put(id, inc);
        log("Incidente registrado: -> ID: " + id + " | Tipo: " + tipo + " | Ubicación: " + ubicacion + " | Gravedad: " + gravedad);
        signal("nuevo_incidente_registrado", id, gravedad);
        recalcularEstadoGlobal();
    }
    


    
    

}

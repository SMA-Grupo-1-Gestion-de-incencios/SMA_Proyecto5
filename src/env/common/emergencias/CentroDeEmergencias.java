package common.emergencias;

import cartago.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
        agentesExtincion.put("extincionB","LIBRE");
        agentesExtincion.put("extincionC","LIBRE");
        defineObsProperty("total_activos", 0);
        defineObsProperty("foco_prioritario", "ninguno", 0);
        defineObsProperty("extincion_libres", 2);

        log("Artefacto CentroDeEmergencias incializado correctamente");
    }

    // --- Gestión y Priotización de Incendios ---
    @OPERATION
    void registrarIncidente(String id, String tipo, String ubicacion, int gravedad){
        Incidente inc = new Incidente(id, tipo, ubicacion, gravedad);
        registroIncidentes.put(id, inc);
        log("Incidente registrado: -> ID: " + id + " | Tipo: " + tipo + " | Ubicación: " + ubicacion + " | Gravedad: " + gravedad);
        signal("nuevo_incidente_registrado", id, gravedad);
        recalcularEstadoGlobal();
    }

    @OPERATION
    void actualizarEstado(String id, String nuevoEstado){
        Incidente inc = registroIncidentes.get(id);
        if (inc != null){
            inc.estado = nuevoEstado;
            log("Estado actualizado -> ID " + id + " pasa a " + nuevoEstado);
            recalcularEstadoGlobal();
        } else {
            failed("No existe el incidente con ID: " + id);
        }
    }

    @OPERATION
    void consultarEstado(String id, OpFeedbackParam<String> estadoOut){
        Incidente inc = registroIncidentes.get(id);
        estadoOut.set(inc != null ? inc.estado : "DESCONOCIDO");
    }

    // --- Registro y adjudicación de agentes de extinción ---

    // Da de alta a nuevos agentes de extinción 
    @OPERATION
    void registrarAgenteExtincion(String nombreAgente) {
        if (!agentesExtincion.containsKey(nombreAgente)) {
            agentesExtincion.put(nombreAgente, "LIBRE");
            log("Agente de extinción registrado como LIBRE: " + nombreAgente);
            actualizarContadorLibres();
        }
    }

    // Busca un agente libre y le asigna una casilla (x,y) y devuelve su nombre 
    @OPERATION
    void adjudicarAgente(int x, int y, OpFeedbackParam<String> agenteAsignado){
        String casilla = "(" + x + "," + y + ")";

        for (Map.Entry<String, String> entry : agentesExtincion.entrySet()) {
            if (entry.getValue().equals("LIBRE")) {
                String agente = entry.getKey();
                agentesExtincion.put(agente, casilla);
                agenteAsignado.set(agente);
                log("Adjudicada casilla " + casilla + " al agente " + agente);
                actualizarContadorLibres();
                return;
            }
        }

        agenteAsignado.set("NINGUNO");
        log("Aviso: No hay agentes libres de extinción para la casilla " + casilla);
    }

    // Marca el agente como libre cuando comunica "extinguido"
    @OPERATION
    void liberaAgente(String nombreAgente){
        if (agentesExtincion.containsKey(nombreAgente)){
            String casillaAnterior = agentesExtincion.get(nombreAgente);
            agentesExtincion.put(nombreAgente, "LIBRE");
            log("Agente " + nombreAgente + " liberado de la casilla " + casillaAnterior);
            actualizarContadorLibres();
        } else {
            log("Aviso: Se intentó liberar a un agente no registrado: " + nombreAgente);
        }
    }

    // --- Internos de actualización de propiedades observables ---
    private void recalcularEstadoGlobal(){
        int activos = 0;
        String idPrioritario = "ninguno";
        int maxGravedad = -1;

        for (Incidente inc : registroIncidentes.values()){
            if (!inc.estado.equals("CONTROLADO")){
                activos++;
                if (inc.gravedad > maxGravedad){
                    maxGravedad = inc.gravedad;
                    idPrioritario = inc.id;
                }
            }
        }

        updateObsProperty("total_activos", activos);
        if (maxGravedad == -1){
            updateObsProperty("foco_prioritario", "ninguno", 0);
        } else {
            updateObsProperty("foco_prioritario", idPrioritario, maxGravedad);
        }
    }

    private void actualizarContadorLibres(){
        int libres = 0;
        for (String estado : agentesExtincion.values()){
            if(estado.equals("LIBRE")){
                libres++;
            }
        }
        updateObsProperty("extincion_libres", libres);
    }

}

// CArtAgO artifact code for project proyectoSMA

package extinguir;

import cartago.*;

@ARTIFACT_INFO(outports = {
    @OUTPORT(name = "focos")
})
public class RecursoExtincion extends Artifact {

    private String agente = null;

    // Método para asignar el recurso al agente que ha ganado la subasta holandesa
    @OPERATION
    void asignar(String agenteA) {
        agente = agenteA;
        log("Recurso de extinción asignado a: " + agente);
    }

    // Método para intentar extinguir su incendio, sólo el agente que ganó podrá usarlo
    @OPERATION
    void extinguir(int x, int y) {
        String solicitante = getCurrentOpAgentId().getAgentName();
        if (agente != null && solicitante.equals(agente)) {
            try {
                execLinkedOp("focos", "extinguirIncendio", x, y);
                log("Incendio en (" + x + "," + y + ") extinguido por " + agente);
                agente = null; // Se vacía el agente para la siguiente subasta
            } catch (Exception e) {
                failed("Error al extinguir incendio: " + e.getMessage());
            }
        } else {
            log("Acceso denegado: " + solicitante + " no tiene asignado el recurso (asignado a: " + agente + ")");
        }
    }
}
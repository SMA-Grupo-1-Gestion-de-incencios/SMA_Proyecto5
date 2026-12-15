// CArtAgO artifact code for project proyectoSMA

package extinguir;

import cartago.*;

public class RecursoExtincion extends Artifact {

	private AgentId agente = null;

	// Método para asignar el recurso al agente que ha ganado la subasta holandesa
	@OPERATION
	void asignar(AgentId agenteA) {
		agente = agenteA;
	}


	// Método para intentar extinguir su incendio, sólo el agente que ganó podrá usarlo
	@OPERATION
	void extinguir(int x, int y) {
		if(getCurrentOpAgentId().equals(agente)){
			try {
				execLinkedOp(
					lookupArtifact("Incendios"),
					"extinguirIncendio", x, y
				);
				agente = null; // Se vacía el agente para la siguiente subasta

			} catch (Exception e) {
				failed(e.getMessage());
			}
		}
	}

}


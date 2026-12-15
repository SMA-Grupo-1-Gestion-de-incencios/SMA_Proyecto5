// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;

public class ValorMaterial extends Artifact {

    private Integer[][] mapa = null;

    // Generar el mapa de valores materiales. Cada casilla vale
    // un valor aleatorio, pero si es urbana, se multiplica por 3
	void init(){
        OpFeedbackParam<Integer> resultado = new OpFeedbackParam<>();
        execLinkedOp(artifactId, "get_tamano", resultado);
        Integer tamano = resultado.get();

        mapa = new Integer[tamano][tamano];

        Random rand = new Random();

        for(int i=0; i<tamano; i++)
            for(int j=0; j<tamano; j++){
                OpFeedbackParam<String> resultado = new OpFeedbackParam<>();
                execLinkedOp(artifactId, "get_tipo_casilla", i, j, resultado);
                String tipo = resultado.get();

                mapa[i][j] = rand.nextInt(30);

                if(tipo == "urbano"){
                    mapa[i][j] = mapa[i][j]*3;
                }
            }
    }

    @OPERATION
    // Obtener el valor material de una casilla
    void get_valor(int i, int j, OpFeedbackParam<Integer> newValueArg) {
		newValueArg.set(mapa[i][j]);
	}
}


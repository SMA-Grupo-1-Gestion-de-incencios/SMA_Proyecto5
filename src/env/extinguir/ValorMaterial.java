// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;

@ARTIFACT_INFO(outports = {
    @OUTPORT(name = "mapa")
})
public class ValorMaterial extends Artifact {

    private Integer[][] mapa = null;

    void init() {
        // El enlace con 'mapa' se realiza tras crear el artefacto
    }
    

    // Generar el mapa de valores materiales. Cada casilla vale
    // un valor aleatorio, pero si es urbana, se multiplica por 3.
    @OPERATION
    void generar_valores() {
        try {
            OpFeedbackParam<Integer> resTam = new OpFeedbackParam<>();
            execLinkedOp("mapa", "get_tamano", resTam);
            int tamano = resTam.get();

            mapa = new Integer[tamano][tamano];
            Random rand = new Random();

            for (int i = 0; i < tamano; i++) {
                for (int j = 0; j < tamano; j++) {
                    OpFeedbackParam<String> resTipo = new OpFeedbackParam<>();
                    execLinkedOp("mapa", "get_tipo_casilla", i, j, resTipo);
                    String tipo = resTipo.get();

                    mapa[i][j] = rand.nextInt(30);
                    if ("urbano".equals(tipo)) {
                        mapa[i][j] = mapa[i][j] * 3;
                    }
                }
            }
        } catch (Exception e) {
            failed("Error al generar valores materiales: " + e.getMessage());
        }
    }

    @OPERATION
    // Obtener el valor material de una casilla
    void get_valor(int i, int j, OpFeedbackParam<Integer> newValueArg) {
        if (mapa == null) {
            generar_valores();
        }
        if (mapa != null) {
            newValueArg.set(mapa[i][j]);
        }
    }
}
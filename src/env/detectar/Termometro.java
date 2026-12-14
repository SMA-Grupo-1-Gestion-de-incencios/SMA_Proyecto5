package detectar;

import cartago.*;
import java.util.Random;

public class Termometro extends Artifact{

    private boolean activo = false;

    void init(int tamano){
        
        int[][] matriz = new int[tamano][tamano]; // Se inicializa todo a 0
        Random rand = new Random();
        for(int i = 0; i < tamano; i++){
            for(int j = 0; j < tamano; j++){
                // De forma aleatoria se decide dónde y cuánta Temperatura hay en cada casilla
                if(rand.nextBoolean()){ // Si va a haber Temperatura,...
                    // ...inicialmente habrá entre 1 y 30 grados centigrados.
                    matriz[i][j] = rand.nextInt(1, 30);
                }
            }
        }

        defineObsProperty("temperatura", (Object) matriz);
        activo = true; // Indicamos que el sistema está activo
        execInternalOp("actualizarTemperatura");
    }

    //Metodo para obtener los grados centigrados en una posicion
    @OPERATION
    void get_grados_temperatura(int i, int j, OpFeedbackParam<Integer> newValueArg){
        ObsProperty prop = getObsProperty("temperatura");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        if((i >= 0 && i < tam) && (j >= 0 && j < tam)){
            newValueArg.set(matriz[i][j]);
        } else{
            // Lanza el fallo hacia el agente con un mensaje y un término de error
            failed("Posición fuera del rango de la matriz", "error_posicion");
            return; //Hacer return tras failed()
        }

    }

    //Metodo para actualizar la temperatura de forma aeatoria cada cierto tiempo
    @INTERNAL_OPERATION
    void actualizarTemperatura(){
        
        ObsProperty prop = getObsProperty("temperatura");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        Random rand = new Random();

        while(activo){
            for(int i=0; i<tam; i++){
                for(int j = 0; j<tam; j++){
                    await_time(12000);
                    //Pongo una temperatura entre 1 y 30 grados en una posicion aleatoria
                    matriz[i][j] = rand.nextInt(1,30);
                }
            }
        }

        prop.updateValue((Object) matriz);
        // Se espera un tiempo antes de actualizar nuevamente
        try {
            Thread.sleep(5000); // Espera de 5 segundos
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

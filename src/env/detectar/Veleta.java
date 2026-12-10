package detectar;

import cartago.*;
import java.util.Random;

public class Veleta extends Artifact {

    private boolean activo = false;

    void init(int tamano){
        
        int[][] matriz = new int[tamano][tamano]; // Se inicializa todo a 0
        Random rand = new Random();
        for(int i = 0; i < tamano; i++){
            for(int j = 0; j < tamano; j++){
                // De forma aleatoria se decide dónde y cuánto viento hay en cada casilla
                if(rand.nextBoolean()){ // Si va a haber viento,...
                    // ...inicialmente habrá entre 1 y 9 km/h de viento.
                    matriz[i][j] = rand.nextInt(1, 10);
                }
            }
        }

        defineObsProperty("viento", (Object) matriz);
        activo = true; // Indicamos que el sistema está activo
        execInternalOp("actualizarViento");

    }

    // Método para obtener el número de km/h de viento en una posición
    @OPERATION
    void get_num_viento(int i, int j, OpFeedbackParam<Integer> newValueArg){
        ObsProperty prop = getObsProperty("viento");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        if((i >= 0 && i < tam) && (j >= 0 && j < tam)){
            newValueArg.set(matriz[i][j]);
        } else {
            // Lanza el fallo hacia el agente con un mensaje y un término de error
            failed("Posición fuera del rango de la matriz", "error_posicion");
            return; // Hacer return tras failed()
        }
    }

    //Metodo para actualizar el viento de forma aleatoria cada cierto tiempo
    @INTERNAL_OPERATION
    void actualizarViento(){
        ObsProperty prop = getObsProperty("viento");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        Random rand = new Random();

        while(activo){
            for(int i = 0; i < tam; i++){
                for(int j = 0; j < tam; j++){
                    // De forma aleatoria se decide dónde y cuánto viento hay en cada casilla y se hará cada 12 segundos
                    await_time(12000); // Espera de 12 segundos
                    if(rand.nextBoolean()){ // Si va a haber viento,...
                        // ...inicialmente habrá entre 1 y 9 km/h de viento.
                        matriz[i][j] = rand.nextInt(1, 10);
                    } else {
                        // Si no va a haber viento, se pone a 0
                        matriz[i][j] = 0;
                    }
                }
            }
            defineObsProperty("viento", (Object) matriz);
        }
    }
}

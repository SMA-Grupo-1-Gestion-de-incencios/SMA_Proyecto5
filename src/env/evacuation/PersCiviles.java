// CArtAgO artifact code for project proyectoSMA

package evacuation;

import cartago.*;
import java.util.Random;

public class PersCiviles extends Artifact {

    private boolean activo = false;

    void init(int tamano) {
        int[][] matriz = new int[tamano][tamano]; // Se inicializa todo a 0
        Random rand = new Random();
        for (int i = 0; i < tamano; i++) {
            for (int j = 0; j < tamano; j++) {
                // De forma aleatoria se decide dónde y cuánta gente hay en cada casilla
                if (rand.nextBoolean()) { // Si va a haber personas,...
                    // ...inicialmente habrá entre 1 y 9 civiles.
                    matriz[i][j] = rand.nextInt(1, 10);
                }
            }
        }
        defineObsProperty("civiles", (Object) matriz);
        activo = true; // Indicamos que el sistema está activo
        // Al iniciar este artefacto, se llama a la operación interna
        execInternalOp("actualizarMov");
    }

    // Método para obtener el número de civiles en una posición
    @OPERATION
    void get_num_civiles(int i, int j, OpFeedbackParam<Integer> newValueArg) {
        ObsProperty prop = getObsProperty("civiles");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        if ((i >= 0 && i < tam) && (j >= 0 && j < tam)) {
            newValueArg.set(matriz[i][j]);
        } else {
            // Lanza el fallo hacia el agente con un mensaje y un término de error
            failed("Posición fuera del rango de la matriz", "error_posicion");
            return; // Hacer return tras failed()
        }
    }

    // Método para obtener el número total de civiles
    @OPERATION
    void get_total_civiles(OpFeedbackParam<Integer> newValueArg) {
        ObsProperty prop = getObsProperty("civiles");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        int total = 0;
        for (int i = 0; i < tam; i++) {
            for (int j = 0; j < tam; j++) {
                total += matriz[i][j];
            }
        }
        newValueArg.set(total);
    }

    // Función interna que modifica los valores de las casillas, esto representa
    // el movimiento autónomo de los civiles por el entorno. Cada 5 segundos se
    // modificará la disposición de las personas y se notificará a los agentes.
    @INTERNAL_OPERATION
    void actualizarMov() {
        ObsProperty prop = getObsProperty("civiles");
        int[][] m = (int[][]) prop.getValue();
        int tam = m.length;
        // Instancias el contenedor del parámetro de salida
        OpFeedbackParam<Integer> resultado = new OpFeedbackParam<>();
        // Calculamos el número total de civiles que hay al inicio
        get_total_civiles(resultado);
        int total;
        if (resultado.get() != null) { // Si existe resultado...
            total = resultado.get(); // ... obtenemos el valor total de civiles
        } else { // Algo ha fallado, no hay resultado
            // Forzamos a que haya la misma cantidad de persona que de casillas
            total = tam * tam;
        }

        while (activo) {
            await_time(5000); // Cada 5 segundos
            // Creamos una matriz rellena de 0 (valor por defecto)
            int[][] matriz = new int[tam][tam];
            Random rand = new Random();
            // Mientres que quede gente por moverse...
            while (total > 0) {
                // Seleccionamos una casilla al azar
                int i = rand.nextInt(tam);
                int j = rand.nextInt(tam);
                // Solo rellenamos si la casilla está vacía
                if (matriz[i][j] == 0) {
                    // Genera entre 1 y 9, pero nunca más de lo que queda en 'total'
                    int max = Math.min(9, total);
                    int t = rand.nextInt(1, max + 1);
                    matriz[i][j] = t;
                    total -= t;
                }
            }
            // Actualizamos los valores de la propiedad con la matriz nueva
            prop.updateValue((Object) matriz);
            signal("tick_civiles"); // Notificamos de los cambios
        }
    }

    // Método para desplazar a los civiles de una determinada casilla a otra
    @OPERATION
    void mover_civiles(int i1, int j1, int i2, int j2, OpFeedbackParam<Integer> newValueArg) {
        ObsProperty prop = getObsProperty("civiles");
        int[][] matriz = (int[][]) prop.getValue();
        int tam = matriz.length;
        if ((i1 >= 0 && i1 < tam) && (j1 >= 0 && j1 < tam) && (i2 >= 0 && i2 < tam) && (j2 >= 0 && j2 < tam)) {
            int c = matriz[i1][j1]; // Vemos cuántas personas hay en la 1ª casilla
            matriz[i1][j1] = 0; // Quitamos a esas personas de la casilla
            matriz[i2][j2] += c; // Añadimos los civiles a la 2ª casilla (las movemos)
            prop.updateValue((Object) matriz); // Actualizamos la matriz del artefacto
            newValueArg.set(c); // Devolvemos cuántas personas se han movido
        } else {
            failed("Posición fuera de la matriz", "error_posicion");
            return;
        }
    }

}

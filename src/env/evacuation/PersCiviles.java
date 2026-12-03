// CArtAgO artifact code for project proyectoSMA

package evacuation;

import cartago.*;
import java.util.Random;

public class PersCiviles extends Artifact {

	void init(int tamano) {
		int[][] matriz = new int[tamano][tamano]; //Se inicializa todo a 0
		Random rand = new Random();
		for (int i=0; i < tamano; i++){
			for (int j=0; j < tamano; j++){
				//De forma aleatoria se decide dónde y cuánta gente hay en cada casilla
				if (rand.nextBoolean()) { //Si va a haber personas,...
                    //...inicialmente habrá entre 1 y 9 civiles.
					matriz[i][j] = rand.nextInt(1, 10);
				}
			}
		}
		defineObsProperty("civiles", (Object) matriz);
	}

}


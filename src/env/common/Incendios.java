// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;

public class Incendios extends Artifact {

	void init(int tamano) {
		int[][] matriz = new int[tamano][tamano];
		//Inicialmente no hay incendios, toda la matriz a 0 (valor por defecto)
		defineObsProperty("focos", (Object) matriz);
	}



}


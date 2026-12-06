// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;

public class Incendios extends Artifact {

	void init(int tamano) {
		int[][] matriz = new int[tamano][tamano];
		// Inicialmente no hay incendios, toda la matriz a 0 (valor por defecto)
		defineObsProperty("focos", (Object) matriz);
	}

	// Dada una posición, devolverá las posiciones adyacentes en las que hay incendios
	@OPERATION
	void get_posIncendioAdy(int x, int y, OpFeedbackParam<List<int[]>> newValueArg) {
		ObsProperty prop = getObsProperty("focos");
		int[][] matriz = (int[][]) prop.getValue();
		int tam = matriz.length;

		List<int[]> resultado = new ArrayList<>();
		Queue<int[]> pendientes = new LinkedList<>();
		boolean[][] visitadas = new boolean[tam][tam];

		// Desplazamientos: arriba, abajo, izquierda y derecha
		int[][] direcciones = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

		// Comprobar si la posición inicial contiene un 2 (incendio)
		if (x >= 0 && x < tam && y >= 0 && y < tam && matriz[x][y] == 2) {
			pendientes.add(new int[] { x, y });
			visitadas[x][y] = true;
		}

		// Búsqueda en anchura, queremos encontrar todas las casillas conectadas con la inicial
		while (!pendientes.isEmpty()) {
			int[] actual = pendientes.poll();
			int cx = actual[0];
			int cy = actual[1];
			// Añadir la posición actual al resultado
			resultado.add(new int[] { cx, cy });

			// Explorar las cuatro posiciones adyacentes
			for (int[] dir : direcciones) {
				int nx = cx + dir[0];
				int ny = cy + dir[1];
				if (nx >= 0 && nx < tam && ny >= 0 && ny < tam && // La posición está dentro de la matriz
						!visitadas[nx][ny] && // Aún no se ha visitado esta celda
						matriz[nx][ny] == 2) { // Hay un incendio en la celda
					// Guardamos la posición para investigar más tarde sus adyacentes
					pendientes.add(new int[] { nx, ny });
					// Marcamos la celda como visitada
					visitadas[nx][ny] = true;
				}
			}
		}
		newValueArg.set(resultado);
	}

}

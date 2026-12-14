// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;

public class Incendios extends Artifact {

	private boolean activo = false;

	void init(int tamano) {
		boolean[][] matriz = new boolean[tamano][tamano];
		// Inicialmente no hay incendios, toda la matriz a false (valor por defecto)
		defineObsProperty("focos", (Object) matriz);

		activo = true;

		execInternalOp("generarIncendio");
	}

	@INTERNAL_OPERATION
	void generarIncendio() {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;

		Random rand = new Random();
		while (activo) {
			matriz[rand.nextInt(tam)][rand.nextInt(tam)] = true; // Se genera un incendio en una posición aleatoria
			await_time(10000);
		}
	}

	// Devuelve todas las posiciones en las que hay incendios
	@OPERATION
	void buscar_incendio(OpFeedbackParam<List<int[]>> newValueArg) {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;

		List<int[]> resultado = new ArrayList<>();

		for (int i = 0; i < tam; i++) {
			for (int j = 0; j < tam; j++) {
				if (matriz[i][j]) {
					resultado.add(new int[] { i, j });
				}
			}
		}
		newValueArg.set(resultado);
	}

	// Dada una posición, devolverá las posiciones adyacentes en las que hay
	// incendios
	@OPERATION
	void get_posIncendioAdy(int x, int y, OpFeedbackParam<List<int[]>> newValueArg) {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;

		List<int[]> resultado = new ArrayList<>();
		Queue<int[]> pendientes = new LinkedList<>();
		boolean[][] visitadas = new boolean[tam][tam];

		// Desplazamientos: arriba, abajo, izquierda y derecha (sin diagonales)
		int[][] direcciones = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

		// Comprobar si la posición inicial contiene un incendio
		if (x >= 0 && x < tam && y >= 0 && y < tam && matriz[x][y]) {
			pendientes.add(new int[] { x, y });
			visitadas[x][y] = true;
		}

		// Búsqueda en anchura, queremos encontrar todas las casillas conectadas con la
		// inicial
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
						matriz[nx][ny]) { // Hay un incendio en la celda
					// Guardamos la posición para investigar más tarde sus adyacentes
					pendientes.add(new int[] { nx, ny });
					// Marcamos la celda como visitada
					visitadas[nx][ny] = true;
				}
			}
		}
		newValueArg.set(resultado);
	}

	// Conociendo las posiciones de un incendio, devuelve las posiciones del
	// perímetro asociado
	@OPERATION
	void get_perimetro(List<int[]> incendio, OpFeedbackParam<List<int[]>> newValueArg) {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;

		List<int[]> resultado = new ArrayList<>();
		Queue<int[]> pendientes = new LinkedList<>();
		boolean[][] visitadas = new boolean[tam][tam];

		// Desplazamientos: arriba, abajo, izquierda y derecha (sin diagonales)
		int[][] direcciones = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };

		// Añadimos a pendientes y visitadas las celdas con el incendio
		for (int[] in : incendio) {
			int x = in[0];
			int y = in[1];
			pendientes.add(new int[] { x, y });
			visitadas[x][y] = true;
		}

		// Búsqueda en anchura, queremos encontrar todas las casillas conectadas
		while (!pendientes.isEmpty()) {
			int[] actual = pendientes.poll();
			int cx = actual[0];
			int cy = actual[1];
			// Añadir la posición actual al resultado si no es parte del incendio
			int[] res = new int[] { cx, cy };
			if (!incendio.contains(res)) {
				resultado.add(res);
			}

			// Explorar las cuatro posiciones adyacentes
			for (int[] dir : direcciones) {
				int nx = cx + dir[0];
				int ny = cy + dir[1];
				if (nx >= 0 && nx < tam && ny >= 0 && ny < tam && // La posición está dentro de la matriz
						!visitadas[nx][ny] && // Aún no se ha visitado esta celda
						!matriz[nx][ny]) { // No hay un incendio en la celda, será perímetro
					// Guardamos la posición para investigar más tarde sus adyacentes
					pendientes.add(new int[] { nx, ny });
					// Marcamos la celda como visitada
					visitadas[nx][ny] = true;
				}
			}
		}
		newValueArg.set(resultado);
	}

	// Extinguir un incendio en una posición dada, se realiza desde
	// el artefacto RecursoExtincion, asique va con @LINK
	@LINK
	void extinguirIncendio(int x, int y){
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();

		OpFeedbackParam<List<int[]>> resultado = new OpFeedbackParam<>();

		get_posIncendioAdy(x, y, resultado);

		List<int[]> posiciones = resultado.get();
		
		for(int[] pos : posiciones)
			matriz[pos[0]][pos[1]] = false;
	}

	@OPERATION
	void consultarIncendio(int x, int y, OpFeedbackParam<Boolean> newValueArg){
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();

		newValueArg.set(matriz[x][y]);
	}

}

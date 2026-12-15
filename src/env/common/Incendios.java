// CArtAgO artifact code for project proyectoSMA

package common;

import cartago.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;
import jason.NoValueException;
import jason.asSyntax.*;

public class Incendios extends Artifact {

	private boolean activo = false;

	void init(int tamano) {
		boolean[][] matriz = new boolean[tamano][tamano];
		// Inicialmente no hay incendios, toda la matriz a false (valor por defecto)
		defineObsProperty("focos", (Object) matriz);

		activo = true;

		execInternalOp("generarIncendio");
		execInternalOp("propagarIncendio");
	}

	// ---- PARTE JUANJO ----
	@INTERNAL_OPERATION
	void generarIncendio() {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;

		Random rand = new Random();
		await_time(3000);

		while (activo) {
			int x = rand.nextInt(tam);
			int y = rand.nextInt(tam);
			if (!matriz[x][y]) { // Solo generar un incendio si no hay uno ya
				matriz[x][y] = true;
				prop.updateValue((Object) matriz);
				log("Nuevo incendio generado en posición: (" + x + ", " + y + ")");
			}
			await_time(10000);
		}
	}

	@INTERNAL_OPERATION
	void propagarIncendio() {
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();
		int tam = matriz.length;
		int [][] dirs = { {-1,0}, {1,0}, {0,-1}, {0,1} }; // Arriba, Abajo, Izquierda, Derecha
		Random rand = new Random();

		while (activo) {
			await_time(15000); // Esperar 15 segundos antes de propagar
			List<int[]> nuevos = new ArrayList<>();

			for(int x = 0; x < tam; x++){
				for (int y = 0; y < tam; y++){
					if (matriz[x][y]){
						int [] d = dirs[rand.nextInt(4)];
						int nx = x + d[0];
						int ny = y + d[1];
						if (nx >= 0 && nx < tam && ny >= 0 && ny < tam && !matriz[nx][ny]){
							nuevos.add(new int[]{nx, ny});
						}
					}
				}
			}
			for (int[] p : nuevos){
				if (!matriz[p[0]][p[1]]) {
					matriz[p[0]][p[1]] = true;
					signal("incendio_propagado", p[0], p[1]);
					log("Incendio propagado a posición: (" + p[0] + ", " + p[1] + ")");
				}
			}
			if (!nuevos.isEmpty()) {
				prop.updateValue((Object) matriz);
			}
		}
	}
	// -----------------------

	// Convierte una lista de coordenadas Java en una lista Jason.
	private ListTerm convertirAListaJason(List<int[]> coordenadas) {
		ListTerm listaJason = new ListTermImpl();
		for (int[] coordenada : coordenadas) {
			ListTerm posicion = new ListTermImpl();
			posicion.add(new NumberTermImpl(coordenada[0]));
			posicion.add(new NumberTermImpl(coordenada[1]));
			listaJason.add(posicion);
		}
		return listaJason;
	}

	// Convierte una lista Jason en una lista de coordenadas Java.
	private List<int[]> convertirAListaJava(Term termino) {
		List<int[]> coordenadas = new ArrayList<>();
		ListTerm lista = (ListTerm) termino;
		try {
			for (Term elemento : lista) {
				ListTerm posicion = (ListTerm) elemento;
				int x = (int) ((NumberTerm) posicion.get(0)).solve();
				int y = (int) ((NumberTerm) posicion.get(1)).solve();
				coordenadas.add(new int[] { x, y });
			}
		} catch (NoValueException e) {
			throw new IllegalArgumentException("Coordenadas no válidas", e);
		}
		return coordenadas;
	}

	// ---- Parte Juanjo buscar_incendio ----
	@OPERATION
	void buscar_incendio(OpFeedbackParam<Term> newValueArg){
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
		newValueArg.set(convertirAListaJason(resultado));
	}
	// ---- Fin Parte Juanjo buscar_incendio ----

	// Dada una posición, devolverá las posiciones adyacentes en las que hay incendios
	@OPERATION
	void get_posIncendioAdy(int x, int y, OpFeedbackParam<Term> newValueArg) {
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
						matriz[nx][ny]) { // Hay un incendio en la celda
					// Guardamos la posición para investigar más tarde sus adyacentes
					pendientes.add(new int[] { nx, ny });
					// Marcamos la celda como visitada
					visitadas[nx][ny] = true;
				}
			}
		}
		newValueArg.set(convertirAListaJason(resultado));
	}

	// Conociendo las posiciones de un incendio, devuelve las posiciones del perímetro asociado
	@OPERATION
	void get_perimetro(Object[] incendioArray, OpFeedbackParam<Term> newValueArg) {
		List<int[]> incendio = new ArrayList<>();
		for (Object elemento : incendioArray) {
			Object[] posicion = (Object[]) elemento;
			int x = ((Number) posicion[0]).intValue();
			int y = ((Number) posicion[1]).intValue();
			incendio.add(new int[]{x, y});
		}
		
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
		newValueArg.set(convertirAListaJason(resultado));
	}

	// Extinguir un incendio en una posición dada, se realiza desde
	// el artefacto RecursoExtincion, asique va con @LINK
	@LINK
	void extinguirIncendio(int x, int y){
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();

		OpFeedbackParam<Term> resultado = new OpFeedbackParam<>();

		get_posIncendioAdy(x, y, resultado);

		List<int[]> posiciones = convertirAListaJava(resultado.get());

		for(int[] pos : posiciones)
			matriz[pos[0]][pos[1]] = false;

		prop.updateValue((Object) matriz);
		signal("incendio_extinguido", x, y);
		log("Incendio extinguido en posición: (" + x + ", " + y + ")");
	}

	@OPERATION
	void consultarIncendio(int x, int y, OpFeedbackParam<Boolean> newValueArg){
		ObsProperty prop = getObsProperty("focos");
		boolean[][] matriz = (boolean[][]) prop.getValue();

		newValueArg.set(matriz[x][y]);
	}

}
// Agent Subastador in project proyectoSMA

/*
Este rol es el encargado de hacer la subasta del recurso de Extinción, su trabajo se ve así:
- Cada 5 segundos, comunicar a los CoorExtincion que se realiza una
  subasta
- Publicar el precio actual
- Si alguien se ofrece, dárle el recurso de extinción al primero
- Si no, bajar el precio y repetir hasta llegar a 0
*/


/* Initial beliefs and rules */

coste_inicial(100).
coste(100).
min_coste(0).
bajada(5).

/* Objetivos iniciales */

!start.

/* Protocolos */

+!start <-
    .print("Subastador iniciado");
    !enlazar_artefactos_extincion;
    !cicloSubastas.


+!cicloSubastas <-
    !iniciarSubasta;
    .wait(5000);
    !cicloSubastas.


+!iniciarSubasta : coste_inicial(P) <-
    .abolish(ganador(_));
    -+coste(P);
    +subasta_activa;

    .broadcast(tell, subastar);
    .wait(500);

    !subasta.


+!subasta : subasta_activa & coste(P) <-
    .broadcast(tell, valorSubasta(P));
    .wait(500);
    !bajar;
    !subasta.


+!subasta : not subasta_activa.

+!enlazar_artefactos_extincion : true <-
    joinWorkspace("/main/w", _);

    ?focused(_, valorMaterial, IdValor);
    ?focused(_, mapa, IdMapa);
    linkArtifacts(IdValor, "mapa", IdMapa);

    ?focused(_, recursoExtincion, IdRecurso);
    ?focused(_, focos, IdFocos);
    linkArtifacts(IdRecurso, "focos", IdFocos).

+!bajar : subasta_activa & coste(P)
          & bajada(S) & min_coste(M) <-
    if (P - S >= M) {
        -+coste(P - S);
    } else {
        -subasta_activa;
        .broadcast(tell, termina);
        .print("Subasta sin ganador");
    }.


+!bajar : not subasta_activa.


@accept[atomic]
+pujar[source(Agente)] : subasta_activa & coste(P) <-
    -subasta_activa;
    -pujar[source(Agente)];

    +ganador(Agente);

    ?focused(_, recursoExtincion, IdRecurso);
    asignar(Agente)[artifact_id(IdRecurso)];

    .send(Agente, tell, asignar);
    .broadcast(tell, termina);

    .print("Ganador: ", Agente, " con coste: ", P).


// Ignorar pujas cuando no hay una subasta activa
+pujar[source(Agente)] : not subasta_activa <-
    -pujar[source(Agente)].


+!subastar : true <-
    .print("[Moise - subastar] Subastador operativo y gestionando rondas de extinción.").

+!asignar : true <-
    .print("[Moise - asignar] Asignación del recurso de extinción gestionada mediante subasta.").
    
+!extinguir : true <-
    .print("[Moise - extinguir] Operativo para la extinción de incendios.").

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
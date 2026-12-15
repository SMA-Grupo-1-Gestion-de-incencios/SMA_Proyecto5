// Agente que representa a todos los agentes involucrados en la evacuación

/* Initial beliefs and rules */
disponible("si"). //Al principio todos los agentes están disponibles.
nPersonasEvacuadas(0). //Inicialmente no se ha evacuado a nadie.

/* Initial goals */

!start.

/* Plans */
// --- Planes adicionales, fuera de misiones ---
+!posicion_inicial <- 
    map::get_tamano(Tam);
    +tamano_mapa(Tam); //Los agentes conocen las dimensiones del mapa
    //Generamos números enteros del 0 a Tam-1 
    X = math.floor(math.random(Tam));
    Y = math.floor(math.random(Tam));
    .print("Posición inicial: (",X,", ",Y,")");
    +estaEn(X,Y). //Cada agente está en una posición aleatorea al inicio

+!commitPerimetrar <-
    .print("Me comprometo con la misión de perimetrar...");
    commitMission(mPerimetrar)[artifact_id(esquema_g3)]. //Conocemos el nombre de la misión y del esquema

+!commitEvacuar <-
    .print("Me comprometo con la misión de evacuar...");
    commitMission(mEvacuar)[artifact_id(esquema_g3)].


// --- Misión Comunicación Inicial ---
+cfp(Id, evacuar_zona(X1,Y1))[source(Iniciador)] : disponible("si") <-
    //Guardamos el Id e Iniciador de la comunicación para usarlo más tarde
    +comunicacion(Id, Iniciador);
    ?estaEn(X2,Y2); //Consultamos dónde está el agente
    map::distancia_tiempo(X1,Y1,X2,Y2, D, _);
    .print("Agente disponible para evacuar_zona(",X1,",",Y1,"). Distancia: ",D);
    .send(Iniciador, tell, propose(Id, D)).

+cfp(Id, Tarea)[source(Iniciador)] : disponible("no") <-
    .print("Agente NO disponible para ", Tarea);
    .send(Iniciador, tell, refuse(Id)).

+reject_proposal(Id)[source(Iniciador)] <-
    .print("La propuesta para ", Id, " fue rechazada. Sigo disponible.");
    -cfp(Id, _)[source(Iniciador)]. //Limpiamos las creencias

+accept_proposal(Id, X,Y) [source(Iniciador)]<-
    .print("La propuesta para ", Id, " fue aceptada. Ya no estoy disponible.");
    -+zonaAevacuar(X,Y); //Actualizamos la zona a evacuar
    -+disponible("no"); //Actualizamos la disponibilidad del agente
    -+elegidoPara(Id);
    !commitPerimetrar.
    

// --- Misión Perimetrar ---
+!desplazarse <- 
    ?estaEn(X1,Y1);
    ?zonaAevacuar(X2,Y2);
    map::distancia_tiempo(X1,Y1,X2,Y2,_,T);
    .print("Tardaré en desplazarme ",T/1000," segundos");
    .wait(T);
    -+estaEn(X2,Y2);
    .print("Acabo de llegar a la posición (",X2,",",Y2,")").

+!calcular_perimetro <-
    ?estaEn(X,Y);
    fi::get_posIncendioAdy(X,Y, Foco);
    //Foco = [[5,5],[5,4],[4,5],[5,6],[5,3]];
    .print("La extensión del incendio es: ",Foco);
    -+incendio(Foco);
    fi::get_perimetro(Foco, Perimetro);
    //Perimetro = [[5,2],[4,3],[4,4],[3,5],[4,6],[5,7],[6,3],[6,4],[6,5],[6,6]];
    .print("El perímetro asociado será: ", Perimetro);
    -+perimetro(Perimetro);
    !commitEvacuar.


// --- Misión Evacuar ---
+!rescatar <-
    .print("...Rescatando civiles del incendio...");
    ?incendio(F);
    ?perimetro(P);
    !sacarCiviles(F, P).

+!alejar <-
    .print("...Alejando civiles del incendio...");
    ?perimetro(P);
    // Esta función calcula las casillas adyacentes de una lista de celdas, el resultado es
    // otra lista de casillas sin incendio y sin las posiciones de la primera lista.
    fi::get_perimetro(P, Seguro);
    //Seguro = [[2,5],[3,3],[3,4],[3,6],[4,2],[4,7],[5,1],[5,8],[6,2],[6,7],[7,3],[7,4],[7,5],[7,6]];
    !sacarCiviles(P, Seguro).

// La segunda lista es la zona que rodea a la primera (siendo posiciones de una matriz),
// por lo que siempre tendrá igual o superior longitud que la primera lista.
+!sacarCiviles([],_) <- true. //No hacemos nada
+!sacarCiviles([[X1,Y1]|F], [[X2,Y2]|P]) <- 
    pc::mover_civiles(X1,Y1, X2,Y2, Npersonas);
    ?nPersonasEvacuadas(N);
    Np = N + Npersonas;
    -+nPersonasEvacuadas(Np);
    !sacarCiviles(F,P).

+!asegurar_perimetro <-
    .print("...Asegurando el perímetro...");
    ?zonaAevacuar(X,Y);
    fi::consultarIncendio(X,Y, Apagado);
    !comprobar_fuego(Apagado).

// Entendemos que con mirar la posición a evacuar sabremos si el incendio sigue activo
+!comprobar_fuego(true) <-
    // Reutilizamos los planes que hemos definido antes
    .wait(2000); //Tiempo para evacuar a los civiles
    !rescatar;
    !alejar;
    // Llamada recursiva para crear un bucle
    ?zonaAevacuar(X,Y);
    fi::consultarIncendio(X,Y, Apagado);
    !comprobar_fuego(Apagado).
+!comprobar_fuego(false) <- // Cuando el incendio finaliza
    .print("Se ha apagado el incendio de la zona (",X,",",Y,")").


// --- Misión Comunicación Final ---
+!finalizar_evacuacion : elegidoPara(Id) & comunicacion(Id, Iniciador) <-
    ?nPersonasEvacuadas(N);
    ?zonaAevacuar(X,Y);
    .print("El incendio ",Id," ha finalizado. He evacuado a ",N," personas");
    .send(Iniciador, tell, inform_result(Id, N, X,Y));
    -+disponible("si");
    .print("Vuelvo a estar disponible para más evacuaciones");
    //Reiniciamos el contador de personas evacuadas y borramos la información de la comunicación
    -+nPersonasEvacuadas(0);
    -comunicacion(Id, Iniciador).

+!finalizar_evacuacion : comunicacion(Id, Iniciador) <-
    .print("El incendio ",Id," ha finalizado, pero yo no he trabajado en él");
    .send(Iniciador, tell, inform_done(Id)).


+!start : true
    <- .print("Agente con rol coordinador de evacuación.");
       .date(Y,M,D); .time(H,Min,Sec,MilSec); // get current date & time
       +started(Y,M,D,H,Min,Sec);             // add a new belief
       !posicion_inicial.

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }

// uncomment the include below to have an agent compliant with its organisation
{ include("$moise/asl/org-obedient.asl") }

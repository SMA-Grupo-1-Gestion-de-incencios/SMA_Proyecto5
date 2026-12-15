// Aquí se desarrollará el agente para llevar a cabo el rol Coordinador de Emergencias:
/* DESCRIPCIÓN FUNCIONAL:
    - Agente encargado de la dirección centralizada y coordinación global de la emergencia. Participará en los tres grupos 
    (del esquema de la organización) Moise: Detectar, Extinguir y Evacuar.
    - Recibe alertas de focos de incencio y cambios meteorológicos provenientes del Supervisor de Vigilancia.
    - Recibe cambios en las propiedades observables del artefacto CentroDeEmergencias
    - Recibe confirmaciones de estado y disponibilidad operativa.
    - Registra y estructura cada incidente en el artefacto 'CentroDeEmergencias'
    - Ejecuta las metas como "Avisar" y "Planear" y los esquemas de Extinción como "Apagar" y "Evacuar"
    - Distribuye órdenes hacia el Gestor de Extinción y Coordinador de Evacuación para minimizar daños globales y tiempo de respuesta.
*/

/* Initial beliefs and rules */

 coordinador_jefe(emergenciaA).

/* Initial goals */

!start.


/* Plans */

/* ARRANQUE Y CONEXIÓN AL ARTEFACTO PROPIO */
+!start : true
    <- .my_name(Yo);
        !conectar_centro_emergencias;
       if (coordinador_jefe(Yo)){
        .print("[",Yo,"] Iniciado como Coordinador principal 112.");
       } else{
        ?coordinador_jefe(Jefe);
        .print("[",Yo,"] Iniciado como Coordinador Auxiliar.");
        !iniciar_suscripcion(Jefe,alertas_emergencia);
       }.
        //Así busco y hago focus a mi artefacto cuando exista en el workspace
+!conectar_centro_emergencias : focused(_, centro_emergencias, ArtefactoId)
    <- +artefacto_centro(ArtefactoId);
        .print("Conectado al artefacto CentroDeEmergencias.").

        //Evita que el agente falle en caso de no estar creado en el .jcm
-!conectar_centro_emergencias
    <- .print("Aviso: Artefacto 'centro_emergencias' aún no instanciado (modo espera).").

// ### PARTE PROTOCOLO FIPA SUBSCRIBE ###
// --- INICIADOR EMERGENCIA B / C ENVIA SOLICITUD ---
+!iniciar_suscripcion(Jefe, TipoAlerta)
    <- .print("[FIPA-Subscribe] Enviando 'subscribe' a ", Jefe, " sobre: ", TipoAlerta);
        .send(Jefe, tell, subscribe(TipoAlerta)).

// --- PARTICIPE EMERGENCIA A ---
+subscribe(alertas_emergencia)[source(Agente)] : .my_name(Yo) & coordinador_jefe(Yo) & not suscriptor(Agente,alertas_emergencia)
    <- +suscriptor(Agente, alertas_emergencia);
        .print("[FIPA-Subscribe] Aceptando suscripción de ", Agente, " para alertas_emergencia");
        .send(Agente, tell, agree(subscribe(alertas_emergencia))).
    
+subscribe(TipoAlerta)[source(Agente)] : .my_name(Yo) & coordinador_jefe(Yo) & TipoAlerta \== alertas_emergencia
    <- .print("[FIPA-Subscribe] Rechazando suscripción de ", Agente, " (Tipo de alerta no soportado: ", TipoAlerta, ")");
        .send(Agente, tell, refuse(subscribe(TipoAlerta), tipoalerta_no_valido)).

// --- INICIADOR RESPUESTAS DE PROTOCOLO ---
+agree(subscribe(TipoAlerta))[source(Jefe)]
    <-  +suscrito_a(Jefe,TipoAlerta);
        .print("[FIPA-Subscribe] Suscripción confirmada por ", Jefe, " (", TipoAlerta, ").").

+refuse(subscribe(TipoAlerta), Motivo)[source(Jefe)]
    <- .print("[FIPA-Subscribe] Suscripción rechazada por ", Jefe, ". Motivo: ", Motivo).

// --- PARTICIPANTE EMERGENCIA A, DIFUSION DE NOTIFICACIONES ---
+!notificar_suscriptores(Evento) : .my_name(Yo) & coordinador_jefe(Yo)
    <- for (suscriptor(Agente, alertas_emergencia)){
        .print("[FIPA-Subscribe] Enviando 'inform' a ", Agente, ": ", Evento);
        .send(Agente, tell, inform(alertas_emergencia, Evento));
    }.

// --- INICIADOR RECEPCIÓN DE NOTIFICACIONES DEL COOR JEFE ---
+inform(alertas_emergencia, incendio(Id, Tipo, Ubicacion, Gravedad, X, Y))[source(Jefe)]
    <- +incendio(Id, Tipo, Ubicacion, Gravedad);
        .print("[FIPA-Subscribe] Recibido 'inform' de ", Jefe, ": Foco ", Id, " (", Tipo, ") en ", Ubicacion, " [Gravedad: ", Gravedad, "]");
        if (.my_name(emergenciaB)){
            +zonaAevacuar(X,Y);
        }
        if (.my_name(emergenciaC)){
            !adjudicar_zona_extincion(X, Y);
        }.

+inform(alertas_emergencia, cierre_emergencia(Id))[source(Jefe)]
    <- -incendio(Id, _, _, _);
        .print("[FIPA-Subscribe] Recibido cierre del foco ", Id, " desde ", Jefe).

// --- INICIADOR -> PARTICIPANTE, CANCELACIÓN DE SUSCRIPCIÓN ---
+!cancelar_suscripcion(Jefe, TipoAlerta) : suscrito_a(Jefe, TipoAlerta)
    <- .send(Jefe, tell, cancel(subscribe(TipoAlerta)));
        -suscrito_a(Jefe, TipoAlerta);
        .print("[FIPA-Subscribe] Cancelación enviada a ", Jefe, " para ", TipoAlerta).

+cancel(subscribe(TipoAlerta))[source(Agente)] : suscriptor(Agente, TipoAlerta)
    <- -suscriptor(Agente, TipoAlerta);
        .send(Agente, tell, inform_done(cancel(subscribe(TipoAlerta))));
        .print("[FIPA-Subscribe] Subscripción de ", Agente, " cancelada correctamente.").

/* --- Registro interno y reacción a propiedades observables del artefacto --- */
+!registrar_nuevo_foco(Id, Tipo, Ubicacion, Gravedad, X, Y) : artefacto_centro(ArtefactoId)
    <- +incendio(Id, Tipo, Ubicacion, Gravedad);
    registrarIncidente(Id, Tipo, Ubicacion, Gravedad)[artifact_id(ArtefactoId)];
    !notificar_suscriptores(incendio(Id, Tipo, Ubicacion, Gravedad, X, Y)).

+foco_prioritario(Id, Gravedad)
    <- .print(">>> [CentroDeEmergencias] Foco prioritario actualizado: ", Id, " (Gravedad: ", Gravedad, ")").

/* --- Metas de Moise (org.xml) --- */
// --- Grupo Detectar; Esquema detectarIncendio; Mision planear_contencion;
+!avisar : incendio(Id, Tipo, Ubicacion, Gravedad)
    <- .print("[Moise - avisar] Emitiendo aviso estructurado del foco ", Id, " en ", Ubicacion).
    //!notificar_suscriptores(incendio(Id, Tipo, Ubicacion, Gravedad)).

+!avisar
    <- .print("[Moise - avisar] Sin focos registrado aún; en espera de alertas.").

+!planear : foco_prioritario(Id, Gravedad)
    <- .print("[Moise - planear] Planificando acciones de coordinación para foco prioritario ", Id, " (Gravedad: ", Gravedad, ")").

+!planear
    <- .print("[Moise - planear] Planificando contención con la información disponible.").

// --- Grupo Etinguir; Esquema extincionIncendio; Mision mAdjudicar
+!adjudicar : incendio(Id,Tipo, Ubicacion, Gravedad)
    <- .print("[Moise - adjudicar] Adjudicando zona de extinción para foco ", Id, " en ", Ubicacion).

+!adjudicar
    <- .print("[Moise - adjudicar] En espera de foco para adjudicar extinción.").

+!finalizar : incendio(Id, _, _, _) & artefacto_centro(ArtefactoId)
    <- .print("[Moise - finalizar] Cerrando adjucación de extinción del foco ", Id);
    actualizarEstado(Id, "CONTROLADO")[artifact_id(ArtefactoId)];
    !notificar_suscriptores(cierre_emergencia(Id)).

+!finalizar
    <- .print("[Moise - finalizar] Cierre de adjudicación de extinción completado.").


// --- Misión Comunicación para la evacuación ---
//NOTA PARA RICARDO: esta creencia debes gestionarla tú con la información que tengas. La zona
// a evacuar es una casilla (formato X e Y) en la que hay un incendio que se desea evacuar.
// Al final, esta creencia debe ser algo almacenado en otro momento, no creado a mano.

+!adjudicar_evacuacion : .my_name(emergenciaB) & zonaAevacuar(X,Y)
    <- .random(Id);
    .print("Comienza la comunicación ",Id," para la evacuación de la zona (", X, ",", Y, ").");
    //Conocemos los nombres de los agentes a los que se mandará el mensaje
    .send([evacuadorA, evacuadorB, evacuadorC], tell, cfp(Id, evacuar_zona(X, Y)));
    .wait(2000); //Tiempo para recibir propuestas (2s)
    !evaluar_propuestas(Id, X, Y).

+!adjudicar_evacuacion : .my_name(emergenciaB) & not zonaAevacuar(_,_)
    <- .wait(2000); //Tiempo para recibir propuestas (2s)
    !adjudicar_evacuacion.

+!adjudicar_evacuacion : not .my_name(emergenciaB)
    <- .print("[Moise - adjudicar_evacuacion]. No soy el coordinador de la evacuación. Ignorando la meta adjudicar_evacuacion.").

+propose(Id, D)[source(Participante)] <-
    .print(Participante, " aceptó participar.").

+refuse(Id)[source(Participante)] <-
    .print(Participante, " rechazó participar.").

+!evaluar_propuestas(Id, X, Y) <-
    // Recopilar todas las creencias propose(Id, D) en una lista
    .findall(prop(D, Agente), propose(Id, D)[source(Agente)], Lista);
    !seleccionar_ganador(Id, Lista, X, Y).  

+!seleccionar_ganador(Id, [], _, _) <- .print("Nadie ha participado en la comunicación ", Id).

+!seleccionar_ganador(Id, Lista, X, Y) <-
    // Ordenar de menor a mayor distancia (min selecciona la primera tupla)
    .min(Lista, prop(Distancia, Ganador));
    .print("Ganador para la evacuación ", Id, ": ", Ganador, " por ", Distancia);
    // Aceptar al ganador
    .send(Ganador, tell, accept_proposal(Id, X,Y));
    // Rechazar al resto de propuestas
    for ( .member(prop(_, Perdedor), Lista) & Perdedor \== Ganador ) {
        .send(Perdedor, tell, reject_proposal(Id));
    }.

+inform_result(Id, N, X,Y)[source(Ag)] <-
    .print(Ag," finalizó la evacuación ",Id,". Personas evacuadas: ",N);
    -zonaAevacuar(X,Y). //La zona ya ha sido evacuada, limpiamos las creencias

+inform_done(Id)[source(Ag)] <-
    .print(Ag," no trabajó en la evacución ",Id).


// PARTE JUANJO - DETECTAR Añadir aquí únicamente los planes receptores para el protocolo de vigilancia. Cuando recibáis un foco, podéis llamar a: !registrar_nuevo_foco(Id, Tipo, Ubicacion, Gravedad).
+proxy_incendio(X, Y, Temp, Viento, Lluvia)[source(Supervisor)]
   : .my_name(emergenciaA) & artefacto_centro(ArtId) & not foco_gestionado(X, Y)
   <- +foco_gestionado(X, Y);
      .print("[FIPA-Brokering] Recibido aviso de ", Supervisor, " en (", X, ",", Y, ") | T:", Temp, " V:", Viento, " L:", Lluvia);
      .send(Supervisor, tell, agree_brokering(X, Y));
      Gravedad = math.min(10, math.max(1, math.floor((Temp + Viento - Lluvia) / 4)));
      .concat("foco_", X, "_", Y, IdFoco);
      .concat("(", X, ",", Y, ")", Ubicacion);
      !registrar_nuevo_foco(IdFoco, "rural", Ubicacion, Gravedad, X, Y);
      .send(Supervisor, tell, inform_brokering_ok(X, Y)).

+proxy_incendio(X, Y, _, _, _)[source(Supervisor)]
   : .my_name(emergenciaA) & foco_gestionado(X, Y)
   <- .print("[FIPA-Brokering] Foco (", X, ",", Y, ") ya en gestión. Rechazando duplicado de ", Supervisor);
      .send(Supervisor, tell, refuse_brokering(X, Y, "foco_ya_gestionado")).


// PARTE SERGIO - EXTINGUIR Añadir aquí únicamente los planes de comunicación entre coorEmergencias y coorExtincion.
// Adjudicar una casilla (X, Y) a un agente de extinción libre
+!adjudicar_zona_extincion(X, Y) : artefacto_centro(ArtId)
    <- adjudicarAgente(X, Y, Agente)[artifact_id(ArtId)];
       if (Agente \== "NINGUNO") {
           .print("[Extinción] Enviando adjudicacion(", X, ",", Y, ") a ", Agente);
           .send(Agente, tell, adjudicacion(X, Y));
       } else {
           .print("[Extinción] No hay agentes libres para (", X, ",", Y, ").");
       }.

// Recibir aviso de extinción completada, liberar al agente y enviarle 'finalizar'
+extinguido[source(Agente)] : artefacto_centro(ArtId)
    <- .print("[Extinción] ", Agente, " informa de incendio extinguido. Enviando 'finalizar'.");
       liberarAgente(Agente)[artifact_id(ArtId)];
       .send(Agente, tell, finalizar).


{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
// uncomment the include below to have an agent compliant with its organisation
{ include("$moise/asl/org-obedient.asl") }
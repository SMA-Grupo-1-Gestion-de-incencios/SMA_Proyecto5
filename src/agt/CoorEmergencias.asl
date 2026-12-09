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



/* Initial goals */

!start.

/* Plans */

+!start : true
    <- .print("Coordinador de Emergencias iniciado.");
       .date(Y,M,D); .time(H,Min,Sec,MilSec); // get current date & time
       +started(Y,M,D,H,Min,Sec);      // add a new belief
       !conectar_centro_emergencias;
       !suscribirse_a_vigilancia.

//Así busco y hago focus a mi artefacto cuando exista en el workspace
+!conectar_centro_emergencias 
    <- lookupArtifact("centro_emergencias", ArtefactoId);
    focus(ArtefactoId);
    +artefacto_centro(ArtefactoId);
    .print("Conectado al artefacto CentroDeEmergencias.").

//Evita que el agente falle en caso de no estar creado en el .jcm
-!conectar_centro_emergencias
    <- .print("Aviso: Artefacto 'centro_emergencias' no encontrado aún.").

// --- PARTE PROTOCOLO FIPA SUBSCRIBE ---
// Para buscar agentes que tengan el rol de Supervisor en Moise
+!suscribirse_a_vigilancia
    <- for (play(Agente, supervisor, _)){
        .send(Agente, tell, subscribe(alertas_incendio));
        .print("Suscripción FIPA enviada al supervisor: ", Agente);
    }.

+agree(subscribe(alertas_incendio))[source(Agente)]
    <- .print("Suscripción aceptada por ", Agente).

+refuse(subscribe(alertas_incendio))[source(Agente)]
    <- .print("Suscripción rechazada por ", Agente).

+incendio(Id, Tipo, Ubicacion, Gravedad)[source(Agente)] : artefacto_centro(ArtefactoId)
    <- .print("Alerta recibida de ",Agente, ": Foco ", Id, " (",Tipo,") en ",Ubicacion);
        registrarIncidente(Id, Tipo, Ubicación, Gravedad)[artefacto_id(ArtefactoId)].

+incendio(Id, Tipo, Ubicacion, Gravedad)[source(Agente)] : not artefacto_centro(_)
    <- .print("Alerta recibida de ", Agente, " (sin artefacto) Foco ", Id, " en ", Ubicacion).

// PARTE LUCIA - EVACUAR

// PARTE JUANJO - DETECTAR

// PARTE SERGIO - EXTINGUIR


{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }

// uncomment the include below to have an agent compliant with its organisation
{ include("$moise/asl/org-obedient.asl") }
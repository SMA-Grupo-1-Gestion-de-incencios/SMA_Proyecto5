// Agent coorExtincion in project proyectoSMA

/*
Este rol es el encargado de extinguir incendios, su trabajo se ve así:
- Recibir la asignación de una casilla con incendio (de coorEmergencias)
- Calcular el valor material de esa zona (artefacto valorMaterial)
- Participar en una subasta (de Subastador)
- Si gana, extinguir el incendio (con RecursoExtincion)
- Y después comunicar la extinción para terminar (a coorEmergencias)

*/


/* Initial beliefs and rules */
adjudicado(false). //representa si se le ha asignado una casilla o no
artefacto(false).
subasta(false).

/* Objetivos iniciales */

!start.

//!extinguirIncendio.

/* Protocolos */
+adjudicacion(X,Y)[source(CoorEmergencias)] : adjudicado(false)
// Se me ha adjudicado la casilla (x,y) porque tiene un incendio
<-
    -+adjudicado(true);
    lookupArtifact("ValorMaterial", Id);
    get_valor(X,Y, Valor)[artifact_id(Id)];
    +miValor(Valor).


+subastar[source(Subastador)] 
    : adjudicado(true)
//Empieza una subasta
<-
    -+subasta(true);
    +subastador(Subastador);
    -subastar[source(Subastador)].


+valorSubasta(V)[source(Subastador)]
// Actualmente, el valor de la subasta es v
    : subasta(true) & subastador(Subastador) 
      & miValor(Valor) & Valor >= V
// v es menos que mi valor, así que pujo
<-
    .send(Subastador, tell, pujar);
    -valorSubasta(V)[source(Subastador)].


+valorSubasta(V)[source(Subastador)]
// v es más que mi valor, así que ignoro
<-
    -valorSubasta(V)[source(Subastador)].



+asignar[source(Subastador)]
    : subastador(Subastador) & adjudicado(true)
// He ganado la subasta y se me asigna el artefacto de extincion
<-
    -+artefacto(true);
    -asignar[source(Subastador)];
    !extinguirIncendio.


+termina[source(Subastador)]
    : subastador(Subastador)
// Se termina la subasta porque alguien ha recibido el artefacto
<-
    -+subasta(false);
    -subastador(Subastador);
    -termina[source(Subastador)].





+finalizar[source(CoorEmergencias)]
    : adjudicacion(X,Y)[source(CoorEmergencias)] & miValor(Valor)
// He extinguido el incendio y CoorEmergencias me ha retirado la adjudicacion
<-
    -+adjudicado(false);
    -adjudicacion(X,Y)[source(CoorEmergencias)];
    -miValor(Valor);
    -finalizar[source(CoorEmergencias)].



/* Planes */

+!start : true
    <- .print("hello world.");
       .date(Y,M,D); .time(H,Min,Sec,MilSec); // get current date & time
       +started(Y,M,D,H,Min,Sec).             // add a new belief

+!extinguirIncendio 
    : adjudicado(true) & adjudicacion(X,Y)[source(CoorEmergencias)] & artefacto(true)
<- 
   .print("Como gané la subasta, puedo usar el artefacto de extincion");
   
    lookupArtifact("recursoExtincion", Id);

    extinguir(X, Y)[artifact_id(Id)];

    -+artefacto(false);

    .send(CoorEmergencias, tell, extinguido).

+!extinguir : true <-
    .print("[Moise - extinguir] Operativo para la extinción de incendios.").

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }

// uncomment the include below to have an agent compliant with its organisation
{ include("$moise/asl/org-obedient.asl") }

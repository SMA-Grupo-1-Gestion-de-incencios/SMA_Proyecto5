// Agente que representa a todos los agentes involucrados en la evacuación

/* Initial beliefs and rules */

/* Initial goals */
!supervisar_incendio.

!start.

//Buscar el incendio en el mapa
+!supervisar_incendio <- 
    .print("Supervisando incendio...");
    buscar_incendio;
    !consultar_condiciones.

+!consultar_condiciones <- 
    .print("Consultando temperatura...");
    get_grados_temperatura(Temp);
    .print("Temperatura actual: ", Temp);

    .print("Consultando viento...");
    get_num_viento(Viento);

    .print("Consultando humedad...");
    get_num_lluvia(Lluvia);

    .print("Datos meteorológicos obtenidos: Temperatura: ", Temp, " Viento: ", Viento, " Lluvia: ", Lluvia).



/* Plans */
+!start : true
    <- .print("hello world.");
       .date(Y,M,D); .time(H,Min,Sec,MilSec); // get current date & time
       +started(Y,M,D,H,Min,Sec).             // add a new belief

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }

// uncomment the include below to have an agent compliant with its organisation
{ include("$moise/asl/org-obedient.asl") }
// Meta inicial: arrancar el patrullaje
!supervisar_incendio.

// Bucle de vigilancia con retardo (6 segundos)
+!supervisar_incendio
   <- .wait(6000);
      buscar_incendio(Focos);
      for (.member([X, Y], Focos)) {
         if (not incendio_avisado(X, Y)) {
            +incendio_avisado(X, Y);
            !investigar_y_avisar(X, Y);
         }
      }
      !supervisar_incendio.

// Consultar sensores en (X, Y) y lanzar FIPA-Brokering (proxy)
+!investigar_y_avisar(X, Y)
   <- .print("[Supervisor] Foco detectado en (", X, ",", Y, "). Consultando sensores...");
      get_grados_temperatura(X, Y, Temp);
      get_num_viento(X, Y, Viento);
      get_num_lluvia(X, Y, Lluvia);
      .print("[Supervisor] Clima en (", X, ",", Y, ") -> T:", Temp, " V:", Viento, " L:", Lluvia);
      .print("[FIPA-Brokering] Enviando proxy_incendio a emergenciaA...");
      .send(emergenciaA, tell, proxy_incendio(X, Y, Temp, Viento, Lluvia)).

// Respuestas del Broker (emergenciaA)
+agree_brokering(X, Y)[source(Broker)]
   <- .print("[FIPA-Brokering] ", Broker, " aceptó gestionar el foco en (", X, ",", Y, ").").

+refuse_brokering(X, Y, Motivo)[source(Broker)]
   <- .print("[FIPA-Brokering] ", Broker, " rechazó el foco en (", X, ",", Y, "): ", Motivo).

+inform_brokering_ok(X, Y)[source(Broker)]
   <- .print("[FIPA-Brokering] ", Broker, " confirma tramitación del foco en (", X, ",", Y, ").").

// Si se apaga un foco, lo borramos para poder volver a detectarlo si resurge
+incendio_apagado(X, Y)
   <- -incendio_avisado(X, Y).

// Cumplimiento de metas de la misión encontrar_incendio (Moise)
/* Esto se debe a que debe cumplir los goals que aparecen en org.xml, que está en la misión encontrar_incendio.
    Si no se pone esto, da fallos, porque no detecta que esos goals declarados en la org.xml
*/
// 1. Espera a detectar al menos un foco real en el artefacto 'focos'
+!detectar_incendio
   <- buscar_incendio(Focos);
      if (Focos == []) {
         .wait(2000);
         !detectar_incendio;
      } else {
         .nth(0, Focos, [X, Y]);
         +foco_moise(X, Y);
         .print("[Moise] Meta detectar_incendio cumplida en (", X, ",", Y, ").");
      }.

// 2. Investigan en paralelo los 3 sensores reales en ese foco
+!investigar_temperatura : foco_moise(X, Y)
   <- get_grados_temperatura(X, Y, Temp);
      .print("[Moise] Temperatura investigada en (", X, ",", Y, "): ", Temp, "ºC").

+!investigar_temperatura
   <- get_grados_temperatura(0, 0, Temp);
      .print("[Moise] Temperatura general investigada: ", Temp, "ºC").

+!investigar_viento : foco_moise(X, Y)
   <- get_num_viento(X, Y, Viento);
      .print("[Moise] Viento investigado en (", X, ",", Y, "): ", Viento, " km/h").
+!investigar_viento
   <- get_num_viento(0, 0, Viento);
      .print("[Moise] Viento general investigado: ", Viento, " km/h").

+!investigar_lluvia : foco_moise(X, Y)
   <- get_num_lluvia(X, Y, Lluvia);
      .print("[Moise] Lluvia investigada en (", X, ",", Y, "): ", Lluvia, " mm").
+!investigar_lluvia
   <- get_num_lluvia(0, 0, Lluvia);
      .print("[Moise] Lluvia general investigada: ", Lluvia, " mm").

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
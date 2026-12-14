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

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
{ include("$moise/asl/org-obedient.asl") }
package com.vantix.motor;

import com.vantix.executor.PlanEjecucion;
import java.util.List;
import java.util.Map;

/**
 * Contrato de un motor de ejecución.
 * Cada motor encapsula una herramienta externa (osquery, syft/grype, clamav)
 * y sabe qué acciones soporta y cómo construir el plan de comandos.
 * Los parámetros ya vienen validados; nunca se arma shell libre.
 */
public interface Motor {

    /** Identificador estable del motor, ej. "osquery". */
    String id();

    /** Nombre para mostrar en la UI. */
    String nombre();

    /** Descripción corta del motor. */
    String descripcion();

    /** Códigos de acción que este motor sabe ejecutar. */
    List<String> acciones();

    /** Indica si este motor atiende el código de acción dado. */
    boolean soporta(String codigoAccion);

    /** Construye la lista de argumentos (binario + flags fijos). */
    List<String> construirArgumentos(String codigoAccion, Map<String, Object> parametros);

    /** Por defecto un solo comando; un motor puede declarar dos pasos. */
    default PlanEjecucion construirPlan(String codigoAccion, Map<String, Object> parametros) {
        return PlanEjecucion.simple(construirArgumentos(codigoAccion, parametros));
    }
}

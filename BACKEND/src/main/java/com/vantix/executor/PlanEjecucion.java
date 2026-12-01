package com.vantix.executor;

import java.util.List;

/** Comandos a ejecutar en orden: uno solo, o Syft → Grype con SBOM intermedio. */
public record PlanEjecucion(List<String> comando, List<String> comandoPosterior) {

    /** Marcador interno; el ejecutor lo sustituye por un archivo temporal real. */
    public static final String SBOM = "__VANTIX_SBOM__";

    public static PlanEjecucion simple(List<String> comando) {
        return new PlanEjecucion(comando, null);
    }

    public boolean esDosPasos() {
        return comandoPosterior != null && !comandoPosterior.isEmpty();
    }
}

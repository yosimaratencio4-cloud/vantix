package com.vantix.executor;

import com.vantix.config.VantixProperties;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * ÚNICA clase del proyecto que usa ProcessBuilder.
 * - Argumentos separados (nunca sh -c).
 * - Timeout configurable.
 * - Salida truncada al máximo de bytes.
 */
@Component
public class EjecutorProceso {

    private final VantixProperties props;

    public EjecutorProceso(VantixProperties props) {
        this.props = props;
    }

    public ResultadoProceso ejecutar(PlanEjecucion plan) {
        ResultadoProceso primero = ejecutar(plan.comando());
        if (!plan.esDosPasos()) {
            return primero;
        }
        if (primero.timeout() || primero.codigoSalida() != 0) {
            return primero;
        }
        String json = extraerJson(primero.salida());
        if (json == null) {
            return new ResultadoProceso(-1, "Syft no devolvió un SBOM JSON: " + primero.salida(),
                    false, primero.milisegundos());
        }
        Path sbom;
        try {
            sbom = Files.createTempFile("vantix-sbom-", ".json");
            Files.writeString(sbom, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return new ResultadoProceso(-1, "No se pudo guardar el SBOM: " + e.getMessage(),
                    false, primero.milisegundos());
        }
        List<String> segundo = plan.comandoPosterior().stream()
                .map(a -> a.replace(PlanEjecucion.SBOM, sbom.toString()))
                .toList();
        try {
            return ejecutar(segundo);
        } finally {
            try {
                Files.deleteIfExists(sbom);
            } catch (IOException ignored) {
                // El archivo temporal no debe quedar tras la ejecución.
            }
        }
    }

    /** Syft puede mezclar WARN de stderr con el JSON; conservamos solo el objeto. */
    static String extraerJson(String salida) {
        if (salida == null) return null;
        int inicio = salida.indexOf('{');
        int fin = salida.lastIndexOf('}');
        if (inicio < 0 || fin <= inicio) return null;
        return salida.substring(inicio, fin + 1);
    }

    public ResultadoProceso ejecutar(List<String> comando) {
        long inicio = System.currentTimeMillis();
        ProcessBuilder pb = new ProcessBuilder(comando);
        pb.redirectErrorStream(true); // junta stdout y stderr

        try {
            Process proceso = pb.start();
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            try (InputStream in = proceso.getInputStream()) {
                byte[] chunk = new byte[8192];
                long leidos = 0;
                int n;
                while ((n = in.read(chunk)) != -1) {
                    long max = props.getMaxSalidaBytes();
                    if (leidos >= max) {
                        continue;
                    }
                    int escribir = (int) Math.min(n, max - leidos);
                    buffer.write(chunk, 0, escribir);
                    leidos += escribir;
                }
            }

            boolean termino = proceso.waitFor(props.getTimeoutSegundos(), TimeUnit.SECONDS);
            if (!termino) {
                proceso.destroyForcibly();
                long ms = System.currentTimeMillis() - inicio;
                String salida = buffer.toString(StandardCharsets.UTF_8);
                return new ResultadoProceso(-1, salida + "\n[TIMEOUT]", true, ms);
            }

            int codigo = proceso.exitValue();
            long ms = System.currentTimeMillis() - inicio;
            String salida = buffer.toString(StandardCharsets.UTF_8);
            if (buffer.size() >= props.getMaxSalidaBytes()) {
                salida += "\n[SALIDA TRUNCADA]";
            }
            return new ResultadoProceso(codigo, salida, false, ms);
        } catch (Exception e) {
            long ms = System.currentTimeMillis() - inicio;
            return new ResultadoProceso(-1, "Error al ejecutar: " + e.getMessage(), false, ms);
        }
    }

    /** Une los argumentos para mostrarlos al usuario (solo visualización). */
    public static String formatearComando(List<String> args) {
        StringBuilder sb = new StringBuilder();
        for (String a : args) {
            if (!sb.isEmpty()) sb.append(' ');
            String arg = a.replace(PlanEjecucion.SBOM, "<SBOM>");
            if (arg.contains(" ") || arg.contains("\"")) {
                sb.append('"').append(arg.replace("\"", "\\\"")).append('"');
            } else {
                sb.append(arg);
            }
        }
        return sb.toString();
    }

    /** En un plan de dos pasos muestra ambos comandos, uno por línea. */
    public static String formatearPlan(PlanEjecucion plan) {
        if (!plan.esDosPasos()) {
            return formatearComando(plan.comando());
        }
        return formatearComando(plan.comando()) + "\n" + formatearComando(plan.comandoPosterior());
    }
}

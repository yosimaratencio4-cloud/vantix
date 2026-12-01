package com.vantix.motor;

import com.vantix.config.VantixProperties;
import com.vantix.exception.VantixException;
import com.vantix.executor.PlanEjecucion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Motor Syft + Grype: genera el SBOM y lo cruza con CVE,
 * o actualiza la base de vulnerabilidades de Grype.
 */
@Component
public class SyftGrypeMotor implements Motor {

    private final VantixProperties props;

    public SyftGrypeMotor(VantixProperties props) {
        this.props = props;
    }

    @Override
    public String id() {
        return "syft_grype";
    }

    @Override
    public String nombre() {
        return "Syft + Grype";
    }

    @Override
    public String descripcion() {
        return "Inventario de componentes (SBOM) y vulnerabilidades conocidas de una ruta.";
    }

    @Override
    public List<String> acciones() {
        return List.of("actualizar_grype_db", "inventario_vulns");
    }

    @Override
    public boolean soporta(String codigoAccion) {
        return "inventario_vulns".equals(codigoAccion)
                || "actualizar_grype_db".equals(codigoAccion);
    }

    @Override
    public List<String> construirArgumentos(String codigoAccion, Map<String, Object> parametros) {
        if ("actualizar_grype_db".equals(codigoAccion)) {
            return List.of(props.getBin().getGrype(), "db", "update");
        }
        if ("inventario_vulns".equals(codigoAccion)) {
            return List.of(props.getBin().getSyft(), "dir:" + ruta(parametros), "-o", "json");
        }
        throw new VantixException("Acción syft/grype desconocida: " + codigoAccion, HttpStatus.BAD_REQUEST);
    }

    @Override
    public PlanEjecucion construirPlan(String codigoAccion, Map<String, Object> parametros) {
        if ("inventario_vulns".equals(codigoAccion)) {
            List<String> syft = List.of(props.getBin().getSyft(), "dir:" + ruta(parametros), "-o", "json");
            List<String> grype = List.of(props.getBin().getGrype(),
                    "sbom:" + PlanEjecucion.SBOM, "-o", "json");
            return new PlanEjecucion(syft, grype);
        }
        return Motor.super.construirPlan(codigoAccion, parametros);
    }

    private String ruta(Map<String, Object> parametros) {
        Object ruta = parametros != null ? parametros.get("ruta") : null;
        if (ruta == null) {
            throw new VantixException("Falta ruta para inventario_vulns", HttpStatus.BAD_REQUEST);
        }
        return String.valueOf(ruta);
    }
}

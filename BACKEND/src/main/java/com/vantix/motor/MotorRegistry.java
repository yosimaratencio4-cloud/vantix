package com.vantix.motor;

import com.vantix.exception.VantixException;
import com.vantix.executor.PlanEjecucion;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Registro de motores: elige el adecuado y expone el catálogo de motores. */
@Component
public class MotorRegistry {

    private final List<Motor> motores;

    public MotorRegistry(List<Motor> motores) {
        this.motores = motores.stream()
                .sorted(Comparator.comparing(Motor::id))
                .toList();
    }

    /** Construye el plan de ejecución para un código de acción. */
    public PlanEjecucion construir(String codigo, Map<String, Object> parametros) {
        return buscar(codigo)
                .orElseThrow(() -> new VantixException("No hay motor para: " + codigo, HttpStatus.BAD_REQUEST))
                .construirPlan(codigo, parametros);
    }

    public Optional<Motor> buscar(String codigoAccion) {
        return motores.stream().filter(m -> m.soporta(codigoAccion)).findFirst();
    }

    public Optional<Motor> porId(String id) {
        return motores.stream().filter(m -> m.id().equals(id)).findFirst();
    }

    public List<Motor> todos() {
        return motores;
    }

    public List<MotorDescriptor> descriptores() {
        return motores.stream().map(this::descriptor).toList();
    }

    public MotorDescriptor descriptor(Motor m) {
        return new MotorDescriptor(m.id(), m.nombre(), m.descripcion(), m.acciones());
    }
}

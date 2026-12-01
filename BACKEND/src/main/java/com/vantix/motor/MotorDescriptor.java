package com.vantix.motor;

import java.util.List;

/** Vista pública de un motor para la UI y la API. */
public record MotorDescriptor(
        String id,
        String nombre,
        String descripcion,
        List<String> acciones
) {}

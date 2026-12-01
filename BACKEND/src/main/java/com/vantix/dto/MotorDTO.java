package com.vantix.dto;

import java.util.List;

/** Motor de ejecución expuesto al frontend. */
public record MotorDTO(
        String id,
        String nombre,
        String descripcion,
        List<String> acciones
) {}

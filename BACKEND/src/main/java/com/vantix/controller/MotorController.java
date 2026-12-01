package com.vantix.controller;

import com.vantix.dto.MotorDTO;
import com.vantix.motor.MotorRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catálogo de motores de ejecución disponibles. */
@RestController
@RequestMapping("/motores")
public class MotorController {

    private final MotorRegistry motores;

    public MotorController(MotorRegistry motores) {
        this.motores = motores;
    }

    @GetMapping
    public List<MotorDTO> listar() {
        return motores.descriptores().stream()
                .map(m -> new MotorDTO(m.id(), m.nombre(), m.descripcion(), m.acciones()))
                .toList();
    }
}

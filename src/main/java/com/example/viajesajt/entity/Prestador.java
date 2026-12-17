package com.example.viajesajt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Clase base abstracta para prestadores de servicios turísticos (Sesión 1: herencia y polimorfismo).
 */
@MappedSuperclass
@Getter
@Setter
public abstract class Prestador {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Size(max = 20)
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "activo", nullable = false)
    private Boolean activo = Boolean.TRUE;

    /**
     * Método polimórfico implementado de forma distinta por Transporte y Hospedaje.
     */
    public abstract String obtenerResumenPrestador();
}

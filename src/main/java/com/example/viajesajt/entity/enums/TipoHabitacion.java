package com.example.viajesajt.entity.enums;

public enum TipoHabitacion {
    SIMPLE("Simple"),
    DOBLE("Doble"),
    TRIPLE("Triple"),
    FAMILIAR("Familiar");

    private final String etiqueta;

    TipoHabitacion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}

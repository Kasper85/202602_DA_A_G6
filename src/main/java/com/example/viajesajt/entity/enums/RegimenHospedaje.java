package com.example.viajesajt.entity.enums;

public enum RegimenHospedaje {
    SOLO_ALOJAMIENTO("Solo alojamiento"),
    DESAYUNO("Desayuno"),
    MEDIA_PENSION("Media pensión"),
    TODO_INCLUIDO("Todo incluido");

    private final String etiqueta;

    RegimenHospedaje(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}

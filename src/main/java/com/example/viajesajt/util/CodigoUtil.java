package com.example.viajesajt.util;

import java.security.SecureRandom;

/**
 * Generador de códigos únicos para Reservas (AJT-XXXXXX) y Reclamaciones (REC-XXXXXX).
 */
public final class CodigoUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CodigoUtil() {
    }

    public static String generarCodigoReserva() {
        int numero = RANDOM.nextInt(1_000_000);
        return String.format("AJT-%06d", numero);
    }

    public static String generarCodigoReclamacion() {
        int numero = RANDOM.nextInt(1_000_000);
        return String.format("REC-%06d", numero);
    }
}

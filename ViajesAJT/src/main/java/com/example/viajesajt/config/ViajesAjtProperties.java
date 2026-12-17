package com.example.viajesajt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "viajesajt")
public class ViajesAjtProperties {

    private ReservaConfig reserva = new ReservaConfig();
    private InfanteConfig infante = new InfanteConfig();
    private UploadsConfig uploads = new UploadsConfig();

    @Getter
    @Setter
    public static class ReservaConfig {
        private int horasExpiracion = 48;
    }

    @Getter
    @Setter
    public static class InfanteConfig {
        private int edadLimite = 2;
        private int pctNacional = 0;
        private int pctInternacional = 70;
    }

    @Getter
    @Setter
    public static class UploadsConfig {
        private String dir = "uploads/comprobantes";
    }
}

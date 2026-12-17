package com.example.viajesajt.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DashboardKpiDTO {

    private int totalReservas;
    private int reservasPendientes;
    private int reservasPagadas;
    private int pagosPendientes;
    private BigDecimal ventasValidadas = BigDecimal.ZERO;
    private int paquetesActivos;
    private int reclamacionesPendientes;
    private List<ReservaRecienteDTO> reservasRecientes = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    public static class ReservaRecienteDTO {
        private String codigo;
        private String clienteNombre;
        private BigDecimal montoTotal;
        private String estado;
        private LocalDateTime fechaReserva;
    }
}

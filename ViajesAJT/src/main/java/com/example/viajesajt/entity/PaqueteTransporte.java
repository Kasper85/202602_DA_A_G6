package com.example.viajesajt.entity;

import com.example.viajesajt.entity.enums.TramoTransporte;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "paquete_transportes")
@Getter
@Setter
@NoArgsConstructor
public class PaqueteTransporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete_transporte")
    private Integer idPaqueteTransporte;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paquete", nullable = false)
    private Paquete paquete;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_transporte", nullable = false)
    private Transporte transporte;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ciudad_origen", nullable = false)
    private Ciudad ciudadOrigen;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ciudad_destino", nullable = false)
    private Ciudad ciudadDestino;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tramo", nullable = false, length = 15)
    private TramoTransporte tramo;

    @NotNull
    @Min(1)
    @Column(name = "orden", nullable = false)
    private Byte orden;

    @Size(max = 20)
    @Column(name = "codigo_servicio", length = 20)
    private String codigoServicio;

    @NotNull
    @Column(name = "fecha_hora_salida", nullable = false)
    private LocalDateTime fechaHoraSalida;

    @NotNull
    @Column(name = "fecha_hora_llegada", nullable = false)
    private LocalDateTime fechaHoraLlegada;
}

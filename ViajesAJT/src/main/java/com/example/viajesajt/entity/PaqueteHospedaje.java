package com.example.viajesajt.entity;

import com.example.viajesajt.entity.enums.RegimenHospedaje;
import com.example.viajesajt.entity.enums.TipoHabitacion;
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
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "paquete_hospedajes")
@Getter
@Setter
@NoArgsConstructor
public class PaqueteHospedaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete_hospedaje")
    private Integer idPaqueteHospedaje;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_paquete", nullable = false)
    private Paquete paquete;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_hospedaje", nullable = false)
    private Hospedaje hospedaje;

    @NotNull
    @Column(name = "fecha_checkin", nullable = false)
    private LocalDate fechaCheckin;

    @NotNull
    @Column(name = "fecha_checkout", nullable = false)
    private LocalDate fechaCheckout;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_habitacion", nullable = false, length = 15)
    private TipoHabitacion tipoHabitacion;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "regimen", nullable = false, length = 25)
    private RegimenHospedaje regimen;
}

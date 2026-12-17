package com.example.viajesajt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "hospedajes")
@Getter
@Setter
@NoArgsConstructor
public class Hospedaje extends Prestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hospedaje")
    private Integer idHospedaje;

    @NotNull(message = "La ciudad es obligatoria")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_ciudad", nullable = false)
    private Ciudad ciudad;

    @Size(max = 250)
    @Column(name = "direccion", length = 250)
    private String direccion;

    @Min(1)
    @Max(5)
    @Column(name = "estrellas")
    private Byte estrellas;

    @Override
    public String obtenerResumenPrestador() {
        String cat = estrellas != null ? estrellas + "★" : "Sin categoría";
        String cd = ciudad != null ? ciudad.getNombre() : "";
        return "Hospedaje " + cat + " — " + getNombre() + (cd.isEmpty() ? "" : " (" + cd + ")");
    }
}

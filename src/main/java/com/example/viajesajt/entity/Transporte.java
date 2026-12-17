package com.example.viajesajt.entity;

import com.example.viajesajt.entity.enums.TipoTransporte;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "transportes")
@AttributeOverride(name = "nombre", column = @Column(name = "nombre", nullable = false, unique = true, length = 120))
@Getter
@Setter
@NoArgsConstructor
public class Transporte extends Prestador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transporte")
    private Integer idTransporte;

    @NotNull(message = "El tipo de transporte es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 15)
    private TipoTransporte tipo;

    @Override
    public String obtenerResumenPrestador() {
        String modal = tipo != null ? tipo.name() : "SIN TIPO";
        return "Transporte " + modal + " — " + getNombre();
    }
}

package com.example.viajesajt.dto;

import com.example.viajesajt.entity.enums.TipoDocumento;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
public class ReservaForm {

    private String observaciones;
    private List<PaqueteItem> items = new ArrayList<>();

    @Getter
    @Setter
    public static class PaqueteItem {
        private Integer idPaquete;
        private List<PasajeroItem> pasajeros = new ArrayList<>();
    }

    @Getter
    @Setter
    public static class PasajeroItem {
        private TipoDocumento tipoDocumento = TipoDocumento.DNI;
        private String numeroDocumento;
        private String nombres;
        private String apellidos;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate fechaNacimiento;
        private String telefono;
    }
}

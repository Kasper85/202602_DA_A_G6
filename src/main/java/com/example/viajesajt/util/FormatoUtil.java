package com.example.viajesajt.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Utilidad única de formato para moneda (S/) y fechas (dd/MM/yyyy) en vistas y servicios.
 */
@Component("fmt")
public class FormatoUtil {

    private static final DateTimeFormatter FECHA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(Locale.US);

    public String moneda(BigDecimal monto) {
        if (monto == null) {
            return "S/ 0.00";
        }
        DecimalFormat df = new DecimalFormat("#,##0.00", SYMBOLS);
        return "S/ " + df.format(monto);
    }

    public String fecha(LocalDate fecha) {
        return fecha != null ? fecha.format(FECHA_FMT) : "—";
    }

    public String fechaHora(LocalDateTime fechaHora) {
        return fechaHora != null ? fechaHora.format(FECHA_HORA_FMT) : "—";
    }
}

package co.edu.sena.fem.config;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Utilidades de formato para las vistas: ${@fmt.pesos(valor)} */
@Component("fmt")
public class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private DecimalFormat df(String patron) {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.forLanguageTag("es-CO"));
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return new DecimalFormat(patron, s);
    }

    public String pesos(BigDecimal v) {
        return v == null ? "" : "$ " + df("#,##0").format(v);
    }

    public String pesosExactos(BigDecimal v) {
        return v == null ? "" : "$ " + df("#,##0.00").format(v);
    }

    public String num(BigDecimal v) {
        return v == null ? "" : df("#,##0.##").format(v);
    }

    public String fecha(LocalDate f) {
        return f == null ? "" : f.format(FECHA);
    }

    public String fechaHora(LocalDateTime f) {
        return f == null ? "" : f.format(FECHA_HORA);
    }
}

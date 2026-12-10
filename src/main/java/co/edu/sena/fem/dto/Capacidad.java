package co.edu.sena.fem.dto;

import java.math.BigDecimal;

/**
 * Resultado del cálculo de capacidad de endeudamiento (RN-05):
 * aporte mensual + cuotas vigentes + cuota nueva <= porcentaje del salario.
 */
public record Capacidad(
        BigDecimal salario,
        BigDecimal porcentajeLimite,
        BigDecimal limite,
        BigDecimal aporteMensual,
        BigDecimal cuotasVigentes,
        BigDecimal cuotaNueva,
        BigDecimal totalComprometido,
        BigDecimal porcentajeUsado,
        boolean cumple) {

    public BigDecimal disponible() {
        return limite.subtract(aporteMensual).subtract(cuotasVigentes);
    }
}

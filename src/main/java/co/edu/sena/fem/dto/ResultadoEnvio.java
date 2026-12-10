package co.edu.sena.fem.dto;

/** Resultado del envío por WhatsApp. Si es simulado, el código se muestra en pantalla/log. */
public record ResultadoEnvio(boolean simulado, String celular, String codigoVisible, String detalle) {

    public String mensajeUsuario() {
        if (simulado) {
            return "WhatsApp SIMULADO a " + celular + ": su código FEM es " + codigoVisible
                    + " (vigente por 10 minutos).";
        }
        return "Se envió el código por WhatsApp al celular " + enmascarar(celular) + ".";
    }

    private static String enmascarar(String cel) {
        if (cel == null || cel.length() < 4) return "****";
        return "******" + cel.substring(cel.length() - 4);
    }
}

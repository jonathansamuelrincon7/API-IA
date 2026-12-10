package co.edu.sena.fem.dto;

import jakarta.validation.constraints.*;

public class ActualizacionForm {

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 60)
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 60)
    private String apellidos;

    @NotBlank(message = "El celular es obligatorio")
    @Pattern(regexp = "3\\d{9}", message = "El celular debe tener 10 dígitos y empezar por 3")
    private String celular;

    @Email(message = "El correo no es válido")
    @Size(max = 80)
    private String correo;

    @Size(max = 120)
    private String direccion;

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getCelular() { return celular; }
    public void setCelular(String celular) { this.celular = celular; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}

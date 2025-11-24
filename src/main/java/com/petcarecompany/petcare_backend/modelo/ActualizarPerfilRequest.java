package com.petcarecompany.petcare_backend.modelo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ActualizarPerfilRequest {

    @Email(message = "Email inválido")
    @Size(max = 100, message = "El email no puede exceder 100 caracteres")
    private String email;

    @Size(min = 3, max = 50, message = "El alias debe tener entre 3 y 50 caracteres")
    private String alias;

    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String contrasenaActual;

    @Size(min = 6, message = "La contraseña nueva debe tener al menos 6 caracteres")
    private String contrasenaNueva;
}

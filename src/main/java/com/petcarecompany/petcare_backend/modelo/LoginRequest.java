package com.petcarecompany.petcare_backend.modelo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "El alias es obligatorio")
    private String alias;

    @NotBlank(message = "La contraseña es obligatoria")
    private String contrasena;
}

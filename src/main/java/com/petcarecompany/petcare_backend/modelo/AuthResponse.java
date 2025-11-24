package com.petcarecompany.petcare_backend.modelo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String alias;
    private String email;
    private String mensaje;
}

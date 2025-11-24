package com.petcarecompany.petcare_backend.modelo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String email;
    private String alias;
    private String fotoPerfil;
    private LocalDateTime fechaRegistro;
    private Boolean activo;
    private String nuevoToken; // Token nuevo si se cambió el alias
}

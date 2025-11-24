package com.petcarecompany.petcare_backend.modelo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RazaResponse {
    private Long id;
    private String nombre;
    private String descripcion;
    private String especieNombre;
}

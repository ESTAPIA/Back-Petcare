package com.petcarecompany.petcare_backend.modelo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MascotaResponse {
    private Long idMascota;
    private String nombre;
    private String especie;
    private Boolean especiePersonalizada;
    private String raza;
    private Boolean razaPersonalizada;
    private LocalDate fechaNacimiento;
    private String genero;
    private BigDecimal peso;
    private String color;
    private String fotoUrl;
    private Boolean activo;
    private LocalDateTime fechaRegistro;
    private String nombreUsuario;
}

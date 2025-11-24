package com.petcarecompany.petcare_backend.modelo;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class MascotaRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @NotBlank(message = "La especie es obligatoria")
    @Size(max = 50, message = "La especie no puede exceder 50 caracteres")
    private String especie;

    private Boolean especiePersonalizada = false;

    @Size(max = 100, message = "La raza no puede exceder 100 caracteres")
    private String raza;

    private Boolean razaPersonalizada = false;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    @Size(max = 20, message = "El género no puede exceder 20 caracteres")
    private String genero;

    private BigDecimal peso;

    @Size(max = 50, message = "El color no puede exceder 50 caracteres")
    private String color;

    @Size(max = 255, message = "La URL de foto no puede exceder 255 caracteres")
    private String fotoUrl;
}

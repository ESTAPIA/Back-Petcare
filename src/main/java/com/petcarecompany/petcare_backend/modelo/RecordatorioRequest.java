package com.petcarecompany.petcare_backend.modelo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;  // ✅ Cambio

@Data
public class RecordatorioRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 200, message = "El título no puede exceder 200 caracteres")
    private String titulo;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    @NotNull(message = "La fecha y hora son obligatorias")
    // ✅ Removemos @JsonFormat - Instant lo maneja automáticamente
    private Instant fechaHora;

    private RecordatorioGeneral.TipoRecordatorio tipo;

    private RecordatorioGeneral.Repeticion repetir;

    @Size(max = 500, message = "Las notas no pueden exceder 500 caracteres")
    private String notas;
}

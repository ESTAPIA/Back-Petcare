package com.petcarecompany.petcare_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordatorioPlanRequest {
    
    private String titulo;
    private String descripcion;
    private Instant fechaHora;
    private String tipo; // COMPRA, CITA, ADMINISTRATIVO, MEDICAMENTO, LIMPIEZA, OTRO
    private String repetir; // NINGUNO, DIARIO, SEMANAL, MENSUAL, ANUAL
    private String notas;
    private Long idPlan; // ✅ OBLIGATORIO: A qué plan pertenece
}

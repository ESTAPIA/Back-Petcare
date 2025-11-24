package com.petcarecompany.petcare_backend.modelo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;  // ✅ Cambio de LocalDateTime a Instant

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordatorioResponse {
    private Long idRecordatorio;
    private String titulo;
    private String descripcion;
    private Instant fechaHora;  // ✅ Ahora es Instant
    private RecordatorioGeneral.TipoRecordatorio tipo;
    private RecordatorioGeneral.Repeticion repetir;
    
    private Boolean esPendiente;
    private Boolean esCercano;
    private Boolean esVencido;
    private Boolean esCompletado;
    
    private Boolean notificacionEnviada;
    private Instant fechaCompletado;  // ✅ Ahora es Instant
    private String notas;
    private Instant fechaCreacion;  // ✅ Ahora es Instant
    
    // Para mostrar mensaje al usuario
    private Boolean tieneRepeticionPendiente;
    private Instant siguienteFecha;  // ✅ Ahora es Instant
}

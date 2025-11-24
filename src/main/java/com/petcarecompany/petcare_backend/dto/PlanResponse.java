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
public class PlanResponse {
    
    private Long idPlan;
    private String nombre;
    private String descripcion;
    private String icono;
    
    // Datos de la mascota (nested)
    private MascotaSimpleResponse mascota;
    
    // Estadísticas del plan
    private Integer totalRecordatorios;
    private Integer completados;
    private Integer pendientes;
    private Integer porcentajeProgreso;
    
    // Próximo recordatorio (puede ser null)
    private RecordatorioPlanSimpleResponse proximoRecordatorio;
    
    // Metadata
    private Boolean activo;
    private Instant fechaCreacion;
    private Instant fechaActualizacion;
    
    // DTO interno simplificado para Mascota
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MascotaSimpleResponse {
        private Long idMascota;
        private String nombre;
        private String especie;
        private String foto;
    }
    
    // DTO interno simplificado para RecordatorioPlan
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecordatorioPlanSimpleResponse {
        private Long idRecordatorioPlan;
        private String titulo;
        private Instant fechaHora;
        private String tipo;
        private Boolean esCompletado;
        private Boolean esCercano;
        private Boolean esVencido;
    }
}

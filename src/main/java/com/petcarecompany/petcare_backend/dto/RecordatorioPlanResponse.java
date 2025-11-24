package com.petcarecompany.petcare_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordatorioPlanResponse {
    private Long idRecordatorioPlan;
    private String titulo;
    private String descripcion;
    private Instant fechaHora;
    private String tipo;
    private String repetir;
    private String notas;
    private PlanSimpleResponse plan;
    private Boolean activo;
    private Boolean esCompletado;
    private Instant fechaCompletado;
    private Boolean esVencido;
    private Boolean esCercano;
    private Instant fechaCreacion;
    private Instant fechaActualizacion;
    
    // ✅ AGREGAR estos campos (igual que RecordatorioResponse)
    private Boolean tieneRepeticionPendiente;
    private Instant siguienteFecha;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlanSimpleResponse {
        private Long idPlan;
        private String nombre;
        private String icono;
        private MascotaSimpleResponse mascota;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MascotaSimpleResponse {
        private Long idMascota;
        private String nombre;
        private String especie;
        private String foto;
    }
}

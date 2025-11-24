package com.petcarecompany.petcare_backend.modelo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;  // ✅ AGREGAR
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "recordatorios_planes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordatorioPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recordatorio_plan")
    private Long idRecordatorioPlan;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    @Builder.Default
    private TipoRecordatorio tipo = TipoRecordatorio.OTRO;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    @Builder.Default
    private Repeticion repetir = Repeticion.NINGUNO;

    @Column(columnDefinition = "TEXT")
    private String notas;

    // ✅ CORREGIDO: Agregar @JsonIgnoreProperties
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_plan", nullable = false)
    @JsonIgnoreProperties({"recordatorios", "usuario"})  // ✅ NUEVO
    private Plan plan;

    // ✅ CORREGIDO: Agregar @JsonIgnoreProperties
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnoreProperties({"recordatorios", "mascotas", "planes", "password"})  // ✅ NUEVO
    private Usuario usuario;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;

    @Column(name = "es_completado", nullable = false)
    @Builder.Default
    private Boolean esCompletado = false;

    @Column(name = "fecha_completado")
    private Instant fechaCompletado;

    @Column(name = "es_vencido", nullable = false)
    @Builder.Default
    private Boolean esVencido = false;

    @Column(name = "es_cercano", nullable = false)
    @Builder.Default
    private Boolean esCercano = false;

    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private Instant fechaActualizacion;

    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = Instant.now();
    }

    public enum TipoRecordatorio {
        COMPRA, CITA, ADMINISTRATIVO, MEDICAMENTO, LIMPIEZA, OTRO
    }

    public enum Repeticion {
        NINGUNO, DIARIO, SEMANAL, MENSUAL, ANUAL
    }
}

package com.petcarecompany.petcare_backend.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;  // ✅ Cambiamos de LocalDateTime a Instant

@Entity
@Table(name = "recordatorios_generales")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecordatorioGeneral {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recordatorio")
    private Long idRecordatorio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnore
    private Usuario usuario;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 500)
    private String descripcion;

    // ✅ Instant almacena en UTC, MySQL lo guarda como DATETIME
    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TipoRecordatorio tipo = TipoRecordatorio.OTRO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Repeticion repetir = Repeticion.NINGUNO;

    @Column(name = "es_pendiente", nullable = false)
    private Boolean esPendiente = true;

    @Column(name = "es_cercano", nullable = false)
    private Boolean esCercano = false;

    @Column(name = "es_vencido", nullable = false)
    private Boolean esVencido = false;

    @Column(name = "es_completado", nullable = false)
    private Boolean esCompletado = false;

    @Column(name = "notificacion_enviada")
    private Boolean notificacionEnviada = false;

    // ✅ También en Instant para ser consistente
    @Column(name = "fecha_completado")
    private Instant fechaCompletado;

    @Column(length = 500)
    private String notas;

    @Column(nullable = false)
    private Boolean activo = true;

    // ✅ CreationTimestamp funciona perfecto con Instant
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    // Enums sin cambios
    public enum TipoRecordatorio {
        COMPRA,
        CITA,
        ADMINISTRATIVO,
        MEDICAMENTO,
        LIMPIEZA,
        OTRO
    }

    public enum Repeticion {
        NINGUNO,
        DIARIO,
        SEMANAL,
        MENSUAL,
        ANUAL
    }
}

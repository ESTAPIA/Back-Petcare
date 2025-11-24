package com.petcarecompany.petcare_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConversacionResponse {
    private Long idConversacion;
    private String titulo;
    private List<MensajeResponse> mensajes;
    private Instant fechaCreacion;
    private Instant fechaActualizacion;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MensajeResponse {
        private Long idMensaje;
        private String tipo; // PREGUNTA o RESPUESTA
        private String contenido;
        private Instant fechaCreacion;
    }
}

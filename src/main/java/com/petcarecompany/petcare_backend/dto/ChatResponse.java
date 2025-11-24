package com.petcarecompany.petcare_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatResponse {
    private Long idConversacion; // null para consultas públicas
    private String pregunta;
    private String respuesta;
    private String requestId; // ID de Perplexity para tracking
}

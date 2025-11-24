package com.petcarecompany.petcare_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChatRequest {
    
    @NotBlank(message = "La pregunta no puede estar vacía")
    @Size(max = 500, message = "Máximo 500 caracteres")
    private String pregunta;
    
    // Opcional: ID de conversación existente (para continuar chat)
    private Long idConversacion;
}

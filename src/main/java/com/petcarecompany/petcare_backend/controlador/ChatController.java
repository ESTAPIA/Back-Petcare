package com.petcarecompany.petcare_backend.controlador;

import com.petcarecompany.petcare_backend.dto.*;
import com.petcarecompany.petcare_backend.servicio.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;

    /**
     * Consulta PÚBLICA (sin autenticación)
     * POST /api/chat/publico
     * No requiere Bearer Token
     */
    @PostMapping("/publico")
    public ResponseEntity<ChatResponse> consultaPublica(@Valid @RequestBody ChatRequest request) {
        try {
            log.info("Consulta pública recibida: {}", request.getPregunta());
            ChatResponse response = chatService.consultaPublica(request.getPregunta());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error en consulta pública: ", e);
            throw new RuntimeException("Error al procesar consulta: " + e.getMessage());
        }
    }

    /**
     * Consulta PRIVADA (con autenticación, guarda historial)
     * POST /api/chat/privado
     * Requiere Bearer Token
     */
    @PostMapping("/privado")
    public ResponseEntity<ChatResponse> consultaPrivada(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication) {
        try {
            String alias = authentication.getName();
            log.info("Consulta privada de {}: {}", alias, request.getPregunta());
            ChatResponse response = chatService.consultaPrivada(alias, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error en consulta privada: ", e);
            throw new RuntimeException("Error al procesar consulta: " + e.getMessage());
        }
    }

    /**
     * Obtener todas las conversaciones del usuario
     * GET /api/chat/conversaciones
     * Requiere Bearer Token
     */
    @GetMapping("/conversaciones")
    public ResponseEntity<List<ConversacionResponse>> obtenerConversaciones(Authentication authentication) {
        try {
            String alias = authentication.getName();
            List<ConversacionResponse> conversaciones = chatService.obtenerConversaciones(alias);
            return ResponseEntity.ok(conversaciones);
        } catch (Exception e) {
            log.error("Error al obtener conversaciones: ", e);
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    /**
     * Obtener una conversación específica
     * GET /api/chat/conversaciones/{id}
     * Requiere Bearer Token
     */
    @GetMapping("/conversaciones/{id}")
    public ResponseEntity<ConversacionResponse> obtenerConversacion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String alias = authentication.getName();
            ConversacionResponse conversacion = chatService.obtenerConversacion(alias, id);
            return ResponseEntity.ok(conversacion);
        } catch (Exception e) {
            log.error("Error al obtener conversación: ", e);
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }

    /**
     * Eliminar conversación
     * DELETE /api/chat/conversaciones/{id}
     * Requiere Bearer Token
     */
    @DeleteMapping("/conversaciones/{id}")
    public ResponseEntity<Void> eliminarConversacion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            String alias = authentication.getName();
            chatService.eliminarConversacion(alias, id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error al eliminar conversación: ", e);
            throw new RuntimeException("Error: " + e.getMessage());
        }
    }
}

package com.petcarecompany.petcare_backend.servicio;

import com.petcarecompany.petcare_backend.dto.*;
import com.petcarecompany.petcare_backend.modelo.*;
import com.petcarecompany.petcare_backend.repositorio.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final PerplexityService perplexityService;
    private final ConversacionRepository conversacionRepository;
    private final MensajeRepository mensajeRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Consulta pública (sin autenticación, no guarda historial)
     */
    public ChatResponse consultaPublica(String pregunta) {
        log.info("Consulta pública: {}", pregunta);
        
        Map<String, String> resultado = perplexityService.consultarIA(pregunta);
        
        return ChatResponse.builder()
                .idConversacion(null)
                .pregunta(pregunta)
                .respuesta(resultado.get("respuesta"))
                .requestId(resultado.get("requestId"))
                .build();
    }

    /**
     * Consulta privada (con autenticación, guarda historial)
     */
    @Transactional
    public ChatResponse consultaPrivada(String alias, ChatRequest request) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Conversacion conversacion;
        List<Map<String, String>> historial = new ArrayList<>();

        // Si hay ID de conversación, continuar conversación existente
        if (request.getIdConversacion() != null) {
            conversacion = conversacionRepository
                    .findByIdConversacionAndUsuarioAndActivoTrue(request.getIdConversacion(), usuario)
                    .orElseThrow(() -> new RuntimeException("Conversación no encontrada"));
            
            // Construir historial para contexto
            historial = conversacion.getMensajes().stream()
                    .map(m -> Map.of(
                        "role", m.getTipo() == Mensaje.TipoMensaje.PREGUNTA ? "user" : "assistant",
                        "content", m.getContenido()
                    ))
                    .collect(Collectors.toList());
            
            log.info("Continuando conversación {} con {} mensajes previos", 
                     conversacion.getIdConversacion(), historial.size());
        } else {
            // Nueva conversación
            conversacion = Conversacion.builder()
                    .usuario(usuario)
                    .titulo(request.getPregunta().substring(0, Math.min(50, request.getPregunta().length())))
                    .activo(true)
                    .build();
            conversacion = conversacionRepository.save(conversacion);
            
            log.info("Nueva conversación creada: {}", conversacion.getIdConversacion());
        }

        // Guardar pregunta del usuario
        Mensaje preguntaMensaje = Mensaje.builder()
                .conversacion(conversacion)
                .tipo(Mensaje.TipoMensaje.PREGUNTA)
                .contenido(request.getPregunta())
                .build();
        mensajeRepository.save(preguntaMensaje);

        // Consultar IA con contexto
        Map<String, String> resultado = historial.isEmpty() 
                ? perplexityService.consultarIA(request.getPregunta())
                : perplexityService.consultarConContexto(request.getPregunta(), historial);

        // Guardar respuesta de la IA
        Mensaje respuestaMensaje = Mensaje.builder()
                .conversacion(conversacion)
                .tipo(Mensaje.TipoMensaje.RESPUESTA)
                .contenido(resultado.get("respuesta"))
                .build();
        mensajeRepository.save(respuestaMensaje);

        // Actualizar fecha de actualización
        conversacion.setFechaActualizacion(Instant.now());
        conversacionRepository.save(conversacion);

        return ChatResponse.builder()
                .idConversacion(conversacion.getIdConversacion())
                .pregunta(request.getPregunta())
                .respuesta(resultado.get("respuesta"))
                .requestId(resultado.get("requestId"))
                .build();
    }

    /**
     * Obtener todas las conversaciones del usuario
     */
    @Transactional(readOnly = true)
    public List<ConversacionResponse> obtenerConversaciones(String alias) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return conversacionRepository.findByUsuarioAndActivoTrueOrderByFechaActualizacionDesc(usuario)
                .stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtener una conversación específica
     */
    @Transactional(readOnly = true)
    public ConversacionResponse obtenerConversacion(String alias, Long idConversacion) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Conversacion conversacion = conversacionRepository
                .findByIdConversacionAndUsuarioAndActivoTrue(idConversacion, usuario)
                .orElseThrow(() -> new RuntimeException("Conversación no encontrada"));

        return convertirAResponse(conversacion);
    }

    /**
     * Eliminar conversación (soft delete)
     */
    @Transactional
    public void eliminarConversacion(String alias, Long idConversacion) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Conversacion conversacion = conversacionRepository
                .findByIdConversacionAndUsuarioAndActivoTrue(idConversacion, usuario)
                .orElseThrow(() -> new RuntimeException("Conversación no encontrada"));

        conversacion.setActivo(false);
        conversacionRepository.save(conversacion);
    }

    private ConversacionResponse convertirAResponse(Conversacion conversacion) {
        List<ConversacionResponse.MensajeResponse> mensajes = conversacion.getMensajes().stream()
                .map(m -> ConversacionResponse.MensajeResponse.builder()
                        .idMensaje(m.getIdMensaje())
                        .tipo(m.getTipo().name())
                        .contenido(m.getContenido())
                        .fechaCreacion(m.getFechaCreacion())
                        .build())
                .collect(Collectors.toList());

        return ConversacionResponse.builder()
                .idConversacion(conversacion.getIdConversacion())
                .titulo(conversacion.getTitulo())
                .mensajes(mensajes)
                .fechaCreacion(conversacion.getFechaCreacion())
                .fechaActualizacion(conversacion.getFechaActualizacion())
                .build();
    }
}

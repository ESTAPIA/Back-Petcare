package com.petcarecompany.petcare_backend.servicio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PerplexityService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${perplexity.api.key}")
    private String apiKey;

    @Value("${perplexity.api.url}")
    private String apiUrl;

    /**
     * Consulta simple a Perplexity (sin historial)
     */
    public Map<String, String> consultarIA(String pregunta) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "sonar");
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", "Eres un experto veterinario. Responde de forma clara y profesional en español. " +
                          "IMPORTANTE: Tu respuesta debe tener máximo 300 palabras. " +
                          "Sé directo, conciso y ve al punto sin rodeos."
            ));
            messages.add(Map.of(
                "role", "user",
                "content", pregunta
            ));
            
            body.put("messages", messages);
            body.put("max_tokens", 800);  // ✅ Reducido: suficiente para ~300 palabras + margen
            body.put("temperature", 0.2);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            log.info("Consultando Sonar IA: {}", pregunta);
            
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);

            return parsearRespuesta(response.getBody());

        } catch (Exception e) {
            log.error("Error al consultar IA: ", e);
            throw new RuntimeException("Error al consultar IA: " + e.getMessage());
        }
    }

    /**
     * Consulta con contexto de conversación (historial)
     */
    public Map<String, String> consultarConContexto(String pregunta, List<Map<String, String>> historial) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "sonar");
            
            // Construir mensajes con historial
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", "Eres un experto veterinario. Responde de forma clara y profesional en español. " +
                          "IMPORTANTE: Tu respuesta debe tener máximo 300 palabras. " +
                          "Sé directo, conciso y ve al punto sin rodeos."
            ));
            
            // Agregar historial previo
            messages.addAll(historial);
            
            // Agregar nueva pregunta
            messages.add(Map.of(
                "role", "user",
                "content", pregunta
            ));
            
            body.put("messages", messages);
            body.put("max_tokens", 800);  // ✅ Reducido: suficiente para ~300 palabras + margen
            body.put("temperature", 0.2);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            log.info("Consultando IA con contexto: {}", pregunta);
            
            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, request, String.class);

            return parsearRespuesta(response.getBody());

        } catch (Exception e) {
            log.error("Error al consultar IA con contexto: ", e);
            throw new RuntimeException("Error al consultar IA: " + e.getMessage());
        }
    }

    private Map<String, String> parsearRespuesta(String jsonResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            
            String respuestaIA = rootNode.get("choices")
                .get(0)
                .get("message")
                .get("content")
                .asText();
            
            String requestId = rootNode.has("id") ? rootNode.get("id").asText() : null;

            Map<String, String> resultado = new HashMap<>();
            resultado.put("respuesta", respuestaIA);
            resultado.put("requestId", requestId);
            
            return resultado;

        } catch (Exception e) {
            log.error("Error al parsear respuesta: ", e);
            throw new RuntimeException("Error al procesar respuesta de IA");
        }
    }
}

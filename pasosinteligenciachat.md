# 🤖 Sistema de Chat con IA - PetCare Backend

## 📋 Resumen de Cambios Implementados

### 1. Archivos Eliminados (Obsoletos)
- ❌ `ConsultaController.java` → Reemplazado por `ChatController.java`
- ❌ `ConsultaRequest.java` → Reemplazado por `ChatRequest.java`
- ❌ `ConsultaResponse.java` → Reemplazado por `ChatResponse.java`

### 2. Nuevos Archivos Creados

#### Entidades de Base de Datos
- ✅ `modelo/Conversacion.java` - Tabla de conversaciones
- ✅ `modelo/Mensaje.java` - Tabla de mensajes (preguntas/respuestas)

#### DTOs
- ✅ `dto/ChatRequest.java` - Request para consultas
- ✅ `dto/ChatResponse.java` - Response simplificado (sin fuentes)
- ✅ `dto/ConversacionResponse.java` - Historial completo de chat

#### Repositorios
- ✅ `repositorio/ConversacionRepository.java`
- ✅ `repositorio/MensajeRepository.java`

#### Servicios
- ✅ `servicio/ChatService.java` - Lógica de negocio del chat
- 🔄 `servicio/PerplexityService.java` - Actualizado con nuevos métodos

#### Controladores
- ✅ `controlador/ChatController.java` - Endpoints públicos y privados

#### Configuración
- 🔄 `config/SecurityConfig.java` - Permite `/api/chat/publico` sin auth

---

## 🔌 APIs Disponibles

### API PÚBLICA (Sin autenticación)

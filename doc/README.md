# 📚 Documentación Backend PetCare

## 🎯 Descripción General

**PetCare Backend** es una API REST desarrollada con **Java Spring Boot 3.5.7** que gestiona una aplicación para el cuidado de mascotas. Incluye funcionalidades como:

- 🔐 Autenticación y autorización con JWT
- 🐾 Gestión de mascotas (CRUD completo)
- ⏰ Sistema de recordatorios con estados inteligentes
- 📋 Planes de cuidado personalizados
- 📸 Subida de imágenes a Cloudinary
- 🔄 Tareas programadas automáticas
- 📊 Catálogo de especies y razas

---

## 📖 Índice de Documentación

### 1. [Instalación y Configuración](./01-instalacion-configuracion.md)
   - Requisitos del sistema
   - Instalación de dependencias
   - Configuración de PostgreSQL
   - Variables de entorno
   - Ejecución del proyecto

### 2. [Arquitectura del Sistema](./02-arquitectura.md)
   - Estructura del proyecto
   - Arquitectura en capas (MVC)
   - Patrón de diseño utilizado
   - Organización de paquetes

### 3. [Modelos de Datos](./03-modelos-datos.md)
   - Esquema de base de datos
   - Entidades JPA
   - Relaciones entre tablas
   - DTOs y Requests/Responses

### 4. [Seguridad y Autenticación](./04-seguridad-autenticacion.md)
   - Sistema JWT
   - Spring Security
   - Flujo de autenticación
   - Endpoints públicos vs protegidos

### 5. [API Endpoints](./05-api-endpoints.md)
   - **Autenticación** (`/api/auth`)
   - **Usuarios** (`/api/usuarios`)
   - **Mascotas** (`/api/mascotas`)
   - **Recordatorios** (`/api/recordatorios`)
   - **Planes** (`/api/planes`)
   - **Catálogos** (`/api/catalogos`)

### 6. [Funcionalidades Especiales](./06-funcionalidades-especiales.md)
   - Sistema de recordatorios con flags de estado
   - Scheduler automático
   - Recordatorios repetitivos
   - Integración con Cloudinary
   - Manejo de zonas horarias

### 7. [Guía para Desarrolladores](./07-guia-desarrolladores.md)
   - Convenciones de código
   - Buenas prácticas
   - Testing
   - Manejo de errores
   - Logging

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| **Java** | 21 | Lenguaje de programación |
| **Spring Boot** | 3.5.7 | Framework principal |
| **Spring Data JPA** | 3.5.7 | ORM y persistencia |
| **Spring Security** | 6.x | Seguridad y autenticación |
| **PostgreSQL** | 16+ | Base de datos relacional |
| **JJWT** | 0.12.3 | Generación y validación de JWT |
| **Lombok** | Latest | Reducción de boilerplate |
| **Cloudinary** | 1.38.0 | Almacenamiento de imágenes |
| **Maven** | 3.9+ | Gestión de dependencias |

---

## 🚀 Inicio Rápido

### 1. Clonar el repositorio
```bash
git clone <url-del-repositorio>
cd BackendJavaPetCare-main
```

### 2. Configurar PostgreSQL
```sql
CREATE DATABASE PetCareBD;
```

### 3. Configurar `application.properties`
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/PetCareBD
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña

# Cloudinary (opcional, solo para imágenes)
cloudinary.cloud-name=tu_cloud_name
cloudinary.api-key=tu_api_key
cloudinary.api-secret=tu_api_secret
```

### 4. Ejecutar el proyecto
```bash
mvn spring-boot:run
```

### 5. Probar la API
```bash
# Health check
curl http://localhost:8080/api/auth/login

# Registro de usuario
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","alias":"testuser","contrasena":"123456"}'
```

---

## 📊 Estructura del Proyecto

```
src/main/java/com/petcarecompany/petcare_backend/
├── config/                    # Configuraciones (Security, JWT, Cloudinary)
├── controlador/              # Controllers (REST endpoints)
├── modelo/                   # Entidades JPA y DTOs
├── repositorio/              # Repositories (acceso a datos)
├── servicio/                 # Lógica de negocio
├── dto/                      # Data Transfer Objects
└── PetcareBackendApplication.java
```

---

## 🔑 Características Principales

### ✅ Sistema de Autenticación JWT
- Registro e inicio de sesión seguros
- Tokens JWT con expiración configurable
- Contraseñas encriptadas con BCrypt

### ✅ Gestión Completa de Mascotas
- CRUD de mascotas por usuario
- Soporte para especies y razas personalizadas
- Subida de fotos a Cloudinary

### ✅ Recordatorios Inteligentes
- Sistema de flags múltiples (pendiente, cercano, vencido, completado)
- Actualización automática cada 10 minutos
- Soporte para repeticiones (diaria, semanal, mensual, anual)

### ✅ Planes de Cuidado
- Creación de planes personalizados por mascota
- Recordatorios asociados a planes
- Gestión de documentación (fotos de documentos)

### ✅ Catálogos Dinámicos
- Especies y razas predefinidas
- Soporte para datos personalizados del usuario

---

## 🔐 Seguridad

- ✅ Spring Security con JWT
- ✅ Endpoints públicos y protegidos
- ✅ Validación de datos con Bean Validation
- ✅ Prevención de inyección SQL (JPA)
- ✅ CORS configurado
- ✅ Sessions stateless

---

## 📝 Notas Importantes

### ⚠️ Manejo de Fechas
El backend utiliza **`Instant`** (UTC) para todas las fechas:
- Frontend debe enviar fechas en formato ISO-8601 con zona horaria
- Backend almacena en UTC y devuelve en UTC
- El cliente es responsable de convertir a zona horaria local

### ⚠️ Cloudinary
- **Obligatorio** para funcionalidad de imágenes
- Configurar credenciales en `application.properties`
- Las imágenes se almacenan en la nube (no en servidor)

### ⚠️ Base de Datos
- PostgreSQL es **obligatorio** (no compatible con MySQL sin cambios)
- `ddl-auto=update` crea/actualiza tablas automáticamente
- Para producción, usar migraciones (Flyway/Liquibase)

---

## 📞 Soporte y Contacto

- **Documentación completa**: Ver archivos en `/doc`
- **Puerto por defecto**: 8080
- **Base URL**: `http://localhost:8080`

---

## 📄 Licencia

Este proyecto es parte del sistema PetCare. Todos los derechos reservados.

---

**Última actualización**: 17 de noviembre de 2025

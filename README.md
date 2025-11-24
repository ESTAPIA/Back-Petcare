# PetCare Backend

Backend de la aplicación PetCare - Sistema de gestión de mascotas con recordatorios, chat de IA y servicios veterinarios.

## 🚀 Tecnologías

- **Java 21**
- **Spring Boot 3.5.7**
- **PostgreSQL**
- **JWT Authentication**
- **Cloudinary** (para almacenamiento de imágenes)
- **Perplexity AI** (para chat inteligente)
- **Spring Mail** (para envío de emails)

## 📋 Requisitos previos

- Java 21 o superior
- Maven 3.9+
- PostgreSQL 17+
- Cuenta de Cloudinary
- API Key de Perplexity AI
- Cuenta de Gmail (para envío de emails)

## ⚙️ Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/ESTAPIA/Back-Petcare.git
cd Back-Petcare
```

### 2. Configurar la base de datos PostgreSQL

Crear la base de datos:

```sql
CREATE DATABASE PetCareBD;
```

### 3. Configurar variables de entorno

Crear un archivo `.env` en la raíz del proyecto basado en `.env.example`:

```bash
cp .env.example .env
```

Editar el archivo `.env` con tus credenciales:

```properties
# Base de datos
DB_URL=jdbc:postgresql://localhost:5432/PetCareBD
DB_USERNAME=postgres
DB_PASSWORD=tu_password

# JWT
JWT_SECRET=tu_secret_key_muy_larga_y_segura
JWT_EXPIRATION=86400000

# Cloudinary
CLOUDINARY_CLOUD_NAME=tu_cloud_name
CLOUDINARY_API_KEY=tu_api_key
CLOUDINARY_API_SECRET=tu_api_secret

# Perplexity AI
PERPLEXITY_API_KEY=tu_perplexity_api_key
PERPLEXITY_API_URL=https://api.perplexity.ai/chat/completions

# Email
MAIL_USERNAME=tu_email@gmail.com
MAIL_PASSWORD=tu_app_password_de_gmail

# Configuración de códigos de recuperación
RECUPERACION_CODIGO_EXPIRACION=900000
```

**Nota:** Para Gmail, debes generar una "Contraseña de aplicación" desde tu cuenta de Google.

### 4. Instalar dependencias

```bash
mvn clean install
```

## 🚀 Ejecutar la aplicación

### Modo desarrollo

```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8082`

### Compilar para producción

```bash
mvn clean package
java -jar target/petcare-backend-0.0.1-SNAPSHOT.jar
```

## 📚 Documentación de la API

La documentación completa de los endpoints está disponible en:

- [Endpoints principales](doc/05-api-endpoints.md)
- [Chat con IA](API_CHAT_DOCUMENTATION.md)
- [Recuperación de contraseña](API_RECUPERACION_CONTRASENA.md)

### Endpoints principales

#### Autenticación
- `POST /api/auth/register` - Registro de usuario
- `POST /api/auth/login` - Inicio de sesión
- `POST /api/recuperacion/solicitar-codigo` - Solicitar código de recuperación
- `POST /api/recuperacion/verificar-codigo` - Verificar código
- `POST /api/recuperacion/restablecer-contrasena` - Restablecer contraseña

#### Usuarios
- `GET /api/usuarios/perfil` - Obtener perfil
- `PUT /api/usuarios/perfil` - Actualizar perfil
- `POST /api/usuarios/perfil/imagen` - Subir imagen de perfil

#### Mascotas
- `GET /api/mascotas` - Listar mascotas del usuario
- `POST /api/mascotas` - Crear mascota
- `PUT /api/mascotas/{id}` - Actualizar mascota
- `DELETE /api/mascotas/{id}` - Eliminar mascota

#### Recordatorios
- `GET /api/recordatorios` - Listar recordatorios
- `POST /api/recordatorios` - Crear recordatorio
- `PUT /api/recordatorios/{id}` - Actualizar recordatorio
- `DELETE /api/recordatorios/{id}` - Eliminar recordatorio

#### Chat con IA
- `POST /api/chat/preguntar` - Hacer pregunta al chat
- `GET /api/chat/conversaciones` - Listar conversaciones
- `GET /api/chat/conversacion/{id}` - Obtener conversación específica

#### Planes
- `GET /api/planes` - Listar planes del usuario
- `POST /api/planes` - Crear plan
- `GET /api/planes/{id}` - Obtener plan específico
- `PUT /api/planes/{id}` - Actualizar plan
- `DELETE /api/planes/{id}` - Eliminar plan

## 🗂️ Estructura del proyecto

```
src/
├── main/
│   ├── java/com/petcarecompany/petcare_backend/
│   │   ├── config/          # Configuraciones (JWT, Security, Cloudinary)
│   │   ├── controlador/     # Controladores REST
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── modelo/          # Entidades JPA
│   │   ├── repositorio/     # Repositorios JPA
│   │   └── servicio/        # Lógica de negocio
│   └── resources/
│       └── application.properties
└── test/
```

## 🔒 Seguridad

- Autenticación basada en JWT
- Contraseñas encriptadas con BCrypt
- Protección contra CSRF
- Validación de datos de entrada
- Variables de entorno para credenciales sensibles

## 📝 Notas importantes

1. **No subir credenciales**: El archivo `.env` está en `.gitignore` para evitar subir credenciales al repositorio.
2. **App Password de Gmail**: Para usar Gmail SMTP, debes habilitar la verificación en dos pasos y generar una contraseña de aplicación.
3. **Cloudinary**: Regístrate en [cloudinary.com](https://cloudinary.com) para obtener tus credenciales.
4. **Perplexity AI**: Obtén tu API key desde [perplexity.ai](https://www.perplexity.ai).

## 🛠️ Desarrollo

### Modo de actualización de base de datos

El proyecto está configurado con `spring.jpa.hibernate.ddl-auto=update`, lo que significa que las tablas se crearán/actualizarán automáticamente.

Para producción, se recomienda cambiar a `validate` y usar migraciones con Flyway o Liquibase.

## 📄 Licencia

Este proyecto es privado y de uso exclusivo para PetCare Company.

## 👥 Contacto

Para más información, contacta al equipo de desarrollo.

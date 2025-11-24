# ⚡ Referencia Rápida - PetCare Backend

## 🚀 Inicio Rápido

### Ejecutar el Proyecto
```bash
# 1. Asegurar PostgreSQL corriendo
# 2. Base de datos 'PetCareBD' creada
# 3. Ejecutar:
mvn spring-boot:run
```

### URL Base
```
http://localhost:8080
```

---

## 🔑 Autenticación

### Obtener Token
```bash
# Registro
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","alias":"testuser","contrasena":"123456"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"alias":"testuser","contrasena":"123456"}'
```

### Usar Token
```bash
curl -H "Authorization: Bearer <tu_token>" \
  http://localhost:8080/api/mascotas
```

---

## 📍 Endpoints Principales

### Autenticación (Público)
- `POST /api/auth/registro` - Registrar usuario
- `POST /api/auth/login` - Iniciar sesión

### Usuarios (Protegido)
- `GET /api/usuario/perfil` - Ver perfil
- `PUT /api/usuario/perfil` - Actualizar perfil
- `POST /api/usuario/perfil/foto` - Subir foto

### Mascotas (Protegido)
- `GET /api/mascotas` - Listar mis mascotas
- `POST /api/mascotas` - Crear mascota (JSON)
- `POST /api/mascotas/con-imagen` - Crear con imagen
- `GET /api/mascotas/{id}` - Ver mascota
- `PUT /api/mascotas/{id}` - Actualizar mascota
- `DELETE /api/mascotas/{id}` - Eliminar mascota

### Recordatorios (Protegido)
- `GET /api/recordatorios` - Todos
- `GET /api/recordatorios/pendientes` - Solo pendientes
- `GET /api/recordatorios/cercanos` - Próximas 24h
- `GET /api/recordatorios/vencidos` - Atrasados
- `GET /api/recordatorios/completados` - Completados
- `POST /api/recordatorios` - Crear recordatorio
- `PUT /api/recordatorios/{id}` - Actualizar
- `PUT /api/recordatorios/{id}/completar` - Marcar completado
- `DELETE /api/recordatorios/{id}` - Eliminar

### Planes (Protegido)
- `GET /api/planes` - Listar planes
- `GET /api/planes/mascota/{idMascota}` - Planes de una mascota
- `POST /api/planes` - Crear plan
- `PUT /api/planes/{id}` - Actualizar plan
- `DELETE /api/planes/{id}` - Eliminar plan
- `GET /api/planes/{id}/recordatorios` - Recordatorios del plan
- `POST /api/planes/recordatorios` - Crear recordatorio en plan

### Catálogos (Público)
- `GET /api/catalogos/especies` - Listar especies
- `GET /api/catalogos/razas?especie=Perro` - Razas por especie

---

## 🗄️ Modelos Principales

### Usuario
```json
{
  "id": 1,
  "email": "test@test.com",
  "alias": "testuser",
  "fotoPerfil": "https://...",
  "fechaRegistro": "2025-01-15T10:00:00Z",
  "activo": true
}
```

### Mascota
```json
{
  "idMascota": 1,
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado",
  "fotoUrl": "https://...",
  "activo": true
}
```

### Recordatorio
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida",
  "descripcion": "Alimento para Max",
  "fechaHora": "2025-01-20T10:00:00Z",
  "tipo": "COMPRA",
  "repetir": "SEMANAL",
  "esPendiente": true,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": false,
  "notas": "Royal Canin 10kg"
}
```

### Plan
```json
{
  "idPlan": 1,
  "nombre": "Plan de Vacunación",
  "descripcion": "Control anual",
  "icono": "💉",
  "idMascota": 1,
  "nombreMascota": "Max",
  "activo": true
}
```

---

## 🔧 Configuración Mínima

### `application.properties`
```properties
# Puerto
server.port=8080

# Base de datos
spring.datasource.url=jdbc:postgresql://localhost:5432/PetCareBD
spring.datasource.username=postgres
spring.datasource.password=tu_password

# JWT
jwt.secret=clave_minimo_32_caracteres_segura
jwt.expiration=86400000

# Cloudinary (opcional)
cloudinary.cloud-name=tu_cloud_name
cloudinary.api-key=tu_api_key
cloudinary.api-secret=tu_api_secret
```

---

## 📊 Base de Datos

### Tablas Principales
- `usuarios` - Usuarios del sistema
- `mascotas` - Mascotas de los usuarios
- `recordatorios_generales` - Recordatorios no asociados a planes
- `planes` - Planes de cuidado por mascota
- `recordatorios_planes` - Recordatorios dentro de planes
- `especies` - Catálogo de especies
- `razas` - Catálogo de razas

---

## 🚨 Troubleshooting Rápido

### Error: Puerto en uso
```properties
# Cambiar puerto en application.properties
server.port=8081
```

### Error: No conecta a PostgreSQL
```bash
# Verificar que PostgreSQL está corriendo
# Windows
pg_ctl status

# Linux/Mac
sudo systemctl status postgresql
```

### Error: Token inválido
- Verificar que el header es: `Authorization: Bearer <token>`
- El token expira en 24 horas, obtener uno nuevo

### Error: Cloudinary no configurado
- Configurar credenciales correctas en `application.properties`
- O evitar endpoints con imágenes

---

## 📝 Comandos Maven

```bash
# Compilar
mvn clean compile

# Ejecutar
mvn spring-boot:run

# Tests
mvn test

# Crear JAR
mvn clean package

# Limpiar
mvn clean
```

---

## 🔍 Estructura del Proyecto

```
src/main/java/com/petcarecompany/petcare_backend/
├── config/          # Configuraciones (Security, JWT, Cloudinary)
├── controlador/     # REST Controllers
├── modelo/          # Entidades JPA + DTOs
├── repositorio/     # Repositories (JPA)
└── servicio/        # Lógica de negocio

src/main/resources/
└── application.properties
```

---

## 📚 Documentación Completa

Para información detallada, ver:

1. [README.md](./README.md) - Índice general
2. [01-instalacion-configuracion.md](./01-instalacion-configuracion.md) - Instalación
3. [02-arquitectura.md](./02-arquitectura.md) - Arquitectura
4. [03-modelos-datos.md](./03-modelos-datos.md) - Modelos y BD
5. [04-seguridad-autenticacion.md](./04-seguridad-autenticacion.md) - JWT y Security
6. [05-api-endpoints.md](./05-api-endpoints.md) - Todos los endpoints
7. [06-funcionalidades-especiales.md](./06-funcionalidades-especiales.md) - Scheduler, Cloudinary
8. [07-guia-desarrolladores.md](./07-guia-desarrolladores.md) - Buenas prácticas

---

## 🎯 Características Clave

### Sistema de Recordatorios con 4 Flags
- ✅ **Pendiente**: Por hacer
- 🟠 **Cercano**: < 24 horas
- 🔴 **Vencido**: Ya pasó
- ✅ **Completado**: Hecho

### Scheduler Automático
- Ejecuta cada 10 minutos
- Actualiza flags automáticamente

### Repeticiones
- Ninguno, Diario, Semanal, Mensual, Anual
- Crea siguiente recordatorio al completar

### Seguridad
- JWT con expiración 24h
- BCrypt para contraseñas
- Sessions stateless
- Endpoints públicos y protegidos

---

**Última actualización**: 17 de noviembre de 2025

# 🌐 API Endpoints - PetCare Backend

## 📋 Tabla de Contenidos
1. [Información General](#información-general)
2. [Autenticación](#autenticación-apiauthentication)
3. [Usuarios](#usuarios-apiusuario)
4. [Mascotas](#mascotas-apimascotas)
5. [Recordatorios](#recordatorios-apirecordatorios)
6. [Planes](#planes-apiplanes)
7. [Catálogos](#catálogos-apicatalogos)
8. [Códigos de Respuesta](#códigos-de-respuesta)

---

## 📌 Información General

### Base URL
```
http://localhost:8080
```

### Headers Comunes

#### Para Endpoints Públicos
```
Content-Type: application/json
```

#### Para Endpoints Protegidos
```
Content-Type: application/json
Authorization: Bearer <tu_token_jwt>
```

### Formato de Fechas
Todas las fechas usan formato **ISO-8601** con UTC:
```
2025-01-15T10:30:00Z
```

---

## 🔐 Autenticación (`/api/auth`)

Endpoints **públicos** (no requieren token).

### 1. Registro de Usuario

**POST** `/api/auth/registro`

**Descripción**: Registra un nuevo usuario en el sistema.

**Request Body**:
```json
{
  "email": "usuario@example.com",
  "alias": "miusuario",
  "contrasena": "123456"
}
```

**Validaciones**:
- `email`: Formato válido, único
- `alias`: 3-50 caracteres, único
- `contrasena`: Mínimo 6 caracteres

**Response (201 Created)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "alias": "miusuario",
  "email": "usuario@example.com",
  "mensaje": "Usuario registrado exitosamente"
}
```

**Errores Comunes**:
```json
// 400 - Email duplicado
"El email ya está registrado"

// 400 - Alias duplicado
"El alias ya está en uso"
```

**Ejemplo curl**:
```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "alias": "testuser",
    "contrasena": "123456"
  }'
```

---

### 2. Inicio de Sesión

**POST** `/api/auth/login`

**Descripción**: Autentica un usuario y devuelve un token JWT.

**Request Body**:
```json
{
  "alias": "miusuario",
  "contrasena": "123456"
}
```

**Response (200 OK)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "alias": "miusuario",
  "email": "usuario@example.com",
  "mensaje": "Inicio de sesión exitoso"
}
```

**Errores**:
```json
// 401 - Credenciales inválidas
"Credenciales inválidas"

// 401 - Usuario inactivo
"Usuario inactivo"
```

**Ejemplo curl**:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "alias": "testuser",
    "contrasena": "123456"
  }'
```

---

## 👤 Usuarios (`/api/usuario`)

Endpoints **protegidos** (requieren token JWT).

### 1. Obtener Perfil

**GET** `/api/usuario/perfil`

**Headers**:
```
Authorization: Bearer <token>
```

**Response (200 OK)**:
```json
{
  "id": 1,
  "email": "usuario@example.com",
  "alias": "miusuario",
  "fotoPerfil": "https://cloudinary.com/...",
  "fechaRegistro": "2025-01-15T10:00:00Z",
  "activo": true
}
```

---

### 2. Actualizar Perfil

**PUT** `/api/usuario/perfil`

**Request Body**:
```json
{
  "email": "nuevo@example.com",
  "alias": "nuevoalias"
}
```

**Response (200 OK)**:
```json
{
  "id": 1,
  "email": "nuevo@example.com",
  "alias": "nuevoalias",
  "fotoPerfil": "https://cloudinary.com/...",
  "fechaRegistro": "2025-01-15T10:00:00Z",
  "activo": true
}
```

**Validaciones**:
- Alias y email deben ser únicos
- No se puede cambiar a alias/email ya existente

---

### 3. Actualizar Foto de Perfil

**POST** `/api/usuario/perfil/foto`

**Content-Type**: `multipart/form-data`

**Form Data**:
```
file: <archivo de imagen>
```

**Validaciones**:
- Solo formatos de imagen (JPEG, PNG, etc.)
- Tamaño máximo: 5 MB

**Response (200 OK)**:
```json
{
  "id": 1,
  "email": "usuario@example.com",
  "alias": "miusuario",
  "fotoPerfil": "https://res.cloudinary.com/xxx/image/upload/v123/users/xxx.jpg",
  "fechaRegistro": "2025-01-15T10:00:00Z",
  "activo": true
}
```

**Ejemplo Postman**:
1. Method: POST
2. URL: `http://localhost:8080/api/usuario/perfil/foto`
3. Headers: `Authorization: Bearer <token>`
4. Body → form-data
5. Key: `file` (tipo: File)
6. Value: Seleccionar imagen

---

## 🐾 Mascotas (`/api/mascotas`)

Endpoints **protegidos** (requieren token JWT).

### 1. Crear Mascota (JSON)

**POST** `/api/mascotas`

**Content-Type**: `application/json`

**Request Body**:
```json
{
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado",
  "fotoUrl": null
}
```

**Campos Obligatorios**:
- `nombre`: String
- `especie`: String

**Campos Opcionales**:
- `raza`: String
- `fechaNacimiento`: LocalDate (YYYY-MM-DD)
- `genero`: String
- `peso`: BigDecimal
- `color`: String
- `fotoUrl`: String (URL)

**Response (201 Created)**:
```json
{
  "idMascota": 1,
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "especiePersonalizada": false,
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado",
  "fotoUrl": null,
  "activo": true,
  "fechaRegistro": "2025-01-15T14:30:00Z",
  "nombreUsuario": "miusuario"
}
```

---

### 2. Crear Mascota con Imagen

**POST** `/api/mascotas/con-imagen`

**Content-Type**: `multipart/form-data`

**Form Data**:
```
mascota: {
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever"
}
imagen: <archivo de imagen> (opcional)
```

**Response (201 Created)**:
```json
{
  "idMascota": 2,
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "fotoUrl": "https://res.cloudinary.com/xxx/image/upload/v123/pets/xxx.jpg",
  "activo": true,
  "fechaRegistro": "2025-01-15T14:35:00Z",
  "nombreUsuario": "miusuario"
}
```

---

### 3. Obtener Todas Mis Mascotas

**GET** `/api/mascotas`

**Response (200 OK)**:
```json
[
  {
    "idMascota": 1,
    "nombre": "Max",
    "especie": "Perro",
    "raza": "Golden Retriever",
    "fechaNacimiento": "2020-05-15",
    "genero": "Macho",
    "peso": 25.5,
    "color": "Dorado",
    "fotoUrl": "https://cloudinary.com/...",
    "activo": true,
    "fechaRegistro": "2025-01-15T14:30:00Z",
    "nombreUsuario": "miusuario"
  },
  {
    "idMascota": 2,
    "nombre": "Luna",
    "especie": "Gato",
    "raza": "Siamés",
    "fechaNacimiento": "2021-03-10",
    "genero": "Hembra",
    "peso": 4.2,
    "color": "Crema",
    "fotoUrl": null,
    "activo": true,
    "fechaRegistro": "2025-01-15T15:00:00Z",
    "nombreUsuario": "miusuario"
  }
]
```

---

### 4. Obtener Mascota por ID

**GET** `/api/mascotas/{idMascota}`

**Ejemplo**: `GET /api/mascotas/1`

**Response (200 OK)**:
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
  "fotoUrl": "https://cloudinary.com/...",
  "activo": true,
  "fechaRegistro": "2025-01-15T14:30:00Z",
  "nombreUsuario": "miusuario"
}
```

**Errores**:
```json
// 404 - No encontrada
"Mascota no encontrada"

// 400 - No pertenece al usuario
"La mascota no pertenece al usuario"
```

---

### 5. Actualizar Mascota (JSON)

**PUT** `/api/mascotas/{idMascota}`

**Content-Type**: `application/json`

**Request Body**:
```json
{
  "nombre": "Max Actualizado",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "peso": 27.0,
  "color": "Dorado oscuro"
}
```

**Response (200 OK)**:
```json
{
  "idMascota": 1,
  "nombre": "Max Actualizado",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "peso": 27.0,
  "color": "Dorado oscuro",
  "fotoUrl": "https://cloudinary.com/...",
  "activo": true,
  "fechaRegistro": "2025-01-15T14:30:00Z",
  "nombreUsuario": "miusuario"
}
```

---

### 6. Actualizar Mascota con Imagen

**PUT** `/api/mascotas/{idMascota}/con-imagen`

**Content-Type**: `multipart/form-data`

**Form Data**:
```
mascota: {"nombre": "Max", "especie": "Perro"}
imagen: <nueva imagen> (opcional)
```

---

### 7. Eliminar Mascota

**DELETE** `/api/mascotas/{idMascota}`

**Descripción**: Realiza un "soft delete" (marca como inactiva).

**Response (200 OK)**:
```json
"Mascota eliminada exitosamente"
```

---

## ⏰ Recordatorios (`/api/recordatorios`)

Endpoints **protegidos** (requieren token JWT).

### 1. Crear Recordatorio

**POST** `/api/recordatorios`

**Request Body**:
```json
{
  "titulo": "Comprar comida para Max",
  "descripcion": "Comprar 10kg de alimento Royal Canin",
  "fechaHora": "2025-01-20T10:00:00Z",
  "tipo": "COMPRA",
  "repetir": "NINGUNO",
  "notas": "Recordar cupón de descuento"
}
```

**Campos Obligatorios**:
- `titulo`: String (200 caracteres máx)
- `fechaHora`: Instant (formato ISO-8601)

**Campos Opcionales**:
- `descripcion`: String (500 caracteres máx)
- `tipo`: Enum (`COMPRA`, `CITA`, `ADMINISTRATIVO`, `MEDICAMENTO`, `LIMPIEZA`, `OTRO`)
- `repetir`: Enum (`NINGUNO`, `DIARIO`, `SEMANAL`, `MENSUAL`, `ANUAL`)
- `notas`: String (500 caracteres máx)

**Response (201 Created)**:
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida para Max",
  "descripcion": "Comprar 10kg de alimento Royal Canin",
  "fechaHora": "2025-01-20T10:00:00Z",
  "tipo": "COMPRA",
  "repetir": "NINGUNO",
  "esPendiente": true,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": false,
  "fechaCompletado": null,
  "notas": "Recordar cupón de descuento",
  "activo": true,
  "fechaCreacion": "2025-01-15T16:00:00Z"
}
```

---

### 2. Obtener Todos los Recordatorios

**GET** `/api/recordatorios`

**Response (200 OK)**:
```json
[
  {
    "idRecordatorio": 1,
    "titulo": "Comprar comida para Max",
    "fechaHora": "2025-01-20T10:00:00Z",
    "tipo": "COMPRA",
    "esPendiente": true,
    "esCercano": false,
    "esVencido": false,
    "esCompletado": false
  },
  {
    "idRecordatorio": 2,
    "titulo": "Cita veterinario",
    "fechaHora": "2025-01-16T14:00:00Z",
    "tipo": "CITA",
    "esPendiente": true,
    "esCercano": true,
    "esVencido": false,
    "esCompletado": false
  }
]
```

---

### 3. Obtener Recordatorios Cercanos

**GET** `/api/recordatorios/cercanos`

**Descripción**: Recordatorios que están a menos de 24 horas de su fecha programada.

**Response (200 OK)**:
```json
[
  {
    "idRecordatorio": 2,
    "titulo": "Cita veterinario",
    "fechaHora": "2025-01-16T14:00:00Z",
    "tipo": "CITA",
    "esPendiente": true,
    "esCercano": true,
    "esVencido": false,
    "esCompletado": false
  }
]
```

---

### 4. Obtener Recordatorios Vencidos

**GET** `/api/recordatorios/vencidos`

**Descripción**: Recordatorios cuya fecha ya pasó y no han sido completados.

---

### 5. Obtener Recordatorios Pendientes

**GET** `/api/recordatorios/pendientes`

**Descripción**: Todos los recordatorios que no están vencidos ni completados.

---

### 6. Obtener Recordatorios Completados

**GET** `/api/recordatorios/completados`

---

### 7. Obtener Recordatorio por ID

**GET** `/api/recordatorios/{id}`

---

### 8. Actualizar Recordatorio

**PUT** `/api/recordatorios/{id}`

**Request Body**:
```json
{
  "titulo": "Título actualizado",
  "descripcion": "Descripción actualizada",
  "fechaHora": "2025-01-21T10:00:00Z",
  "tipo": "CITA",
  "repetir": "SEMANAL"
}
```

---

### 9. Marcar como Completado

**PUT** `/api/recordatorios/{id}/completar`

**Descripción**: Marca el recordatorio como completado. Si tiene repetición, crea automáticamente el siguiente.

**Response (200 OK)**:
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida para Max",
  "esPendiente": false,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": true,
  "fechaCompletado": "2025-01-15T16:30:00Z"
}
```

---

### 10. Crear Siguiente Recordatorio Manualmente

**POST** `/api/recordatorios/{id}/crear-siguiente`

**Descripción**: Crea manualmente el siguiente recordatorio basado en la repetición configurada.

---

### 11. Eliminar Recordatorio

**DELETE** `/api/recordatorios/{id}`

**Response (200 OK)**:
```json
{
  "mensaje": "Recordatorio eliminado exitosamente"
}
```

---

### 12. Sincronizar Notificaciones

**GET** `/api/recordatorios/sincronizar-notificaciones`

**Descripción**: Obtiene recordatorios para sincronizar con el sistema de notificaciones del frontend.

---

## 📋 Planes (`/api/planes`)

Endpoints **protegidos** (requieren token JWT).

### 1. Obtener Todos los Planes

**GET** `/api/planes`

**Headers**:
```
alias: miusuario
```

**Response (200 OK)**:
```json
[
  {
    "idPlan": 1,
    "nombre": "Plan de Vacunación Max",
    "descripcion": "Plan anual de vacunas",
    "icono": "💉",
    "idMascota": 1,
    "nombreMascota": "Max",
    "activo": true,
    "fechaCreacion": "2025-01-15T10:00:00Z"
  }
]
```

---

### 2. Obtener Planes por Mascota

**GET** `/api/planes/mascota/{idMascota}`

---

### 3. Obtener Plan por ID

**GET** `/api/planes/{idPlan}`

---

### 4. Crear Plan

**POST** `/api/planes`

**Request Body**:
```json
{
  "nombre": "Plan de Vacunación",
  "descripcion": "Control anual de vacunas",
  "icono": "💉",
  "idMascota": 1
}
```

**Response (201 Created)**:
```json
{
  "idPlan": 1,
  "nombre": "Plan de Vacunación",
  "descripcion": "Control anual de vacunas",
  "icono": "💉",
  "idMascota": 1,
  "nombreMascota": "Max",
  "activo": true,
  "fechaCreacion": "2025-01-15T17:00:00Z"
}
```

---

### 5. Actualizar Plan

**PUT** `/api/planes/{idPlan}`

---

### 6. Eliminar Plan

**DELETE** `/api/planes/{idPlan}`

**Response (204 No Content)**

---

### 7. Buscar Planes

**GET** `/api/planes/buscar?query=vacuna`

---

### 8. Obtener Recordatorios de un Plan

**GET** `/api/planes/{idPlan}/recordatorios`

---

### 9. Crear Recordatorio en Plan

**POST** `/api/planes/recordatorios`

**Request Body**:
```json
{
  "titulo": "Primera dosis",
  "descripcion": "Vacuna antirrábica",
  "fechaHora": "2025-02-01T10:00:00Z",
  "tipo": "MEDICAMENTO",
  "repetir": "ANUAL",
  "idPlan": 1
}
```

---

### 10. Actualizar Recordatorio de Plan

**PUT** `/api/planes/recordatorios/{idRecordatorioPlan}`

---

### 11. Eliminar Recordatorio de Plan

**DELETE** `/api/planes/recordatorios/{idRecordatorioPlan}`

---

## 🗂️ Catálogos (`/api/catalogos`)

Endpoints **públicos** (no requieren token).

### 1. Obtener Especies

**GET** `/api/catalogos/especies`

**Response (200 OK)**:
```json
[
  {
    "id": 1,
    "nombre": "Perro",
    "descripcion": "Canis lupus familiaris"
  },
  {
    "id": 2,
    "nombre": "Gato",
    "descripcion": "Felis catus"
  }
]
```

---

### 2. Obtener Especies con Personalizadas

**GET** `/api/catalogos/especies/todas`

**Descripción**: Incluye especies del catálogo + especies personalizadas creadas por usuarios.

---

### 3. Obtener Razas por ID de Especie

**GET** `/api/catalogos/especies/{especieId}/razas`

**Ejemplo**: `GET /api/catalogos/especies/1/razas`

**Response (200 OK)**:
```json
[
  {
    "id": 1,
    "nombre": "Golden Retriever",
    "descripcion": "Raza grande, amigable"
  },
  {
    "id": 2,
    "nombre": "Labrador",
    "descripcion": "Raza mediana, activa"
  }
]
```

---

### 4. Obtener Razas por Nombre de Especie

**GET** `/api/catalogos/razas?especie=Perro`

---

### 5. Obtener Razas con Personalizadas

**GET** `/api/catalogos/razas/todas?especie=Perro`

---

## 📊 Códigos de Respuesta

| Código | Significado | Uso |
|--------|-------------|-----|
| **200** | OK | Petición exitosa (GET, PUT) |
| **201** | Created | Recurso creado exitosamente (POST) |
| **204** | No Content | Eliminación exitosa (DELETE) |
| **400** | Bad Request | Datos inválidos o errores de validación |
| **401** | Unauthorized | Token inválido o faltante |
| **403** | Forbidden | Sin permisos para acceder al recurso |
| **404** | Not Found | Recurso no encontrado |
| **500** | Internal Server Error | Error interno del servidor |

---

## 🔍 Ejemplos de Uso con curl

### Flujo Completo

```bash
# 1. Registrar usuario
TOKEN=$(curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","alias":"testuser","contrasena":"123456"}' \
  | jq -r '.token')

# 2. Crear mascota
curl -X POST http://localhost:8080/api/mascotas \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"nombre":"Max","especie":"Perro","raza":"Golden Retriever"}'

# 3. Crear recordatorio
curl -X POST http://localhost:8080/api/recordatorios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "titulo":"Cita veterinario",
    "fechaHora":"2025-01-20T10:00:00Z",
    "tipo":"CITA"
  }'

# 4. Obtener mis mascotas
curl -X GET http://localhost:8080/api/mascotas \
  -H "Authorization: Bearer $TOKEN"
```

---

**Última actualización**: 17 de noviembre de 2025

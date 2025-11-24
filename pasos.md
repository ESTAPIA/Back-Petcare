# Pasos de Configuración - PetCare Backend

## 1. Configuración Inicial del Proyecto

### Tecnologías Utilizadas
- **Spring Boot**: 3.5.7
- **Java**: 21
- **Base de Datos**: PostgreSQL
- **Puerto**: 5432
- **Nombre BD**: PetCareBD

### Dependencias Principales
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter Web
- PostgreSQL Driver
- Lombok

## 2. Configuración de Base de Datos

### Conexión PostgreSQL
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/PetCareBD
spring.datasource.username=postgres
spring.datasource.password=post
```

**Notas:**
- Asegúrate de tener PostgreSQL instalado y corriendo en el puerto 5432
- Crea la base de datos `PetCareBD` antes de ejecutar la aplicación
- Modifica el username y password según tu configuración local

### Configuración JPA/Hibernate
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

- `ddl-auto=update`: Actualiza el esquema automáticamente sin perder datos
- `show-sql=true`: Muestra las consultas SQL en la consola

## 3. Configuración del Servidor
- **Puerto de la aplicación**: 8080
- **URL base**: http://localhost:8080

## 4. API de Autenticación

### Modelo Usuario
- **Campos**:
  - `id`: Long (auto-generado)
  - `email`: String (único, obligatorio)
  - `alias`: String (único, obligatorio)
  - `contrasena`: String (encriptada con BCrypt)
  - `fecha_registro`: LocalDateTime (auto-generado)
  - `activo`: Boolean (por defecto true)

### Endpoints Disponibles

#### 1. Registro de Usuario
```http
POST http://localhost:8080/api/auth/registro
Content-Type: application/json

{
  "email": "usuario@example.com",
  "alias": "miusuario",
  "contrasena": "password123"
}
```

**Respuesta exitosa (201)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "alias": "miusuario",
  "email": "usuario@example.com",
  "mensaje": "Usuario registrado exitosamente"
}
```

#### 2. Inicio de Sesión
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "alias": "miusuario",
  "contrasena": "password123"
}
```

**Respuesta exitosa (200)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "alias": "miusuario",
  "email": "usuario@example.com",
  "mensaje": "Inicio de sesión exitoso"
}
```

### Seguridad Implementada
- ✅ Contraseñas encriptadas con BCrypt
- ✅ Tokens JWT para autenticación (JJWT 0.12.3 - API moderna)
- ✅ Validación de datos con Bean Validation
- ✅ CSRF deshabilitado (API REST)
- ✅ Sesiones stateless
- ✅ Endpoints públicos: `/api/auth/**` y `/error` (necesario para errores de validación)

### Cambios Técnicos
- **JJWT 0.12.3**: Se usa la API moderna sin métodos deprecados
  - `setSubject()` → `subject()`
  - `setIssuedAt()` → `issuedAt()`
  - `setExpiration()` → `expiration()`
  - `signWith(key, algorithm)` → `signWith(key)`
  - `parserBuilder()` → `parser()`
  - `setSigningKey()` → `verifyWith()`
  - `parseClaimsJws()` → `parseSignedClaims()`

### Validaciones
- **Email**: formato válido y único
- **Alias**: 3-50 caracteres y único
- **Contraseña**: mínimo 6 caracteres

**Errores de Validación:**
Si envías datos inválidos, recibirás un 400 Bad Request con detalles:
```json
{
  "timestamp": "2025-01-05T18:53:11.546-05:00",
  "status": 400,
  "error": "Bad Request",
  "message": "La contraseña debe tener al menos 6 caracteres",
  "path": "/api/auth/registro"
}
```

**Nota importante:** El endpoint `/error` debe estar permitido en Spring Security para que las validaciones funcionen correctamente en Postman.

## 5. API de Mascotas

### Modelo Mascota
- **Campos**:
  - `id_mascota`: Long (auto-generado)
  - `id_usuario`: Long (FK a usuarios)
  - `nombre`: String (obligatorio)
  - `especie`: String (obligatorio)
  - `raza`: String (opcional)
  - `fecha_nacimiento`: LocalDate (opcional)
  - `genero`: String (opcional)
  - `peso`: BigDecimal (opcional)
  - `color`: String (opcional)
  - `foto_url`: String (opcional)
  - `activo`: Boolean (por defecto true)
  - `fecha_registro`: LocalDateTime (auto-generado)

### Endpoints Disponibles (Protegidos con JWT)

**IMPORTANTE**: Todos estos endpoints requieren el header `Authorization: Bearer <token>`

#### 1. Crear Mascota
```http
POST http://localhost:8080/api/mascotas
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado",
  "fotoUrl": "https://example.com/max.jpg"
}
```

**Respuesta (201)**:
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
  "fotoUrl": "https://example.com/max.jpg",
  "activo": true,
  "fechaRegistro": "2025-01-05T20:30:00",
  "nombreUsuario": "miusuario"
}
```

#### 2. Obtener Todas Mis Mascotas
```http
GET http://localhost:8080/api/mascotas
Authorization: Bearer <tu_token_jwt>
```

**Respuesta (200)**: Array de mascotas

#### 3. Obtener Mascota por ID
```http
GET http://localhost:8080/api/mascotas/1
Authorization: Bearer <tu_token_jwt>
```

#### 4. Actualizar Mascota
```http
PUT http://localhost:8080/api/mascotas/1
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "nombre": "Max",
  "especie": "Perro",
  "raza": "Golden Retriever",
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 27.0,
  "color": "Dorado",
  "fotoUrl": "https://example.com/max.jpg"
}
```

#### 5. Eliminar Mascota (Soft Delete)
```http
DELETE http://localhost:8080/api/mascotas/1
Authorization: Bearer <tu_token_jwt>
```

### Seguridad Implementada
- ✅ Autenticación JWT obligatoria
- ✅ Usuario solo puede ver/modificar sus propias mascotas
- ✅ Soft delete (marca como inactivo, no borra)
- ✅ Relación CASCADE: si borras usuario, se borran mascotas

### Flujo de Trabajo en Postman

1. **Login y guardar token**:
```javascript
// En Tests de la request de login:
pm.environment.set("jwt", pm.response.json().token);
```

2. **Crear mascota**:
   - POST a `/api/mascotas`
   - Header: `Authorization: Bearer {{jwt}}`
   - Body: JSON con datos de mascota

3. **Listar mascotas**:
   - GET a `/api/mascotas`
   - Header: `Authorization: Bearer {{jwt}}`

### Validaciones de Mascota
- **nombre**: obligatorio, máx 100 caracteres
- **especie**: obligatorio, máx 50 caracteres
- **raza**: opcional, máx 100 caracteres
- **peso**: opcional, formato decimal (5,2)
- **genero**: opcional, máx 20 caracteres

**Formato de Errores de Validación:**

Si envías datos inválidos, recibirás un 400 Bad Request con este formato:

```json
{
  "error": "Errores de validación",
  "status": 400,
  "errores": {
    "nombre": "El nombre es obligatorio",
    "especie": "La especie es obligatoria"
  }
}
```

**Ejemplo de error con un solo campo:**

```json
{
  "error": "Errores de validación",
  "status": 400,
  "errores": {
    "nombre": "El nombre es obligatorio"
  }
}```

**Ejemplo de error genérico (no de validación):**

```json
{
  "error": "Usuario no encontrado",
  "status": 400
}
```

**Cómo usar en el Frontend:**
```typescript
try {
  const response = await fetch('/api/mascotas', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(mascotaData)
  });

  if (!response.ok) {
    const errorData = await response.json();
    
    // Si tiene campo "errores", son errores de validación por campo
    if (errorData.errores) {
      // errorData.errores = { nombre: "El nombre es obligatorio", ... }
      Object.keys(errorData.errores).forEach(campo => {
        mostrarErrorEnCampo(campo, errorData.errores[campo]);
      });
    } else {
      // Error genérico
      mostrarErrorGeneral(errorData.error);
    }
  }
} catch (error) {
  // Error de red
  mostrarErrorGeneral('Error de conexión');
}
```

## 6. Gestión de Imágenes con Cloudinary

### Configuración de Cloudinary

**IMPORTANTE:** Antes de usar, configura tus credenciales en `application.properties`:

```properties
cloudinary.cloud-name=tu-cloud-name-real-de-cloudinary
cloudinary.api-key=123456789012345
cloudinary.api-secret=abcdefghijklmnopqrstuvwxyz123456
```

**⚠️ Si no configuras estas credenciales correctamente, la aplicación NO ARRANCARÁ.**

**Cómo obtener tus credenciales:**
1. Ve a https://cloudinary.com/users/register/free
2. Regístrate o inicia sesión
3. En el Dashboard verás:
   - **Cloud Name**: `dxyourcloudname`
   - **API Key**: `123456789012345`
   - **API Secret**: `abcdefghijklmnopqrstuvwxyz`
4. Copia estos valores a `application.properties`

### Optimización Automática
- **Calidad**: `q_auto:good` - Balance perfecto tamaño/calidad
- **Tamaño máximo**: 800x800px
- **Formato**: Automático (WebP para navegadores modernos)
- **Compresión**: 40-80% sin pérdida visible
- **Ejemplo**: Foto de 3-5MB se reduce a 200-500KB

### API de Usuario

#### 1. Obtener Perfil
```http
GET http://localhost:8080/api/usuario/perfil
Authorization: Bearer <tu_token_jwt>
```

**Respuesta (200)**:
```json
{
  "id": 1,
  "email": "usuario@example.com",
  "alias": "miusuario",
  "fotoPerfil": "https://res.cloudinary.com/.../imagen.jpg",
  "fechaRegistro": "2025-01-05T20:30:00",
  "activo": true
}
```

#### 2. Actualizar Perfil (Email y/o Alias)
```http
PUT http://localhost:8080/api/usuario/perfil
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "email": "nuevo@example.com",
  "alias": "nuevoalias"
}
```

**Respuesta (200)**:
```json
{
  "id": 1,
  "email": "nuevo@example.com",
  "alias": "nuevoalias",
  "fotoPerfil": "https://...",
  "fechaRegistro": "2025-01-05T20:30:00",
  "activo": true,
  "nuevoToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**IMPORTANTE**: Si cambias el `alias`, la respuesta incluirá un campo `nuevoToken`. Debes:
1. Guardar este nuevo token
2. Usarlo en futuras peticiones
3. El token anterior ya NO funcionará

**En Postman (Tests):**
```javascript
// Actualizar token automáticamente si cambió el alias
const response = pm.response.json();
if (response.nuevoToken) {
    pm.environment.set("jwt", response.nuevoToken);
    console.log("⚠️ Token actualizado porque cambiaste el alias");
}
```

#### 3. Cambiar Contraseña
```http
PUT http://localhost:8080/api/usuario/perfil
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "contrasenaActual": "password123",
  "contrasenaNueva": "newpassword456"
}
```

#### 4. Actualizar Foto de Perfil
```http
POST http://localhost:8080/api/usuario/perfil/foto
Authorization: Bearer <tu_token_jwt>
Content-Type: multipart/form-data

file: [seleccionar archivo de imagen]
```

**Validaciones:**
- Solo imágenes (image/*)
- Máximo 5MB
- Formatos: JPG, PNG, GIF, WebP

### API de Mascotas con Imágenes

**IMPORTANTE**: Ahora hay **DOS formas** de crear/actualizar mascotas:

#### Opción A: Sin Imagen (Más común, más rápido)

**1. Crear Mascota SIN imagen**
```http
POST http://localhost:8080/api/mascotas
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado"
}
```

**2. Actualizar Mascota SIN cambiar imagen**
```http
PUT http://localhost:8080/api/mascotas/1
Authorization: Bearer <tu_token_jwt>
Content-Type: application/json

{
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 27.0,
  "color": "Dorado"
}
```

#### Opción B: Con Imagen (Cuando necesitas subir foto)

**1. Crear Mascota CON imagen**
```http
POST http://localhost:8080/api/mascotas/con-imagen
Authorization: Bearer <tu_token_jwt>
Content-Type: multipart/form-data

mascota: {
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado"
}
imagen: [archivo opcional]
```

**2. Actualizar Mascota CON cambio de imagen**
```http
PUT http://localhost:8080/api/mascotas/1/con-imagen
Authorization: Bearer <tu_token_jwt>
Content-Type: multipart/form-data

mascota: {
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 27.0,
  "color": "Dorado"
}
imagen: [nuevo archivo opcional]
```

### Uso en Postman (rápido)

**Opción A: JSON (sin imagen) - RECOMENDADO para mayoría de casos**

1. Método: POST
2. URL: `http://localhost:8080/api/mascotas`
3. Headers:
   - `Authorization: Bearer {{jwt}}`
   - `Content-Type: application/json`
4. Body → raw → JSON:
```json
{
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false,
  "fechaNacimiento": "2020-05-15",
  "genero": "Macho",
  "peso": 25.5,
  "color": "Dorado"
}
```

**Opción B: Multipart (con imagen) - Solo cuando necesites subir foto**

1. Método: POST
2. URL: `http://localhost:8080/api/mascotas/con-imagen`
3. Headers:
   - `Authorization: Bearer {{jwt}}`
   - NO agregar `Content-Type` manualmente (Postman lo hace automático)
4. Body → form-data:
   - Key: `mascota`, Type: Text, Value: JSON de la mascota
   - Key: `imagen`, Type: File, Value: Seleccionar archivo

### Errores Comunes y Soluciones

1. **400 Bad Request**: Datos inválidos en el cuerpo de la solicitud.
   - **Solución**: Verifica que todos los campos obligatorios estén presentes y tengan el formato correcto.

2. **401 Unauthorized**: Token JWT faltante o inválido.
   - **Solución**: Asegúrate de incluir el token en el header `Authorization` y que no haya expirado.

3. **404 Not Found**: Recurso no encontrado (ej. mascota con ese ID).
   - **Solución**: Verifica que el ID en la URL sea correcto y que el recurso exista.

4. **500 Internal Server Error**: Error en el servidor.
   - **Solución**: Intenta nuevamente más tarde. Si persiste, contacta al soporte.

5. **Error de validación**: Falta un campo obligatorio o formato inválido.
   - **Solución**: Revisa los mensajes de error detallados en la respuesta.

6. **Conflicto de datos**: Intentas crear un recurso que ya existe (ej. usuario con mismo email).
   - **Solución**: Usa otro valor para el campo único (ej. email).

7. **Problemas de conexión**: No se puede conectar a la base de datos o servicio externo.
   - **Solución**: Verifica que todos los servicios estén corriendo y accesibles.

8. **Errores de validación en Postman**
   - **Request con JSON**:
     ```json
     POST /api/mascotas
     {
       "especie": "Perro"
       // falta "nombre"
     }
     ```
   - **Respuesta (400)**:
     ```json
     {
       "error": "Errores de validación",
       "status": 400,
       "errores": {
         "nombre": "El nombre es obligatorio"
       }
     }
     ```

   - **Request con multipart**:
     ```
     POST /api/mascotas/con-imagen
     mascota: {"especie": "Perro"}
     // falta "nombre"
     ```
   - **Respuesta (400)**: Mismo formato que arriba

## 7. API de Catálogos (Especies y Razas)

### Propósito
Sistema **híbrido** que permite:
1. ✅ Seleccionar de **catálogos predefinidos** (más común)
2. ✅ Agregar **especies/razas personalizadas** cuando no existan en el catálogo
3. ✅ Opción **"Desconocido"** cuando genuinamente no sabe qué es

### Lógica de Selección

**Escenario 1: Usuario sabe qué es y está en el catálogo**
- Selecciona "Perro" → Selecciona "Golden Retriever"
- `especiePersonalizada: false`, `razaPersonalizada: false`

**Escenario 2: Usuario sabe la especie pero no la raza exacta**
- Selecciona "Perro" → Selecciona "Desconocido" o "Mestizo"
- `especiePersonalizada: false`, `razaPersonalizada: false`

**Escenario 3: Usuario sabe la especie pero la raza no está en catálogo**
- Selecciona "Perro" → Click "Agregar otra raza" → Escribe "Pitbull Terrier Americano"
- `especiePersonalizada: false`, `razaPersonalizada: true`

**Escenario 4: Usuario sabe la especie pero no está en catálogo**
- Click "Agregar otra especie" → Escribe "Hurón" → Escribe raza
- `especiePersonalizada: true`, `razaPersonalizada: true`

**Escenario 5: Usuario NO sabe qué tipo de animal es**
- Selecciona "Desconocido" (especie) → Automáticamente se asigna raza "Desconocido"
- `especiePersonalizada: false`, `razaPersonalizada: false`

### Catálogos Predefinidos

**Especies disponibles:**
- Perro
- Gato
- Ave
- Conejo
- Hámster
- Pez
- Tortuga
- **Desconocido** ⭐ (cuando no sabe qué es)

**Cada especie incluye:**
- **"Desconocido"** como primera opción (no sé qué raza/tipo es)
- **"Mestizo"** (para perros y gatos)
- Razas/tipos comunes de esa especie

### Diferencia Importante

| Caso | Especie | Raza | Flags |
|------|---------|------|-------|
| No sé qué animal es | Desconocido | Desconocido | `false`, `false` |
| Sé que es perro, no sé raza | Perro | Desconocido | `false`, `false` |
| Sé que es perro mestizo | Perro | Mestizo | `false`, `false` |
| Es un Pitbull (no en catálogo) | Perro | Pitbull Terrier | `false`, `true` |
| Es un Hurón (no en catálogo) | Hurón | Mustela putorius | `true`, `true` |

### Ejemplos de Uso

#### Ejemplo 1: Usuario rescató un animal y no sabe qué es
```json
POST /api/mascotas
{
  "nombre": "Rescatado",
  "especie": "Desconocido",
  "especiePersonalizada": false,
  "raza": "Desconocido",
  "razaPersonalizada": false
}
```

#### Ejemplo 2: Es un perro pero no sabe la raza
```json
POST /api/mascotas
{
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Desconocido",
  "razaPersonalizada": false
}
```

#### Ejemplo 3: Es un perro de raza específica del catálogo
```json
POST /api/mascotas
{
  "nombre": "Max",
  "especie": "Perro",
  "especiePersonalizada": false,
  "raza": "Golden Retriever",
  "razaPersonalizada": false
}
```

#### Ejemplo 4: Es un hurón (especie no en catálogo)
```json
POST /api/mascotas
{
  "nombre": "Chispa",
  "especie": "Hurón",
  "especiePersonalizada": true,
  "raza": "Estándar",
  "razaPersonalizada": true
}
```

### Flujo en la App (Recomendado)

**Paso 1: Seleccionar Especie**

Mostrar dropdown con:
```
- Perro
- Gato
- Ave
- Conejo
- Hámster
- Pez
- Tortuga
- Desconocido
- [+ Agregar otra especie]
```

**Paso 2a: Si selecciona especie conocida (ej: "Perro")**

Mostrar dropdown de razas:
```
- Desconocido (no sé qué raza es)
- Mestizo
- Golden Retriever
- Labrador Retriever
- Pastor Alemán
- Bulldog Francés
- Beagle
- Poodle
- Chihuahua
- Yorkshire Terrier
- Dachshund (Salchicha)
- Boxer
- Rottweiler
- Husky Siberiano

- [+ Agregar otra raza]
```

**Paso 2b: Si selecciona "Desconocido" (especie)**

Automáticamente asignar `raza: "Desconocido"` y deshabilitar selector de raza.
Mostrar mensaje: "No te preocupes, puedes actualizar esta información después"

**Paso 3: Si hace click en "+ Agregar otra especie/raza"**

Mostrar campo de texto para escribir manualmente.
Establecer flags `especiePersonalizada: true` o `razaPersonalizada: true`

### Razas por Especie (Completo)

**Perros:**
- Desconocido ⭐
- Mestizo ⭐
- Golden Retriever
- Labrador Retriever
- Pastor Alemán
- Bulldog Francés
- Beagle
- Poodle
- Chihuahua
- Yorkshire Terrier
- Dachshund (Salchicha)
- Boxer
- Rottweiler
- Husky Siberiano

**Gatos:**
- Desconocido ⭐
- Mestizo ⭐
- Persa
- Siamés
- Maine Coon
- Británico de Pelo Corto
- Angora
- Bengalí
- Ragdoll
- Esfinge

**Aves:**
- Desconocido ⭐
- Periquito
- Canario
- Ninfa
- Loro
- Agapornis
- Cacatúa

**Conejos:**
- Desconocido ⭐
- Belier
- Angora
- Enano

**Hámsters:**
- Desconocido ⭐
- Sirio
- Ruso
- Roborovski

**Peces:**
- Desconocido ⭐
- Betta
- Goldfish
- Guppy

**Tortugas:**
- Desconocido ⭐
- De Orejas Rojas
- Rusa
- Mora

**Desconocido (especie):**
- Desconocido ⭐ (única opción, auto-seleccionada)

⭐ = Primera opción en cada especie, para cuando no conoce detalles específicos

## 8. Próximos Pasos
- [x] Crear modelo Usuario
- [x] Implementar autenticación JWT
- [x] API de registro e inicio de sesión
- [x] Crear modelo Mascota
- [x] API para gestión de mascotas
- [x] Integrar Cloudinary para imágenes
- [x] API de perfil de usuario con foto
- [x] Crear catálogos de especies y razas
- [x] Sistema híbrido catálogo + personalizadas
- [ ] Crear modelo Recordatorios Generales
- [ ] Crear modelo Planes (recordatorios de mascota)
- [ ] API de recordatorios y planes
- [ ] Integrar búsqueda de veterinarias
- [ ] Integrar IA para detección de enfermedades

## 9. API de Recordatorios Generales

### Propósito
Sistema de recordatorios para el usuario, **NO ligados a mascotas específicas**. Ideal para:
- Comprar comida/productos
- Citas veterinarias generales
- Renovar documentos
- Recordatorios administrativos

### Modelo de Recordatorio

**Campos:**
- `idRecordatorio`: Long (auto-generado)
- `titulo`: String (obligatorio, máx 200 caracteres)
- `descripcion`: String (opcional, máx 500 caracteres)
- `fechaHora`: LocalDateTime (obligatorio, formato: `yyyy-MM-dd'T'HH:mm:ss`)
- `tipo`: Enum (opcional, default: OTRO)
- `repetir`: Enum (opcional, default: NINGUNO)
- `estado`: Enum (auto-calculado por el backend)
- `notificacionEnviada`: Boolean (auto-manejado)
- `fechaCompletado`: LocalDateTime (auto-generado al completar)
- `notas`: String (opcional, máx 500 caracteres)

### Enums Disponibles

#### TipoRecordatorio
```
COMPRA          - Comprar productos/comida
CITA            - Citas con veterinarios
ADMINISTRATIVO  - Renovar documentos, seguros
MEDICAMENTO     - Recordatorio de medicamentos
LIMPIEZA        - Limpieza, baño, grooming
OTRO            - Otros tipos
```

#### Repeticion
```
NINGUNO   - No se repite
DIARIO    - Cada 24 horas
SEMANAL   - Cada 7 días
MENSUAL   - Cada mes
ANUAL     - Cada año
```

#### EstadoRecordatorio (calculado automáticamente)
```
PENDIENTE   - Fecha futura (más de 24h)
CERCANO     - Próximas 24 horas
VENCIDO     - Ya pasó y no se completó
COMPLETADO  - Usuario lo marcó como hecho
```

### Endpoints Disponibles

**Base URL:** `/api/recordatorios`

**TODOS requieren autenticación:** `Authorization: Bearer <token>`

---

#### 1. Crear Recordatorio

**POST** `/api/recordatorios`

**Content-Type:** `application/json`

**Body (campos obligatorios):**
```json
{
  "titulo": "Comprar comida para perros",
  "fechaHora": "2025-01-15T10:00:00"
}
```

**Body (completo con opcionales):**
```json
{
  "titulo": "Comprar comida para perros",
  "descripcion": "Comprar 2 bolsas de 15kg de Royal Canin",
  "fechaHora": "2025-01-15T10:00:00",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "notas": "Aprovechar descuento del 15%"
}
```

**Respuesta exitosa (201):**
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida para perros",
  "descripcion": "Comprar 2 bolsas de 15kg de Royal Canin",
  "fechaHora": "2025-01-15T10:00:00",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "estado": "PENDIENTE",
  "notificacionEnviada": false,
  "fechaCompletado": null,
  "notas": "Aprovechar descuento del 15%",
  "fechaCreacion": "2025-01-11T16:30:00"
}
```

**Errores de validación (400):**
```json
{
  "error": "Errores de validación",
  "status": 400,
  "errores": {
    "titulo": "El título es obligatorio",
    "fechaHora": "La fecha y hora son obligatorias"
  }
}
```

---

#### 2. Obtener Todos los Recordatorios

**GET** `/api/recordatorios`

**Respuesta (200):**
```json
[
  {
    "idRecordatorio": 1,
    "titulo": "Comprar comida",
    "estado": "CERCANO",
    "fechaHora": "2025-01-12T10:00:00",
    ...
  },
  {
    "idRecordatorio": 2,
    "titulo": "Renovar seguro",
    "estado": "PENDIENTE",
    "fechaHora": "2025-02-01T09:00:00",
    ...
  }
]
```

---

#### 3. Obtener Recordatorios Cercanos (próximas 24h)

**GET** `/api/recordatorios/cercanos`

**Uso:** Mostrar badge con número de recordatorios cercanos

**Respuesta (200):**
```json
[
  {
    "idRecordatorio": 1,
    "titulo": "Comprar comida",
    "estado": "CERCANO",
    "fechaHora": "2025-01-12T10:00:00",
    ...
  }
]
```

---

#### 4. Obtener Recordatorios Vencidos

**GET** `/api/recordatorios/vencidos`

**Uso:** Mostrar alerta de recordatorios atrasados

**Respuesta (200):**
```json
[
  {
    "idRecordatorio": 3,
    "titulo": "Cita veterinario",
    "estado": "VENCIDO",
    "fechaHora": "2025-01-10T15:00:00",
    ...
  }
]
```

---

#### 5. Obtener Recordatorios Pendientes

**GET** `/api/recordatorios/pendientes`

**Uso:** Lista principal de recordatorios futuros

**Respuesta (200):** Array de recordatorios con estado `PENDIENTE`

---

#### 6. Obtener Recordatorios Completados (Historial)

**GET** `/api/recordatorios/completados`

**Uso:** Ver historial de tareas completadas

**Respuesta (200):** Array de recordatorios con estado `COMPLETADO`

---

#### 7. Obtener Recordatorio por ID

**GET** `/api/recordatorios/{id}`

**Respuesta (200):** Objeto de recordatorio completo

**Error (404):**
```json
{
  "error": "Recordatorio no encontrado",
  "status": 400
}
```

---

#### 8. Actualizar Recordatorio

**PUT** `/api/recordatorios/{id}`

**Content-Type:** `application/json`

**Body:**
```json
{
  "titulo": "Comprar comida urgente",
  "descripcion": "Actualizado: 3 bolsas",
  "fechaHora": "2025-01-16T11:00:00",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "notas": "Cambio de fecha"
}
```

**Respuesta (200):** Recordatorio actualizado

**⚠️ Restricción:** No se puede editar un recordatorio COMPLETADO

**Error (400):**
```json
{
  "error": "No se puede editar un recordatorio completado",
  "status": 400
}
```

---

#### 9. Marcar como Completado

**PUT** `/api/recordatorios/{id}/completar`

**No requiere body**

**Respuesta (200):**
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida",
  "estado": "COMPLETADO",
  "fechaCompletado": "2025-01-11T17:00:00",
  ...
}
```

**✨ Función especial:** Si el recordatorio tiene `repetir != NINGUNO`, automáticamente crea uno nuevo para la próxima fecha.

**Ejemplo:** Si marcas completado un recordatorio MENSUAL del 15 de enero, se crea automáticamente uno nuevo para el 15 de febrero.

---

#### 10. Eliminar Recordatorio (Soft Delete)

**DELETE** `/api/recordatorios/{id}`

**Respuesta (200):**
```json
{
  "mensaje": "Recordatorio eliminado exitosamente"
}
```

**Nota:** Es un soft delete, el recordatorio se marca como `activo = false` pero no se borra de la BD.

---

### Guía para el Frontend

#### **Estructura de Pantalla Recomendada**

```
📱 Recordatorios
├── 🔴 Vencidos (2)          ← Badge rojo con número
├── 🟠 Cercanos (1)          ← Badge naranja
├── 🟡 Pendientes (5)        ← Lista principal
└── ✅ Completados           ← Historial
```

#### **Componentes Sugeridos**

**1. Header con Badges:**
```typescript
const [vencidos, setVencidos] = useState([]);
const [cercanos, setCercanos] = useState([]);

// Al cargar pantalla
useEffect(() => {
  fetchVencidos();
  fetchCercanos();
}, []);

// Mostrar:
🔴 Vencidos (2)  🟠 Cercanos (1)
```

**2. Tabs de Navegación:**
```typescript
<Tabs>
  <Tab name="Pendientes" icon="⏳" />
  <Tab name="Vencidos" icon="⚠️" badge={vencidosCount} />
  <Tab name="Cercanos" icon="🔔" badge={cercanosCount} />
  <Tab name="Completados" icon="✅" />
</Tabs>
```

**3. Card de Recordatorio:**
```typescript
<RecordatorioCard>
  <Badge color={getColorByEstado(estado)} />
  <Title>{titulo}</Title>
  <DateTime>{formatDate(fechaHora)}</DateTime>
  <Description>{descripcion}</Description>
  
  <Actions>
    <Button onPress={marcarCompletado}>✓ Completar</Button>
    <Button onPress={editar}>✎ Editar</Button>
    <Button onPress={eliminar}>🗑 Eliminar</Button>
  </Actions>
</RecordatorioCard>

function getColorByEstado(estado) {
  switch(estado) {
    case 'VENCIDO': return 'red';
    case 'CERCANO': return 'orange';
    case 'PENDIENTE': return 'blue';
    case 'COMPLETADO': return 'green';
  }
}
```

**4. Formulario de Crear/Editar:**
```typescript
<Form>
  <Input 
    label="Título *" 
    value={titulo}
    required
    maxLength={200}
  />
  
  <TextArea 
    label="Descripción (opcional)" 
    value={descripcion}
    maxLength={500}
  />
  
  <DateTimePicker 
    label="Fecha y Hora *" 
    value={fechaHora}
    required
    mode="datetime"
  />
  
  <Select 
    label="Tipo (opcional)" 
    value={tipo}
    options={[
      { label: "Compra", value: "COMPRA" },
      { label: "Cita", value: "CITA" },
      { label: "Administrativo", value: "ADMINISTRATIVO" },
      { label: "Medicamento", value: "MEDICAMENTO" },
      { label: "Limpieza", value: "LIMPIEZA" },
      { label: "Otro", value: "OTRO" }
    ]}
  />
  
  <Select 
    label="Repetir (opcional)" 
    value={repetir}
    options={[
      { label: "No repetir", value: "NINGUNO" },
      { label: "Diario", value: "DIARIO" },
      { label: "Semanal", value: "SEMANAL" },
      { label: "Mensual", value: "MENSUAL" },
      { label: "Anual", value: "ANUAL" }
    ]}
  />
  
  <TextArea 
    label="Notas (opcional)" 
    value={notas}
    maxLength={500}
  />
</Form>
```

#### **Manejo de Errores en Frontend**

```typescript
const crearRecordatorio = async (data) => {
  try {
    const response = await fetch('/api/recordatorios', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(data)
    });

    if (!response.ok) {
      const error = await response.json();
      
      // Errores de validación por campo
      if (error.errores) {
        // error.errores = { titulo: "msg", fechaHora: "msg" }
        Object.keys(error.errores).forEach(campo => {
          mostrarErrorEnCampo(campo, error.errores[campo]);
        });
      } else {
        // Error genérico
        Alert.alert('Error', error.error);
      }
      return;
    }

    const recordatorio = await response.json();
    Alert.alert('Éxito', 'Recordatorio creado');
    navigation.goBack();
    
  } catch (error) {
    Alert.alert('Error de red', 'Verifica tu conexión');
  }
};
```

#### **Formato de Fechas Recomendado**

```typescript
// Al enviar al backend
const fechaParaBackend = (date) => {
  return date.toISOString().split('.')[0]; 
  // "2025-01-15T10:00:00"
};

// Al mostrar en UI
const formatearFecha = (fechaHora) => {
  const fecha = new Date(fechaHora);
  const ahora = new Date();
  const diff = fecha - ahora;
  const horas = diff / (1000 * 60 * 60);
  
  if (horas < 24) {
    return `Hoy a las ${fecha.toLocaleTimeString()}`;
  } else if (horas < 48) {
    return `Mañana a las ${fecha.toLocaleTimeString()}`;
  } else {
    return fecha.toLocaleDateString('es-ES', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }
};
```

#### **Notificaciones Locales (Frontend)**

```typescript
// Programar notificación al crear recordatorio
const programarNotificacion = async (recordatorio) => {
  await Notifications.scheduleNotificationAsync({
    content: {
      title: recordatorio.titulo,
      body: recordatorio.descripcion || 'Tienes un recordatorio pendiente',
      data: { recordatorioId: recordatorio.idRecordatorio }
    },
    trigger: {
      date: new Date(recordatorio.fechaHora)
    }
  });
};
```

#### **Flujo Completo de Usuario**

1. **Usuario entra a "Recordatorios"**
   - GET `/api/recordatorios/vencidos` → Mostrar badge rojo
   - GET `/api/recordatorios/cercanos` → Mostrar badge naranja
   - GET `/api/recordatorios/pendientes` → Mostrar lista principal

2. **Usuario crea recordatorio**
   - POST `/api/recordatorios` con título y fechaHora obligatorios
   - Programar notificación local en el dispositivo
   - Actualizar lista

3. **Usuario marca como completado**
   - PUT `/api/recordatorios/{id}/completar`
   - Si es repetitivo, backend crea el siguiente automáticamente
   - Mover a historial
   - Cancelar notificación local

4. **Usuario edita recordatorio**
   - PUT `/api/recordatorios/{id}` con datos actualizados
   - Reprogramar notificación local
   - Actualizar UI

5. **Usuario elimina recordatorio**
   - DELETE `/api/recordatorios/{id}`
   - Cancelar notificación local
   - Remover de lista

### Campos Opcionales vs Obligatorios

#### ✅ **Obligatorios:**
- `titulo`: String
- `fechaHora`: LocalDateTime (formato: `yyyy-MM-dd'T'HH:mm:ss`)

#### ⚠️ **Opcionales:**
- `descripcion`: String (puede ser null o vacío)
- `tipo`: TipoRecordatorio (default: `OTRO`)
- `repetir`: Repeticion (default: `NINGUNO`)
- `notas`: String (puede ser null o vacío)

#### 🔒 **Manejados por el Backend (NO enviar):**
- `idRecordatorio`
- `estado` (calculado automáticamente)
- `notificacionEnviada`
- `fechaCompletado`
- `fechaCreacion`

### Próximos Pasos

🔜 **Planes de Mascota** (siguiente fase):
- Similar a recordatorios pero ligados a mascota específica
- GET `/api/mascotas/{id}/planes`
- POST `/api/mascotas/{id}/planes`
- Tipos: VACUNA, DESPARASITACION, MEDICAMENTO, BAÑO, CONSULTA

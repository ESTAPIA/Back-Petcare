# ⚙️ Instalación y Configuración - PetCare Backend

## 📋 Tabla de Contenidos
1. [Requisitos del Sistema](#requisitos-del-sistema)
2. [Instalación Paso a Paso](#instalación-paso-a-paso)
3. [Configuración de PostgreSQL](#configuración-de-postgresql)
4. [Configuración de Variables de Entorno](#configuración-de-variables-de-entorno)
5. [Configuración de Cloudinary](#configuración-de-cloudinary)
6. [Ejecución del Proyecto](#ejecución-del-proyecto)
7. [Verificación de la Instalación](#verificación-de-la-instalación)
8. [Troubleshooting](#troubleshooting)

---

## 💻 Requisitos del Sistema

### Requisitos Obligatorios

| Componente | Versión Mínima | Versión Recomendada | Propósito |
|------------|----------------|---------------------|-----------|
| **Java JDK** | 21 | 21 LTS | Lenguaje de ejecución |
| **Maven** | 3.9.0 | 3.9+ | Gestión de dependencias |
| **PostgreSQL** | 13 | 16+ | Base de datos |
| **IDE** | - | IntelliJ IDEA / Eclipse | Desarrollo |

### Requisitos Opcionales

| Componente | Versión | Propósito |
|------------|---------|-----------|
| **Postman** | Latest | Pruebas de API |
| **Git** | 2.0+ | Control de versiones |

---

## 📦 Instalación Paso a Paso

### 1. Instalar Java 21

#### Windows:
```bash
# Descargar desde Oracle o usar SDKMAN
# https://www.oracle.com/java/technologies/downloads/#java21

# Verificar instalación
java -version
```

Salida esperada:
```
java version "21.0.x"
```

#### Linux/Mac (usando SDKMAN):
```bash
# Instalar SDKMAN
curl -s "https://get.sdkman.io" | bash

# Instalar Java 21
sdk install java 21.0.1-tem

# Verificar
java -version
```

---

### 2. Instalar Maven

#### Windows:
```bash
# Descargar desde: https://maven.apache.org/download.cgi
# Agregar al PATH

# Verificar
mvn -version
```

#### Linux/Mac:
```bash
# Ubuntu/Debian
sudo apt-get install maven

# MacOS
brew install maven

# Verificar
mvn -version
```

Salida esperada:
```
Apache Maven 3.9.x
```

---

### 3. Instalar PostgreSQL

#### Windows:
```bash
# Descargar instalador desde:
# https://www.postgresql.org/download/windows/

# Durante instalación:
# - Puerto: 5432 (default)
# - Usuario: postgres
# - Contraseña: (elegir una segura)
```

#### Linux:
```bash
# Ubuntu/Debian
sudo apt-get update
sudo apt-get install postgresql postgresql-contrib

# Iniciar servicio
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

#### MacOS:
```bash
brew install postgresql@16
brew services start postgresql@16
```

---

## 🗄️ Configuración de PostgreSQL

### 1. Crear Base de Datos

#### Opción A: Usando psql
```bash
# Conectar a PostgreSQL
psql -U postgres

# Crear base de datos
CREATE DATABASE PetCareBD;

# Verificar
\l

# Salir
\q
```

#### Opción B: Usando pgAdmin
1. Abrir pgAdmin
2. Conectar al servidor local
3. Click derecho en "Databases" → Create → Database
4. Nombre: `PetCareBD`
5. Save

---

### 2. Crear Usuario (Opcional pero Recomendado)

```sql
-- Crear usuario específico
CREATE USER petcare_user WITH PASSWORD 'petcare_password';

-- Dar permisos sobre la base de datos
GRANT ALL PRIVILEGES ON DATABASE PetCareBD TO petcare_user;

-- Conectar a la base de datos
\c PetCareBD

-- Dar permisos sobre el schema public
GRANT ALL ON SCHEMA public TO petcare_user;
```

---

### 3. Verificar Conexión

```bash
# Probar conexión
psql -U postgres -d PetCareBD -h localhost -p 5432

# Si funciona, verás:
PetCareBD=#
```

---

## 📝 Configuración de Variables de Entorno

### Archivo: `application.properties`

**Ubicación**: `src/main/resources/application.properties`

#### Configuración Básica (Desarrollo Local)

```properties
# ========================================
# CONFIGURACIÓN DEL SERVIDOR
# ========================================
spring.application.name=petcare-backend
server.port=8080

# ========================================
# CONFIGURACIÓN DE BASE DE DATOS
# ========================================
# URL de conexión (cambiar si es necesario)
spring.datasource.url=jdbc:postgresql://localhost:5432/PetCareBD

# Credenciales (CAMBIAR SEGÚN TU CONFIGURACIÓN)
spring.datasource.username=postgres
spring.datasource.password=tu_contraseña_aqui

# Driver de PostgreSQL
spring.datasource.driver-class-name=org.postgresql.Driver

# ========================================
# CONFIGURACIÓN DE JPA/HIBERNATE
# ========================================
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# IMPORTANTE: En desarrollo usar 'update', en producción usar 'validate'
spring.jpa.hibernate.ddl-auto=update

# Mostrar SQL en consola (útil para debugging)
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# ========================================
# CONFIGURACIÓN JWT
# ========================================
# Clave secreta (CAMBIAR EN PRODUCCIÓN - mínimo 256 bits)
jwt.secret=petcare_secret_key_2024_muy_segura_y_larga_para_jwt_token_generation

# Expiración del token en milisegundos (86400000 = 24 horas)
jwt.expiration=86400000

# ========================================
# CLOUDINARY (Solo si usas imágenes)
# ========================================
cloudinary.cloud-name=tu_cloud_name
cloudinary.api-key=tu_api_key
cloudinary.api-secret=tu_api_secret

# ========================================
# CONFIGURACIÓN DE MULTIPART (Imágenes)
# ========================================
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# ========================================
# LOGGING (Desarrollo)
# ========================================
logging.level.org.springframework.security=DEBUG
logging.level.com.petcarecompany.petcare_backend=DEBUG
logging.level.org.springframework.web.multipart=DEBUG
```

---

### ⚠️ Configuraciones Importantes

#### 1. **JWT Secret**
```properties
# ❌ MAL (no seguro)
jwt.secret=123456

# ✅ BIEN (mínimo 256 bits)
jwt.secret=mi_clave_super_secreta_de_al_menos_32_caracteres_para_ser_segura_2024
```

**Generar clave segura**:
```bash
# Linux/Mac
openssl rand -base64 32

# Usar el output como jwt.secret
```

---

#### 2. **DDL Auto Mode**

```properties
# DESARROLLO
spring.jpa.hibernate.ddl-auto=update  # Crea/actualiza tablas automáticamente

# PRODUCCIÓN
spring.jpa.hibernate.ddl-auto=validate  # Solo valida, no modifica
```

**Opciones**:
- `create`: Elimina y recrea tablas (PELIGROSO)
- `create-drop`: Elimina al cerrar aplicación
- `update`: Actualiza sin perder datos ✅ (desarrollo)
- `validate`: Solo valida estructura ✅ (producción)
- `none`: No hace nada

---

## ☁️ Configuración de Cloudinary

### 1. Crear Cuenta (Gratis)

1. Ir a: https://cloudinary.com/
2. Sign Up (gratis hasta 25 GB)
3. Dashboard → Settings → Product Environment

---

### 2. Obtener Credenciales

En el Dashboard verás:
```
Cloud Name: xxxxxxxx
API Key: 123456789012345
API Secret: abcdefghijklmnopqrstuvwxyz
```

---

### 3. Configurar en `application.properties`

```properties
cloudinary.cloud-name=xxxxxxxx
cloudinary.api-key=123456789012345
cloudinary.api-secret=abcdefghijklmnopqrstuvwxyz
```

---

### ⚠️ ¿Es Obligatorio Cloudinary?

**SÍ** si vas a usar las funcionalidades de:
- Fotos de perfil de usuario
- Fotos de mascotas
- Subida de documentos en planes

**NO** si solo pruebas endpoints sin imágenes.

**Alternativa sin Cloudinary**: Omitir endpoints con imágenes o guardar URLs manualmente.

---

## 🚀 Ejecución del Proyecto

### 1. Clonar/Descargar el Proyecto

```bash
# Si usas Git
git clone <url-del-repositorio>
cd BackendJavaPetCare-main
```

---

### 2. Compilar el Proyecto

```bash
# Limpiar y compilar
mvn clean compile

# Si hay errores de dependencias
mvn clean install -U
```

Salida esperada:
```
[INFO] BUILD SUCCESS
```

---

### 3. Ejecutar con Maven

```bash
mvn spring-boot:run
```

Salida esperada:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.5.7)

...
Started PetcareBackendApplication in 3.456 seconds
```

---

### 4. Ejecutar como JAR (Producción)

```bash
# Crear JAR
mvn clean package

# Ejecutar JAR
java -jar target/petcare-backend-0.0.1-SNAPSHOT.jar
```

---

### 5. Ejecutar en IDE

#### IntelliJ IDEA:
1. Abrir proyecto (Open → seleccionar carpeta)
2. Esperar a que Maven descargue dependencias
3. Buscar `PetcareBackendApplication.java`
4. Click derecho → Run 'PetcareBackendApplication'

#### Eclipse:
1. File → Import → Maven → Existing Maven Project
2. Run As → Spring Boot App

---

## ✅ Verificación de la Instalación

### 1. Verificar que el servidor está corriendo

```bash
# En otra terminal, probar:
curl http://localhost:8080/api/auth/login
```

Respuesta esperada (error 400 es normal sin body):
```json
{
  "timestamp": "...",
  "status": 400,
  "error": "Bad Request"
}
```

Si ves esto, **¡el servidor funciona!** ✅

---

### 2. Registrar un Usuario de Prueba

```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "alias": "testuser",
    "contrasena": "123456"
  }'
```

Respuesta esperada:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "alias": "testuser",
  "email": "test@example.com",
  "mensaje": "Usuario registrado exitosamente"
}
```

---

### 3. Verificar Base de Datos

```sql
-- Conectar a PostgreSQL
psql -U postgres -d PetCareBD

-- Ver tablas creadas
\dt

-- Ver usuarios registrados
SELECT * FROM usuarios;
```

Deberías ver tablas como:
- `usuarios`
- `mascotas`
- `recordatorios_generales`
- `planes`
- `especies`
- `razas`

---

## 🔧 Troubleshooting

### Problema 1: Puerto 8080 en Uso

**Error**:
```
Port 8080 was already in use
```

**Solución**:
```properties
# En application.properties, cambiar puerto
server.port=8081
```

---

### Problema 2: No Conecta a PostgreSQL

**Error**:
```
Connection refused: localhost:5432
```

**Solución**:
```bash
# Verificar que PostgreSQL está corriendo
# Windows
pg_ctl status

# Linux/Mac
sudo systemctl status postgresql
```

Si no está corriendo:
```bash
# Linux/Mac
sudo systemctl start postgresql

# Windows (como servicio)
net start postgresql-x64-16
```

---

### Problema 3: Contraseña de PostgreSQL Incorrecta

**Error**:
```
FATAL: password authentication failed for user "postgres"
```

**Solución**:
```bash
# Resetear contraseña (Linux/Mac)
sudo -u postgres psql
ALTER USER postgres PASSWORD 'nueva_contraseña';
```

---

### Problema 4: Cloudinary no Configurado

**Error**:
```
Cloudinary no está configurado correctamente
```

**Solución**:
- Opción 1: Configurar credenciales reales de Cloudinary
- Opción 2: Evitar endpoints que usan imágenes

---

### Problema 5: Error de Compilación Maven

**Error**:
```
Failed to execute goal
```

**Solución**:
```bash
# Limpiar caché de Maven
mvn clean
mvn dependency:purge-local-repository
mvn clean install
```

---

### Problema 6: Java Version Mismatch

**Error**:
```
Unsupported class file major version 65
```

**Solución**:
```bash
# Verificar versión de Java
java -version

# Debe ser Java 21
# Si no, instalar Java 21 y configurar JAVA_HOME
```

---

## 📊 Variables de Entorno (Producción)

Para producción, **NO** usar `application.properties` con credenciales.

### Opción 1: Variables de Entorno del Sistema

```bash
# Linux/Mac
export DB_URL=jdbc:postgresql://localhost:5432/PetCareBD
export DB_USERNAME=postgres
export DB_PASSWORD=mi_contraseña
export JWT_SECRET=mi_clave_secreta

# Windows
set DB_URL=jdbc:postgresql://localhost:5432/PetCareBD
```

**En `application.properties`**:
```properties
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
jwt.secret=${JWT_SECRET}
```

---

### Opción 2: Archivo `.env` (No recomendado)

Crear archivo `.env` (agregar a `.gitignore`):
```
DB_URL=jdbc:postgresql://localhost:5432/PetCareBD
DB_USERNAME=postgres
DB_PASSWORD=mi_contraseña
```

---

## 🎯 Checklist Final

Antes de considerar la instalación completa, verifica:

- [ ] Java 21 instalado (`java -version`)
- [ ] Maven instalado (`mvn -version`)
- [ ] PostgreSQL corriendo
- [ ] Base de datos `PetCareBD` creada
- [ ] `application.properties` configurado
- [ ] Proyecto compila sin errores (`mvn clean compile`)
- [ ] Servidor arranca correctamente (`mvn spring-boot:run`)
- [ ] Endpoint de registro funciona (Postman/curl)
- [ ] Tablas creadas en PostgreSQL
- [ ] (Opcional) Cloudinary configurado

---

**Última actualización**: 17 de noviembre de 2025

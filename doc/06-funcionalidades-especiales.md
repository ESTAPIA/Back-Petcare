# ⚡ Funcionalidades Especiales - PetCare Backend

## 📋 Tabla de Contenidos
1. [Sistema de Recordatorios con Flags](#sistema-de-recordatorios-con-flags)
2. [Scheduler Automático](#scheduler-automático)
3. [Recordatorios Repetitivos](#recordatorios-repetitivos)
4. [Integración con Cloudinary](#integración-con-cloudinary)
5. [Manejo de Zonas Horarias](#manejo-de-zonas-horarias)

---

## 🚩 Sistema de Recordatorios con Flags

### Concepto de Múltiples Estados

A diferencia de sistemas tradicionales con **UN solo estado**, PetCare usa **4 flags booleanos** que pueden estar activos simultáneamente.

### Los 4 Flags

#### 1️⃣ **esPendiente** 🟡
- **Significado**: El recordatorio está pendiente de completarse
- **Cuándo es `true`**: Fecha en el futuro, no completado
- **Cuándo es `false`**: Ya pasó (vencido) o fue completado

#### 2️⃣ **esCercano** 🟠
- **Significado**: Faltan menos de 24 horas
- **Cuándo es `true`**: Fecha dentro de las próximas 24h
- **IMPORTANTE**: Puede estar `true` junto con `esPendiente`

#### 3️⃣ **esVencido** 🔴
- **Significado**: La fecha ya pasó y NO se completó
- **Cuándo es `true`**: Fecha < ahora Y no completado
- **Efecto**: `esPendiente` y `esCercano` pasan a `false`

#### 4️⃣ **esCompletado** ✅
- **Significado**: Usuario lo marcó como hecho
- **Cuándo es `true`**: Usuario hizo clic en "Completar"
- **Efecto**: Todos los demás flags pasan a `false`

---

### Tabla de Estados Posibles

| Situación | Pendiente | Cercano | Vencido | Completado |
|-----------|-----------|---------|---------|------------|
| Recién creado (5 días) | ✅ | ❌ | ❌ | ❌ |
| Faltan 12 horas | ✅ | ✅ | ❌ | ❌ |
| Ya pasó (no completado) | ❌ | ❌ | ✅ | ❌ |
| Usuario lo completó | ❌ | ❌ | ❌ | ✅ |

---

### Lógica de Actualización

```java
Instant ahora = Instant.now();
Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);

if (fechaHora.isBefore(ahora)) {
    // Ya pasó → VENCIDO
    esVencido = true;
    esPendiente = false;
    esCercano = false;
    
} else if (fechaHora.isBefore(dentro24h)) {
    // Próximas 24h → PENDIENTE + CERCANO
    esPendiente = true;
    esCercano = true;
    esVencido = false;
    
} else {
    // Más de 24h → solo PENDIENTE
    esPendiente = true;
    esCercano = false;
    esVencido = false;
}
```

---

### Endpoints por Estado

```java
// Pendientes (incluye cercanos, sin vencidos ni completados)
GET /api/recordatorios/pendientes

// Solo cercanos (< 24h)
GET /api/recordatorios/cercanos

// Solo vencidos
GET /api/recordatorios/vencidos

// Solo completados
GET /api/recordatorios/completados

// Todos (sin filtro)
GET /api/recordatorios
```

---

## ⏰ Scheduler Automático

### Configuración

#### Habilitar en Clase Principal

```java
@SpringBootApplication
@EnableScheduling  // ✅ Obligatorio
public class PetcareBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(PetcareBackendApplication.class, args);
    }
}
```

---

### Clase: `RecordatorioScheduler.java`

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class RecordatorioScheduler {
    
    private final RecordatorioRepository recordatorioRepository;
    
    /**
     * Se ejecuta cada 10 minutos
     * Cron: "0 */10 * * * *"
     */
    @Scheduled(cron = "0 */10 * * * *")
    @Transactional
    public void actualizarFlagsRecordatorios() {
        log.info("🔄 Iniciando actualización automática de flags...");
        
        Instant ahora = Instant.now();
        Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);
        
        // Obtener todos los recordatorios NO completados
        List<RecordatorioGeneral> recordatorios = 
            recordatorioRepository.findRecordatoriosNoCompletados();
        
        int actualizados = 0;
        int ahoraVencidos = 0;
        int ahoraCercanos = 0;
        
        for (RecordatorioGeneral r : recordatorios) {
            if (r.getEsCompletado()) continue;
            
            boolean cambio = false;
            Instant fechaHora = r.getFechaHora();
            
            if (fechaHora.isBefore(ahora)) {
                // Ya pasó → VENCIDO
                if (!r.getEsVencido()) {
                    r.setEsVencido(true);
                    r.setEsPendiente(false);
                    r.setEsCercano(false);
                    ahoraVencidos++;
                    cambio = true;
                    log.info("🔴 VENCIDO: '{}' (ID: {})", 
                             r.getTitulo(), r.getIdRecordatorio());
                }
                
            } else if (fechaHora.isBefore(dentro24h)) {
                // Próximas 24h → PENDIENTE + CERCANO
                if (!r.getEsCercano() || !r.getEsPendiente()) {
                    r.setEsPendiente(true);
                    r.setEsCercano(true);
                    r.setEsVencido(false);
                    ahoraCercanos++;
                    cambio = true;
                    log.info("🟠 CERCANO: '{}' (ID: {})", 
                             r.getTitulo(), r.getIdRecordatorio());
                }
                
            } else {
                // Más de 24h → solo PENDIENTE
                if (!r.getEsPendiente() || r.getEsCercano()) {
                    r.setEsPendiente(true);
                    r.setEsCercano(false);
                    r.setEsVencido(false);
                    cambio = true;
                }
            }
            
            if (cambio) {
                recordatorioRepository.save(r);
                actualizados++;
            }
        }
        
        log.info("✅ Actualización completada: {} recordatorios actualizados " +
                 "({} vencidos, {} cercanos)", 
                 actualizados, ahoraVencidos, ahoraCercanos);
    }
}
```

---

### Expresiones Cron

```java
// Cada 10 minutos
@Scheduled(cron = "0 */10 * * * *")

// Cada hora en punto
@Scheduled(cron = "0 0 * * * *")

// Cada día a las 00:00
@Scheduled(cron = "0 0 0 * * *")

// Cada lunes a las 9:00
@Scheduled(cron = "0 0 9 * * MON")
```

**Formato**: `segundo minuto hora día mes día_semana`

---

### Alternativas de Programación

```java
// Cada 5 minutos (fijo)
@Scheduled(fixedRate = 300000)  // milliseconds

// Cada 5 minutos después de terminar la ejecución anterior
@Scheduled(fixedDelay = 300000)

// Primera ejecución después de 1 minuto, luego cada 5 minutos
@Scheduled(initialDelay = 60000, fixedRate = 300000)
```

---

## 🔁 Recordatorios Repetitivos

### Tipos de Repetición

```java
public enum Repeticion {
    NINGUNO,   // No se repite
    DIARIO,    // Cada 24 horas
    SEMANAL,   // Cada 7 días
    MENSUAL,   // Cada 1 mes
    ANUAL      // Cada 1 año
}
```

---

### Lógica de Creación del Siguiente Recordatorio

```java
@Transactional
public RecordatorioResponse marcarComoCompletado(String alias, Long id) {
    // 1. Buscar recordatorio
    RecordatorioGeneral recordatorio = encontrarRecordatorio(alias, id);
    
    // 2. Marcar como completado
    recordatorio.setEsCompletado(true);
    recordatorio.setEsPendiente(false);
    recordatorio.setEsCercano(false);
    recordatorio.setEsVencido(false);
    recordatorio.setFechaCompletado(Instant.now());
    
    recordatorioRepository.save(recordatorio);
    
    // 3. ✨ Si tiene repetición, crear el siguiente
    if (recordatorio.getRepetir() != Repeticion.NINGUNO) {
        crearSiguienteRecordatorio(recordatorio);
    }
    
    return convertirAResponse(recordatorio);
}

private void crearSiguienteRecordatorio(RecordatorioGeneral original) {
    RecordatorioGeneral siguiente = new RecordatorioGeneral();
    
    // Copiar datos
    siguiente.setUsuario(original.getUsuario());
    siguiente.setTitulo(original.getTitulo());
    siguiente.setDescripcion(original.getDescripcion());
    siguiente.setTipo(original.getTipo());
    siguiente.setRepetir(original.getRepetir());
    siguiente.setNotas(original.getNotas());
    
    // ✅ Calcular nueva fecha según repetición
    Instant nuevaFecha = calcularSiguienteFecha(
        original.getFechaHora(), 
        original.getRepetir()
    );
    siguiente.setFechaHora(nuevaFecha);
    
    // Estados iniciales
    siguiente.setEsPendiente(true);
    siguiente.setEsCercano(false);
    siguiente.setEsVencido(false);
    siguiente.setEsCompletado(false);
    
    recordatorioRepository.save(siguiente);
    
    log.info("✨ Siguiente recordatorio creado: '{}' para {}", 
             siguiente.getTitulo(), nuevaFecha);
}

private Instant calcularSiguienteFecha(Instant fechaOriginal, Repeticion repetir) {
    return switch (repetir) {
        case DIARIO -> fechaOriginal.plus(1, ChronoUnit.DAYS);
        case SEMANAL -> fechaOriginal.plus(7, ChronoUnit.DAYS);
        case MENSUAL -> fechaOriginal.plus(30, ChronoUnit.DAYS);  // ⚠️ Aproximado
        case ANUAL -> fechaOriginal.plus(365, ChronoUnit.DAYS);   // ⚠️ Aproximado
        default -> fechaOriginal;
    };
}
```

---

### Ejemplo de Flujo

```
Usuario crea recordatorio:
{
  "titulo": "Comprar comida para Max",
  "fechaHora": "2025-01-20T10:00:00Z",
  "repetir": "SEMANAL"
}

                ↓

Usuario completa el 2025-01-20
PUT /api/recordatorios/1/completar

                ↓

Backend automáticamente crea:
{
  "titulo": "Comprar comida para Max",
  "fechaHora": "2025-01-27T10:00:00Z",  // ← +7 días
  "repetir": "SEMANAL",
  "esPendiente": true
}

                ↓

Usuario completa el 2025-01-27
PUT /api/recordatorios/2/completar

                ↓

Backend crea otro para 2025-02-03
... y así sucesivamente
```

---

### Endpoint Manual

Si el usuario quiere crear el siguiente SIN completar el actual:

```http
POST /api/recordatorios/{id}/crear-siguiente
```

```java
@PostMapping("/{id}/crear-siguiente")
public ResponseEntity<?> crearSiguienteRecordatorio(
    @PathVariable Long id, 
    Authentication authentication
) {
    String alias = authentication.getName();
    RecordatorioResponse response = 
        recordatorioService.crearSiguienteRecordatorio(alias, id);
    return ResponseEntity.status(201).body(response);
}
```

---

## ☁️ Integración con Cloudinary

### ¿Qué es Cloudinary?

Servicio en la nube para **almacenamiento y optimización de imágenes**.

**Ventajas**:
- ✅ No ocupa espacio en servidor
- ✅ CDN global (carga rápida)
- ✅ Transformaciones automáticas (resize, crop)
- ✅ Plan gratuito hasta 25 GB

---

### Configuración

#### 1. `CloudinaryConfig.java`

```java
@Configuration
@Slf4j
public class CloudinaryConfig {
    
    @Value("${cloudinary.cloud-name}")
    private String cloudName;
    
    @Value("${cloudinary.api-key}")
    private String apiKey;
    
    @Value("${cloudinary.api-secret}")
    private String apiSecret;
    
    @Bean
    public Cloudinary cloudinary() {
        log.info("Configurando Cloudinary: {}", cloudName);
        
        // Validar que esté configurado
        if (cloudName == null || cloudName.contains("tu-cloud-name")) {
            throw new IllegalStateException(
                "Cloudinary no está configurado correctamente"
            );
        }
        
        return new Cloudinary(ObjectUtils.asMap(
            "cloud_name", cloudName,
            "api_key", apiKey,
            "api_secret", apiSecret,
            "secure", true  // ✅ Siempre HTTPS
        ));
    }
}
```

#### 2. `application.properties`

```properties
cloudinary.cloud-name=tu_cloud_name
cloudinary.api-key=123456789012345
cloudinary.api-secret=abcdefghijklmnopqrst
```

---

### Servicio de Imágenes

#### `ImageService.java`

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ImageService {
    
    private final Cloudinary cloudinary;
    
    /**
     * Subir imagen de usuario
     */
    public String uploadUserImage(MultipartFile file) throws IOException {
        log.info("Subiendo imagen de usuario: {} bytes", file.getSize());
        
        Map uploadResult = cloudinary.uploader().upload(
            file.getBytes(),
            ObjectUtils.asMap(
                "folder", "petcare/users",           // ✅ Organizar en carpetas
                "resource_type", "image",
                "transformation", new Transformation()  // ✅ Optimizar
                    .width(500)
                    .height(500)
                    .crop("fill")
                    .quality("auto")
            )
        );
        
        String imageUrl = uploadResult.get("secure_url").toString();
        log.info("Imagen subida exitosamente: {}", imageUrl);
        
        return imageUrl;
    }
    
    /**
     * Subir imagen de mascota
     */
    public String uploadPetImage(MultipartFile file) throws IOException {
        log.info("Subiendo imagen de mascota: {}", file.getOriginalFilename());
        
        Map uploadResult = cloudinary.uploader().upload(
            file.getBytes(),
            ObjectUtils.asMap(
                "folder", "petcare/pets",
                "resource_type", "image",
                "transformation", new Transformation()
                    .width(800)
                    .height(600)
                    .crop("limit")
                    .quality("auto")
            )
        );
        
        return uploadResult.get("secure_url").toString();
    }
    
    /**
     * Eliminar imagen
     */
    public void deleteImage(String imageUrl) throws IOException {
        // Extraer public_id de la URL
        String publicId = extractPublicId(imageUrl);
        
        if (publicId != null) {
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            log.info("Imagen eliminada: {}", publicId);
        }
    }
    
    private String extractPublicId(String imageUrl) {
        // Ejemplo URL: 
        // https://res.cloudinary.com/xxx/image/upload/v123/petcare/users/abc123.jpg
        // Public ID: petcare/users/abc123
        
        if (imageUrl == null || !imageUrl.contains("cloudinary")) {
            return null;
        }
        
        String[] parts = imageUrl.split("/upload/");
        if (parts.length < 2) return null;
        
        String path = parts[1];
        String[] segments = path.split("/");
        
        // Quitar versión (v123)
        StringBuilder publicId = new StringBuilder();
        for (int i = 1; i < segments.length; i++) {
            if (i > 1) publicId.append("/");
            publicId.append(segments[i]);
        }
        
        // Quitar extensión
        return publicId.toString().replaceFirst("\\.[^.]+$", "");
    }
}
```

---

### Uso en Controladores

```java
@PostMapping("/perfil/foto")
public ResponseEntity<?> actualizarFotoPerfil(
    @RequestParam("file") MultipartFile file,
    Authentication authentication
) {
    try {
        // 1. Validar archivo
        if (!file.getContentType().startsWith("image/")) {
            return ResponseEntity.badRequest()
                .body("Solo se permiten imágenes");
        }
        
        if (file.getSize() > 5 * 1024 * 1024) {  // 5 MB
            return ResponseEntity.badRequest()
                .body("La imagen no puede superar 5MB");
        }
        
        // 2. Subir a Cloudinary
        String imageUrl = imageService.uploadUserImage(file);
        
        // 3. Actualizar perfil
        String alias = authentication.getName();
        UsuarioResponse response = 
            usuarioService.actualizarFotoPerfil(alias, imageUrl);
        
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        log.error("Error al subir imagen: ", e);
        return ResponseEntity.status(500)
            .body("Error al subir imagen: " + e.getMessage());
    }
}
```

---

### Formatos Soportados

```java
// Validar tipo de archivo
String contentType = file.getContentType();

if (contentType.equals("image/jpeg") ||
    contentType.equals("image/png") ||
    contentType.equals("image/gif") ||
    contentType.equals("image/webp")) {
    // ✅ Válido
} else {
    // ❌ No soportado
}
```

---

## 🌍 Manejo de Zonas Horarias

### Problema con LocalDateTime

```java
// ❌ PROBLEMA: No tiene zona horaria
LocalDateTime fecha = LocalDateTime.now();
// En servidor (UTC): 2025-01-15 15:00:00
// En cliente (GMT-5): 2025-01-15 10:00:00
// ¡Son horas diferentes!
```

---

### Solución: Instant (UTC)

```java
// ✅ SOLUCIÓN: Siempre UTC
Instant fecha = Instant.now();
// Servidor: 2025-01-15T15:00:00Z
// Cliente: 2025-01-15T15:00:00Z
// ¡Misma hora, solo cambia visualización!
```

---

### En Entidades JPA

```java
@Entity
public class RecordatorioGeneral {
    
    // ✅ CORRECTO
    @Column(name = "fecha_hora")
    private Instant fechaHora;
    
    // ❌ INCORRECTO (problemas de timezone)
    // private LocalDateTime fechaHora;
}
```

---

### Formato JSON

**Backend espera/envía**:
```json
{
  "fechaHora": "2025-01-20T15:30:00Z"
}
```

La `Z` significa **UTC/Zulu time**.

---

### Conversión en Frontend

```javascript
// JavaScript automáticamente convierte a zona local
const fecha = new Date("2025-01-20T15:30:00Z");

console.log(fecha.toLocaleString());
// Usuario en México (GMT-6): "20/01/2025, 09:30:00"
// Usuario en España (GMT+1): "20/01/2025, 16:30:00"
```

---

### Buenas Prácticas

1. **Backend**: Siempre trabajar en UTC (`Instant`)
2. **Base de Datos**: Almacenar en UTC
3. **API**: Enviar/recibir en formato ISO-8601 con `Z`
4. **Frontend**: Convertir a zona local solo para mostrar

---

## 📝 Resumen de Funcionalidades

| Funcionalidad | Descripción | Archivo Principal |
|---------------|-------------|-------------------|
| **Flags de Estado** | Sistema de 4 flags simultáneos | `RecordatorioGeneral.java` |
| **Scheduler** | Actualización automática cada 10 min | `RecordatorioScheduler.java` |
| **Repeticiones** | Creación automática de siguientes | `RecordatorioService.java` |
| **Cloudinary** | Subida de imágenes a la nube | `ImageService.java` |
| **Timezones** | Uso de Instant (UTC) | Todas las entidades |

---

**Última actualización**: 17 de noviembre de 2025

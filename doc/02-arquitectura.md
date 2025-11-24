# 🏗️ Arquitectura del Sistema PetCare Backend

## 📋 Tabla de Contenidos
1. [Visión General](#visión-general)
2. [Arquitectura en Capas](#arquitectura-en-capas)
3. [Estructura de Paquetes](#estructura-de-paquetes)
4. [Patrón MVC](#patrón-mvc)
5. [Flujo de Peticiones](#flujo-de-peticiones)
6. [Componentes Principales](#componentes-principales)

---

## 🎯 Visión General

PetCare Backend sigue una **arquitectura en capas** basada en el patrón **MVC (Model-View-Controller)** adaptado para APIs REST. La arquitectura está diseñada para ser:

- ✅ **Escalable**: Fácil agregar nuevas funcionalidades
- ✅ **Mantenible**: Separación clara de responsabilidades
- ✅ **Testeable**: Cada capa puede probarse independientemente
- ✅ **Modular**: Componentes desacoplados

---

## 🏛️ Arquitectura en Capas

```
┌─────────────────────────────────────────────────────────┐
│                    CLIENTE (Frontend)                    │
│              React Native / HTTP Requests                │
└──────────────────────┬──────────────────────────────────┘
                       │ HTTP/JSON
                       ▼
┌─────────────────────────────────────────────────────────┐
│                  CAPA DE PRESENTACIÓN                    │
│                    (Controladores)                       │
│  • AuthController                                        │
│  • MascotaController                                     │
│  • RecordatorioController                                │
│  • PlanController                                        │
│  • UsuarioController                                     │
│  • CatalogoController                                    │
│                                                          │
│  Responsabilidad:                                        │
│  - Recibir peticiones HTTP                               │
│  - Validar datos de entrada                              │
│  - Convertir JSON a objetos Java                         │
│  - Manejar errores HTTP                                  │
│  - Retornar respuestas JSON                              │
└──────────────────────┬──────────────────────────────────┘
                       │ Llamadas a métodos
                       ▼
┌─────────────────────────────────────────────────────────┐
│                  CAPA DE SEGURIDAD                       │
│                  (Spring Security)                       │
│  • SecurityConfig                                        │
│  • JwtAuthenticationFilter                               │
│  • JwtUtil                                               │
│                                                          │
│  Responsabilidad:                                        │
│  - Validar tokens JWT                                    │
│  - Autenticar usuarios                                   │
│  - Autorizar acceso a endpoints                          │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│                  CAPA DE NEGOCIO                         │
│                    (Servicios)                           │
│  • AuthService                                           │
│  • UsuarioService                                        │
│  • MascotaService                                        │
│  • RecordatorioService                                   │
│  • PlanService                                           │
│  • CatalogoService                                       │
│  • ImageService                                          │
│  • RecordatorioScheduler                                 │
│                                                          │
│  Responsabilidad:                                        │
│  - Implementar lógica de negocio                         │
│  - Validar reglas de negocio                             │
│  - Coordinar operaciones                                 │
│  - Transformar DTOs a entidades                          │
│  - Manejar transacciones                                 │
└──────────────────────┬──────────────────────────────────┘
                       │ Operaciones CRUD
                       ▼
┌─────────────────────────────────────────────────────────┐
│                  CAPA DE PERSISTENCIA                    │
│                   (Repositorios)                         │
│  • UsuarioRepository                                     │
│  • MascotaRepository                                     │
│  • RecordatorioRepository                                │
│  • RecordatorioPlanRepository                            │
│  • PlanRepository                                        │
│  • EspecieRepository                                     │
│  • RazaRepository                                        │
│                                                          │
│  Responsabilidad:                                        │
│  - Acceso a base de datos (CRUD)                         │
│  - Queries personalizadas                                │
│  - Abstracción de JPA                                    │
└──────────────────────┬──────────────────────────────────┘
                       │ JPA/Hibernate
                       ▼
┌─────────────────────────────────────────────────────────┐
│                  CAPA DE DATOS                           │
│                   (PostgreSQL)                           │
│  • Tablas: usuarios, mascotas, recordatorios_generales, │
│    recordatorios_planes, planes, especies, razas        │
└─────────────────────────────────────────────────────────┘
```

---

## 📁 Estructura de Paquetes

```
src/main/java/com/petcarecompany/petcare_backend/
│
├── 📂 config/                          # Configuraciones del sistema
│   ├── CloudinaryConfig.java          # Config de Cloudinary
│   ├── JwtAuthenticationFilter.java   # Filtro JWT
│   ├── JwtUtil.java                   # Utilidad JWT
│   ├── SecurityConfig.java            # Configuración de seguridad
│   └── ValidationConfig.java          # Validaciones
│
├── 📂 controlador/                     # Capa de presentación (REST)
│   ├── AuthController.java            # Autenticación
│   ├── CatalogoController.java        # Especies y razas
│   ├── MascotaController.java         # CRUD mascotas
│   ├── PlanController.java            # Planes de cuidado
│   ├── RecordatorioController.java    # Recordatorios
│   └── UsuarioController.java         # Perfil de usuario
│
├── 📂 dto/                             # Data Transfer Objects
│   └── (actualmente vacío)
│
├── 📂 modelo/                          # Entidades y DTOs
│   ├── 🗂️ Entidades JPA:
│   │   ├── Usuario.java
│   │   ├── Mascota.java
│   │   ├── RecordatorioGeneral.java
│   │   ├── RecordatorioPlan.java
│   │   ├── Plan.java
│   │   ├── Especie.java
│   │   └── Raza.java
│   │
│   ├── 🗂️ Request DTOs (entrada):
│   │   ├── ActualizarPerfilRequest.java
│   │   ├── LoginRequest.java
│   │   ├── MascotaRequest.java
│   │   ├── RecordatorioRequest.java
│   │   └── RegistroRequest.java
│   │
│   └── 🗂️ Response DTOs (salida):
│       ├── AuthResponse.java
│       ├── EspecieResponse.java
│       ├── MascotaResponse.java
│       ├── RecordatorioResponse.java
│       ├── RazaResponse.java
│       └── UsuarioResponse.java
│
├── 📂 repositorio/                     # Capa de persistencia
│   ├── EspecieRepository.java
│   ├── MascotaRepository.java
│   ├── PlanRepository.java
│   ├── RazaRepository.java
│   ├── RecordatorioPlanRepository.java
│   ├── RecordatorioRepository.java
│   └── UsuarioRepository.java
│
├── 📂 servicio/                        # Capa de negocio
│   ├── AuthService.java               # Lógica de autenticación
│   ├── CatalogoService.java           # Catálogos de especies/razas
│   ├── ImageService.java              # Subida de imágenes
│   ├── MascotaService.java            # Lógica de mascotas
│   ├── PlanService.java               # Lógica de planes
│   ├── RecordatorioScheduler.java     # Tareas programadas
│   ├── RecordatorioService.java       # Lógica de recordatorios
│   └── UsuarioService.java            # Lógica de usuarios
│
└── PetcareBackendApplication.java      # Clase principal
```

---

## 🎯 Patrón MVC (Adaptado para REST)

### **Model (Modelo)**
**Ubicación**: `modelo/`

**Componentes**:
- **Entidades JPA**: Representan tablas de la base de datos
- **DTOs**: Objetos para transferencia de datos (Request/Response)

**Ejemplo**:
```java
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String email;
    private String alias;
    private String contrasena;
    
    @OneToMany(mappedBy = "usuario")
    private List<Mascota> mascotas;
}
```

---

### **Controller (Controlador)**
**Ubicación**: `controlador/`

**Responsabilidades**:
- Definir endpoints REST (`@RestController`)
- Validar entrada de datos (`@Valid`)
- Manejar respuestas HTTP
- Extraer información de autenticación

**Ejemplo**:
```java
@RestController
@RequestMapping("/api/mascotas")
@RequiredArgsConstructor
public class MascotaController {
    
    private final MascotaService mascotaService;
    
    @PostMapping
    public ResponseEntity<?> crearMascota(
        @Valid @RequestBody MascotaRequest request,
        Authentication authentication
    ) {
        String alias = authentication.getName();
        MascotaResponse response = mascotaService.crearMascota(alias, request);
        return ResponseEntity.status(201).body(response);
    }
}
```

---

### **Service (Servicio - Lógica de Negocio)**
**Ubicación**: `servicio/`

**Responsabilidades**:
- Implementar reglas de negocio
- Coordinar múltiples repositorios
- Transformar entidades a DTOs
- Manejar transacciones (`@Transactional`)

**Ejemplo**:
```java
@Service
@RequiredArgsConstructor
public class MascotaService {
    
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
    
    @Transactional
    public MascotaResponse crearMascota(String alias, MascotaRequest request) {
        Usuario usuario = usuarioRepository.findByAlias(alias)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        Mascota mascota = new Mascota();
        mascota.setNombre(request.getNombre());
        mascota.setEspecie(request.getEspecie());
        mascota.setUsuario(usuario);
        
        mascotaRepository.save(mascota);
        
        return convertirAResponse(mascota);
    }
}
```

---

### **Repository (Repositorio - Persistencia)**
**Ubicación**: `repositorio/`

**Responsabilidades**:
- Acceso a base de datos
- Queries JPQL personalizadas
- Abstracción de JPA

**Ejemplo**:
```java
@Repository
public interface MascotaRepository extends JpaRepository<Mascota, Long> {
    
    List<Mascota> findByUsuarioIdAndActivoTrue(Long usuarioId);
    
    @Query("SELECT m FROM Mascota m WHERE m.usuario.id = ?1 AND m.especie = ?2")
    List<Mascota> findByUsuarioAndEspecie(Long usuarioId, String especie);
}
```

---

## 🔄 Flujo de Peticiones

### Ejemplo: Crear una Mascota

```
1. Cliente (Frontend)
   POST /api/mascotas
   Headers: Authorization: Bearer <token>
   Body: { "nombre": "Max", "especie": "Perro" }
   
   ↓

2. JwtAuthenticationFilter
   - Extrae token del header
   - Valida token con JwtUtil
   - Autentica usuario
   - Pasa al siguiente filtro
   
   ↓

3. SecurityConfig
   - Verifica que endpoint requiere autenticación
   - Permite acceso si token es válido
   
   ↓

4. MascotaController.crearMascota()
   - Recibe MascotaRequest
   - Valida con @Valid
   - Obtiene alias del Authentication
   - Llama a MascotaService
   
   ↓

5. MascotaService.crearMascota()
   - Busca usuario por alias
   - Valida reglas de negocio
   - Crea entidad Mascota
   - Guarda en repositorio
   - Convierte a MascotaResponse
   
   ↓

6. MascotaRepository.save()
   - Ejecuta INSERT en PostgreSQL
   - Retorna entidad persistida
   
   ↓

7. MascotaController
   - Retorna ResponseEntity con status 201
   - Body: MascotaResponse (JSON)
   
   ↓

8. Cliente (Frontend)
   - Recibe JSON con mascota creada
```

---

## 🧩 Componentes Principales

### 1. **Configuración de Seguridad**
**Archivo**: `config/SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/api/catalogos/**").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, 
                UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

**Características**:
- ✅ Sessions stateless (sin cookies)
- ✅ CSRF deshabilitado (API REST)
- ✅ Endpoints públicos: `/api/auth/**`, `/api/catalogos/**`
- ✅ Filtro JWT antes de autenticación estándar

---

### 2. **Sistema JWT**
**Archivos**: 
- `config/JwtUtil.java` - Generación y validación
- `config/JwtAuthenticationFilter.java` - Filtro de peticiones

**Flujo**:
```
1. Login exitoso → JwtUtil.generateToken(alias)
2. Token enviado al cliente
3. Cliente envía token en header: Authorization: Bearer <token>
4. JwtAuthenticationFilter intercepta
5. JwtUtil.validateToken() y extractUsername()
6. Usuario autenticado en SecurityContext
```

---

### 3. **Scheduler Automático**
**Archivo**: `servicio/RecordatorioScheduler.java`

```java
@Service
@Slf4j
public class RecordatorioScheduler {
    
    @Scheduled(cron = "0 */10 * * * *")  // Cada 10 minutos
    @Transactional
    public void actualizarFlagsRecordatorios() {
        Instant ahora = Instant.now();
        
        // Actualizar estados automáticamente
        List<RecordatorioGeneral> recordatorios = 
            recordatorioRepository.findRecordatoriosNoCompletados();
        
        for (RecordatorioGeneral r : recordatorios) {
            if (r.getFechaHora().isBefore(ahora)) {
                r.setEsVencido(true);
                r.setEsPendiente(false);
            }
        }
    }
}
```

**Anotación clave**: `@EnableScheduling` en la clase principal

---

### 4. **Integración con Cloudinary**
**Archivo**: `servicio/ImageService.java`

```java
@Service
public class ImageService {
    
    private final Cloudinary cloudinary;
    
    public String subirImagen(MultipartFile file, String folder) {
        Map uploadResult = cloudinary.uploader().upload(
            file.getBytes(),
            ObjectUtils.asMap("folder", folder)
        );
        
        return uploadResult.get("secure_url").toString();
    }
}
```

---

## 📊 Diagrama de Componentes

```
┌─────────────────────────────────────────────────────┐
│           Spring Boot Application                   │
│                                                     │
│  ┌──────────────┐      ┌──────────────┐           │
│  │  Controllers │◄─────┤   Security   │           │
│  │              │      │   Filters    │           │
│  └──────┬───────┘      └──────────────┘           │
│         │                                          │
│         ▼                                          │
│  ┌──────────────┐      ┌──────────────┐           │
│  │   Services   │◄─────┤  Scheduler   │           │
│  │              │      │   (Cron)     │           │
│  └──────┬───────┘      └──────────────┘           │
│         │                                          │
│         ▼                                          │
│  ┌──────────────┐      ┌──────────────┐           │
│  │ Repositories │      │  Cloudinary  │           │
│  │     (JPA)    │      │   Service    │           │
│  └──────┬───────┘      └──────────────┘           │
│         │                                          │
└─────────┼──────────────────────────────────────────┘
          │
          ▼
    ┌──────────┐
    │PostgreSQL│
    └──────────┘
```

---

## 🎓 Principios Aplicados

### **1. Separation of Concerns (SoC)**
Cada capa tiene una responsabilidad clara y única.

### **2. Dependency Injection**
Uso de `@RequiredArgsConstructor` (Lombok) para inyección por constructor.

### **3. Single Responsibility Principle (SRP)**
Cada clase tiene una única razón para cambiar.

### **4. Open/Closed Principle**
Abierto para extensión, cerrado para modificación.

### **5. Don't Repeat Yourself (DRY)**
Reutilización de código mediante servicios compartidos.

---

## 📝 Notas Técnicas

### **Transacciones**
- Uso de `@Transactional` en capa de servicio
- Rollback automático en caso de excepciones

### **Validaciones**
- Bean Validation con `@Valid` en controladores
- Validaciones de negocio en servicios

### **Manejo de Errores**
- Try-catch en controladores
- Respuestas HTTP estándar (200, 201, 400, 401, 404, 500)

---

**Última actualización**: 17 de noviembre de 2025

# 👨‍💻 Guía de Desarrollo - PetCare Backend

## 📋 Tabla de Contenidos
1. [Convenciones de Código](#convenciones-de-código)
2. [Estructura de Archivos](#estructura-de-archivos)
3. [Buenas Prácticas](#buenas-prácticas)
4. [Manejo de Errores](#manejo-de-errores)
5. [Logging](#logging)
6. [Testing](#testing)
7. [Flujo de Trabajo](#flujo-de-trabajo)

---

## 📝 Convenciones de Código

### Nomenclatura

#### Clases
```java
// ✅ PascalCase para clases
public class MascotaService { }
public class RecordatorioController { }

// ❌ Evitar
public class mascotaservice { }
public class recordatorio_controller { }
```

#### Métodos y Variables
```java
// ✅ camelCase
private String nombreUsuario;
public void crearMascota() { }

// ❌ Evitar
private String NombreUsuario;
public void CrearMascota() { }
```

#### Constantes
```java
// ✅ UPPER_SNAKE_CASE
public static final String JWT_SECRET_KEY = "...";
public static final int MAX_FILE_SIZE = 5242880;

// ❌ Evitar
public static final String jwtSecretKey = "...";
```

---

### Anotaciones de Lombok

```java
// ✅ Usar Lombok para reducir boilerplate
@Data                    // Getters, setters, toString, equals, hashCode
@NoArgsConstructor      // Constructor vacío
@AllArgsConstructor     // Constructor con todos los campos
@RequiredArgsConstructor // Constructor con campos final/non-null
@Builder                // Patrón Builder
@Slf4j                  // Logger automático

// Ejemplo completo
@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String email;
    private String alias;
}
```

---

### Organización de Imports

```java
// 1. Imports de Java estándar
import java.time.Instant;
import java.util.List;

// 2. Imports de librerías externas
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

// 3. Imports del proyecto
import com.petcarecompany.petcare_backend.modelo.Usuario;
```

---

## 📁 Estructura de Archivos

### Naming de Archivos

```
✅ CORRECTO:
Usuario.java              (Entidad)
UsuarioRepository.java    (Repositorio)
UsuarioService.java       (Servicio)
UsuarioController.java    (Controlador)
UsuarioResponse.java      (DTO Response)
UsuarioRequest.java       (DTO Request)

❌ INCORRECTO:
user.java
UserRepo.java
UsuarioServ.java
```

---

### Ubicación de Archivos

```
src/main/java/com/petcarecompany/petcare_backend/
│
├── config/
│   ├── SecurityConfig.java
│   ├── JwtUtil.java
│   └── CloudinaryConfig.java
│
├── controlador/
│   ├── AuthController.java
│   ├── MascotaController.java
│   └── RecordatorioController.java
│
├── modelo/
│   ├── Usuario.java              # Entidades
│   ├── LoginRequest.java         # Request DTOs
│   └── AuthResponse.java         # Response DTOs
│
├── repositorio/
│   ├── UsuarioRepository.java
│   └── MascotaRepository.java
│
└── servicio/
    ├── AuthService.java
    └── MascotaService.java
```

---

## ✅ Buenas Prácticas

### 1. Inyección de Dependencias

```java
// ✅ RECOMENDADO: Constructor injection con Lombok
@Service
@RequiredArgsConstructor
public class MascotaService {
    private final MascotaRepository mascotaRepository;
    private final UsuarioRepository usuarioRepository;
}

// ❌ EVITAR: Field injection
@Service
public class MascotaService {
    @Autowired
    private MascotaRepository mascotaRepository;
}
```

**Razón**: Constructor injection es más testeable y hace las dependencias explícitas.

---

### 2. Uso de Optional

```java
// ✅ CORRECTO: Manejar Optional correctamente
public Usuario buscarUsuario(String alias) {
    return usuarioRepository.findByAlias(alias)
        .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
}

// ❌ EVITAR: Retornar null
public Usuario buscarUsuario(String alias) {
    Usuario usuario = usuarioRepository.findByAlias(alias).get();
    return usuario;  // Puede lanzar NoSuchElementException
}
```

---

### 3. Transacciones

```java
// ✅ CORRECTO: @Transactional en capa de servicio
@Service
@RequiredArgsConstructor
public class MascotaService {
    
    @Transactional  // ✅ Aquí
    public MascotaResponse crearMascota(String alias, MascotaRequest request) {
        Usuario usuario = buscarUsuario(alias);
        Mascota mascota = new Mascota();
        // ...
        return convertirAResponse(mascotaRepository.save(mascota));
    }
}

// ❌ EVITAR: @Transactional en controlador o repositorio
```

---

### 4. Validaciones

```java
// ✅ En DTOs con Bean Validation
public class MascotaRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
    private String nombre;
    
    @NotNull(message = "La especie es obligatoria")
    private String especie;
}

// ✅ En Servicios para lógica de negocio
@Service
public class MascotaService {
    public void crearMascota(String alias, MascotaRequest request) {
        if (request.getPeso() != null && request.getPeso().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
        // ...
    }
}
```

---

### 5. No Exponer Entidades Directamente

```java
// ✅ CORRECTO: Usar DTOs
@GetMapping("/mascotas")
public ResponseEntity<List<MascotaResponse>> obtenerMascotas(
    Authentication authentication
) {
    List<MascotaResponse> mascotas = mascotaService.obtenerMascotas(alias);
    return ResponseEntity.ok(mascotas);
}

// ❌ EVITAR: Retornar entidades JPA directamente
@GetMapping("/mascotas")
public ResponseEntity<List<Mascota>> obtenerMascotas() {
    return ResponseEntity.ok(mascotaRepository.findAll());
    // Expone relaciones, puede causar lazy loading issues
}
```

---

### 6. Soft Delete

```java
// ✅ CORRECTO: Soft delete
@DeleteMapping("/{id}")
public ResponseEntity<?> eliminarMascota(@PathVariable Long id) {
    mascota.setActivo(false);
    mascotaRepository.save(mascota);
    return ResponseEntity.ok("Mascota eliminada exitosamente");
}

// ❌ EVITAR: Hard delete (excepto si es requerimiento)
@DeleteMapping("/{id}")
public ResponseEntity<?> eliminarMascota(@PathVariable Long id) {
    mascotaRepository.deleteById(id);  // Elimina permanentemente
}
```

---

## 🚨 Manejo de Errores

### En Controladores

```java
@PostMapping
public ResponseEntity<?> crearMascota(
    @Valid @RequestBody MascotaRequest request,
    BindingResult bindingResult,
    Authentication authentication
) {
    try {
        // Validar errores de Bean Validation
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest()
                .body(construirErroresValidacion(bindingResult));
        }
        
        String alias = authentication.getName();
        MascotaResponse response = mascotaService.crearMascota(alias, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
        
    } catch (RuntimeException e) {
        log.error("Error al crear mascota: ", e);
        return ResponseEntity.badRequest()
            .body(construirErrorGenerico(e.getMessage()));
    }
}

private Map<String, Object> construirErroresValidacion(BindingResult bindingResult) {
    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("error", "Errores de validación");
    errorResponse.put("status", 400);
    
    Map<String, String> errores = new HashMap<>();
    for (FieldError error : bindingResult.getFieldErrors()) {
        errores.put(error.getField(), error.getDefaultMessage());
    }
    errorResponse.put("errores", errores);
    
    return errorResponse;
}

private Map<String, Object> construirErrorGenerico(String mensaje) {
    Map<String, Object> errorResponse = new HashMap<>();
    errorResponse.put("error", mensaje);
    errorResponse.put("status", 400);
    return errorResponse;
}
```

---

### Crear Excepciones Personalizadas

```java
// Excepción personalizada
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}

// Usar en servicio
@Service
public class MascotaService {
    public MascotaResponse obtenerMascota(Long id) {
        Mascota mascota = mascotaRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException(
                "Mascota con ID " + id + " no encontrada"
            ));
        return convertirAResponse(mascota);
    }
}

// Manejar en controlador
@GetMapping("/{id}")
public ResponseEntity<?> obtenerMascota(@PathVariable Long id) {
    try {
        MascotaResponse response = mascotaService.obtenerMascota(id);
        return ResponseEntity.ok(response);
    } catch (RecursoNoEncontradoException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(e.getMessage());
    }
}
```

---

## 📊 Logging

### Configuración en `application.properties`

```properties
# Niveles de logging
logging.level.root=INFO
logging.level.com.petcarecompany.petcare_backend=DEBUG
logging.level.org.springframework.security=DEBUG
logging.level.org.hibernate.SQL=DEBUG

# Formato de logs
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %msg%n
```

---

### Uso de SLF4J con Lombok

```java
@Service
@RequiredArgsConstructor
@Slf4j  // ✅ Lombok crea automáticamente el logger
public class MascotaService {
    
    public MascotaResponse crearMascota(String alias, MascotaRequest request) {
        log.info("Creando mascota '{}' para usuario '{}'", 
                 request.getNombre(), alias);
        
        try {
            // Lógica...
            log.debug("Mascota creada exitosamente con ID: {}", mascota.getId());
            return response;
            
        } catch (Exception e) {
            log.error("Error al crear mascota: ", e);
            throw e;
        }
    }
}
```

---

### Niveles de Logging

```java
// TRACE: Muy detallado (no usar en producción)
log.trace("Entrando al método crearMascota con request: {}", request);

// DEBUG: Información de debugging
log.debug("Usuario encontrado: {}", usuario.getAlias());

// INFO: Información general
log.info("Mascota '{}' creada exitosamente", mascota.getNombre());

// WARN: Advertencias
log.warn("Intento de crear mascota con especie no válida: {}", especie);

// ERROR: Errores
log.error("Error al subir imagen a Cloudinary: ", exception);
```

---

## 🧪 Testing

### Estructura de Tests

```
src/test/java/com/petcarecompany/petcare_backend/
│
├── servicio/
│   ├── MascotaServiceTest.java
│   └── RecordatorioServiceTest.java
│
├── repositorio/
│   └── MascotaRepositoryTest.java
│
└── controlador/
    └── MascotaControllerTest.java
```

---

### Test de Servicio (Unit Test)

```java
@ExtendWith(MockitoExtension.class)
class MascotaServiceTest {
    
    @Mock
    private MascotaRepository mascotaRepository;
    
    @Mock
    private UsuarioRepository usuarioRepository;
    
    @InjectMocks
    private MascotaService mascotaService;
    
    @Test
    void crearMascota_DeberiaCrearMascotaExitosamente() {
        // Arrange
        String alias = "testuser";
        MascotaRequest request = new MascotaRequest();
        request.setNombre("Max");
        request.setEspecie("Perro");
        
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setAlias(alias);
        
        when(usuarioRepository.findByAlias(alias))
            .thenReturn(Optional.of(usuario));
        
        when(mascotaRepository.save(any(Mascota.class)))
            .thenAnswer(invocation -> {
                Mascota mascota = invocation.getArgument(0);
                mascota.setIdMascota(1L);
                return mascota;
            });
        
        // Act
        MascotaResponse response = mascotaService.crearMascota(alias, request);
        
        // Assert
        assertNotNull(response);
        assertEquals("Max", response.getNombre());
        assertEquals("Perro", response.getEspecie());
        verify(mascotaRepository, times(1)).save(any(Mascota.class));
    }
    
    @Test
    void crearMascota_DeberiaLanzarExcepcion_CuandoUsuarioNoExiste() {
        // Arrange
        String alias = "noexiste";
        MascotaRequest request = new MascotaRequest();
        
        when(usuarioRepository.findByAlias(alias))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, 
            () -> mascotaService.crearMascota(alias, request));
    }
}
```

---

### Test de Repositorio (Integration Test)

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class MascotaRepositoryTest {
    
    @Autowired
    private MascotaRepository mascotaRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Test
    void findByUsuarioIdAndActivoTrue_DeberiaRetornarMascotasActivas() {
        // Arrange
        Usuario usuario = new Usuario();
        usuario.setEmail("test@example.com");
        usuario.setAlias("testuser");
        usuario.setContrasena("hashed");
        usuario = usuarioRepository.save(usuario);
        
        Mascota mascota1 = new Mascota();
        mascota1.setUsuario(usuario);
        mascota1.setNombre("Max");
        mascota1.setEspecie("Perro");
        mascota1.setActivo(true);
        mascotaRepository.save(mascota1);
        
        Mascota mascota2 = new Mascota();
        mascota2.setUsuario(usuario);
        mascota2.setNombre("Luna");
        mascota2.setEspecie("Gato");
        mascota2.setActivo(false);  // Inactiva
        mascotaRepository.save(mascota2);
        
        // Act
        List<Mascota> mascotas = 
            mascotaRepository.findByUsuarioIdAndActivoTrue(usuario.getId());
        
        // Assert
        assertEquals(1, mascotas.size());
        assertEquals("Max", mascotas.get(0).getNombre());
    }
}
```

---

## 🔄 Flujo de Trabajo

### 1. Crear Nueva Funcionalidad

```
1. Crear/modificar Entidad (modelo/)
2. Crear/modificar Repository (repositorio/)
3. Crear Request/Response DTOs (modelo/)
4. Crear/modificar Service (servicio/)
5. Crear/modificar Controller (controlador/)
6. Probar con Postman
7. Escribir tests
8. Commit y push
```

---

### 2. Ejemplo: Agregar Campo a Mascota

#### Paso 1: Modificar Entidad

```java
@Entity
@Table(name = "mascotas")
public class Mascota {
    // ... campos existentes
    
    @Column(name = "microchip", length = 50)
    private String microchip;  // ✨ Nuevo campo
}
```

#### Paso 2: Modificar DTOs

```java
// MascotaRequest
public class MascotaRequest {
    // ... campos existentes
    private String microchip;  // ✨ Nuevo
}

// MascotaResponse
public class MascotaResponse {
    // ... campos existentes
    private String microchip;  // ✨ Nuevo
}
```

#### Paso 3: Modificar Servicio

```java
@Service
public class MascotaService {
    
    private MascotaResponse convertirAResponse(Mascota mascota) {
        MascotaResponse response = new MascotaResponse();
        // ... campos existentes
        response.setMicrochip(mascota.getMicrochip());  // ✨ Nuevo
        return response;
    }
    
    private Mascota convertirAEntidad(MascotaRequest request) {
        Mascota mascota = new Mascota();
        // ... campos existentes
        mascota.setMicrochip(request.getMicrochip());  // ✨ Nuevo
        return mascota;
    }
}
```

#### Paso 4: Probar

```bash
curl -X POST http://localhost:8080/api/mascotas \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Max",
    "especie": "Perro",
    "microchip": "123456789"
  }'
```

---

### 3. Git Workflow

```bash
# Crear rama para nueva feature
git checkout -b feature/agregar-microchip

# Hacer cambios y commits
git add .
git commit -m "feat: agregar campo microchip a mascotas"

# Subir rama
git push origin feature/agregar-microchip

# Crear Pull Request en GitHub
# Después de review, merge a main
```

---

## 📌 Checklist para Pull Requests

Antes de crear un PR, verificar:

- [ ] Código compila sin errores (`mvn clean compile`)
- [ ] Todos los tests pasan (`mvn test`)
- [ ] Logging apropiado agregado
- [ ] DTOs actualizados si es necesario
- [ ] Documentación actualizada (si aplica)
- [ ] Sin código comentado innecesario
- [ ] Sin System.out.println() (usar logger)
- [ ] Manejo de errores adecuado
- [ ] Validaciones agregadas

---

## 🎯 Comandos Útiles

```bash
# Compilar proyecto
mvn clean compile

# Ejecutar tests
mvn test

# Ejecutar aplicación
mvn spring-boot:run

# Crear JAR
mvn clean package

# Limpiar target
mvn clean

# Actualizar dependencias
mvn clean install -U

# Ver árbol de dependencias
mvn dependency:tree
```

---

**Última actualización**: 17 de noviembre de 2025

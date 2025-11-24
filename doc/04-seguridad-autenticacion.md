# 🔐 Seguridad y Autenticación - PetCare Backend

## 📋 Contenidos
1. [Sistema JWT](#sistema-jwt)
2. [Spring Security](#spring-security)
3. [Flujo de Autenticación](#flujo-de-autenticación)
4. [Configuración de Seguridad](#configuración-de-seguridad)

---

## 🔑 Sistema JWT

### ¿Qué es JWT?
**JSON Web Token** es un estándar abierto (RFC 7519) para transmitir información de forma segura entre partes como un objeto JSON.

### Estructura del Token
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0dXNlciIsImlhdCI6MTYxNjIzOTAyMiwiZXhwIjoxNjE2MzI1NDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c

┌──────────── Header ─────────────┐┌───────────── Payload ────────────┐┌───────── Signature ──────────┐
│ eyJhbGciOiJIUzI1NiIsInR5cCI6... ││ eyJzdWIiOiJ0ZXN0dXNlciIsImlh... ││ SflKxwRJSMeKKF2QT4fwpMeJf... │
└──────────────────────────────────┘└───────────────────────────────────┘└──────────────────────────────┘
```

**Componentes**:
1. **Header**: Algoritmo y tipo de token
2. **Payload**: Claims (datos del usuario)
3. **Signature**: Firma digital para verificar integridad

---

### Implementación con JJWT 0.12.3

#### Clase: `JwtUtil.java`

```java
@Component
public class JwtUtil {
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;  // 86400000 ms = 24 horas
    
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    
    // Generar token
    public String generateToken(String alias) {
        return Jwts.builder()
                .subject(alias)              // ✅ API moderna
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())   // ✅ Auto-detecta algoritmo
                .compact();
    }
    
    // Extraer username del token
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }
    
    // Validar token
    public boolean validateToken(String token) {
        try {
            extractClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // ✅ API moderna
                .build()
                .parseSignedClaims(token)     // ✅ parseSignedClaims en lugar de parseClaimsJws
                .getPayload();
    }
}
```

**Características**:
- ✅ JJWT 0.12.3 (última versión sin deprecados)
- ✅ Algoritmo HS256 (HMAC-SHA256)
- ✅ Secret key de 256 bits mínimo
- ✅ Expiración configurable

---

### Configuración en `application.properties`

```properties
# Clave secreta (CAMBIAR EN PRODUCCIÓN)
jwt.secret=petcare_secret_key_2024_muy_segura_y_larga_para_jwt_token_generation

# Expiración: 24 horas (en milisegundos)
jwt.expiration=86400000
```

**⚠️ IMPORTANTE**:
- La clave debe tener mínimo 256 bits (32 caracteres)
- NUNCA compartir la clave en repositorios públicos
- Usar variables de entorno en producción

---

## 🛡️ Spring Security

### Configuración Principal

#### Clase: `SecurityConfig.java`

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // ✅ Deshabilitar CSRF para API REST
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // ✅ Sin sesiones
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/error", "/api/catalogos/**").permitAll()  // ✅ Públicos
                .anyRequest().authenticated()  // ✅ Resto protegidos
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);  // ✅ JWT antes
        
        return http.build();
    }
}
```

**Decisiones de Diseño**:
1. **CSRF Deshabilitado**: No necesario en API REST stateless
2. **Sessions Stateless**: No usar cookies ni sesiones del servidor
3. **Endpoints Públicos**: 
   - `/api/auth/**` (registro/login)
   - `/api/catalogos/**` (especies/razas)
   - `/error` (manejo de errores)

---

### Filtro de Autenticación JWT

#### Clase: `JwtAuthenticationFilter.java`

```java
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        
        // 1. Extraer header Authorization
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 2. Extraer token (quitar "Bearer ")
        String token = authHeader.substring(7);
        
        try {
            // 3. Validar token
            if (jwtUtil.validateToken(token)) {
                
                // 4. Extraer username (alias)
                String alias = jwtUtil.extractUsername(token);
                
                // 5. Crear autenticación
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(alias, null, new ArrayList<>());
                
                // 6. Guardar en contexto de seguridad
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        } catch (Exception e) {
            // Token inválido, continuar sin autenticar
        }
        
        // 7. Continuar cadena de filtros
        filterChain.doFilter(request, response);
    }
}
```

**Flujo**:
1. Intercepta TODAS las peticiones
2. Extrae header `Authorization`
3. Valida formato `Bearer <token>`
4. Verifica token con `JwtUtil`
5. Autentica usuario en `SecurityContext`
6. Permite acceso a endpoints protegidos

---

## 🔄 Flujo de Autenticación

### 1. Registro de Usuario

```
┌──────────┐                      ┌────────────┐                    ┌──────────┐
│  Cliente │                      │  Backend   │                    │PostgreSQL│
└────┬─────┘                      └─────┬──────┘                    └────┬─────┘
     │                                  │                                │
     │ POST /api/auth/registro          │                                │
     │ { email, alias, contrasena }     │                                │
     ├─────────────────────────────────>│                                │
     │                                  │                                │
     │                                  │ 1. Validar email/alias únicos  │
     │                                  ├───────────────────────────────>│
     │                                  │                                │
     │                                  │ 2. Hashear contraseña (BCrypt) │
     │                                  │                                │
     │                                  │ 3. Guardar usuario             │
     │                                  ├───────────────────────────────>│
     │                                  │                                │
     │                                  │ 4. Generar JWT                 │
     │                                  │    - subject: alias            │
     │                                  │    - expiration: 24h           │
     │                                  │                                │
     │ 201 Created                      │                                │
     │ { token, alias, email }          │                                │
     │<─────────────────────────────────┤                                │
     │                                  │                                │
```

---

### 2. Inicio de Sesión

```
┌──────────┐                      ┌────────────┐                    ┌──────────┐
│  Cliente │                      │  Backend   │                    │PostgreSQL│
└────┬─────┘                      └─────┬──────┘                    └────┬─────┘
     │                                  │                                │
     │ POST /api/auth/login             │                                │
     │ { alias, contrasena }            │                                │
     ├─────────────────────────────────>│                                │
     │                                  │                                │
     │                                  │ 1. Buscar usuario por alias    │
     │                                  ├───────────────────────────────>│
     │                                  │<───────────────────────────────┤
     │                                  │                                │
     │                                  │ 2. Verificar contraseña        │
     │                                  │    BCrypt.matches()            │
     │                                  │                                │
     │                                  │ 3. Generar JWT                 │
     │                                  │                                │
     │ 200 OK                           │                                │
     │ { token, alias, email }          │                                │
     │<─────────────────────────────────┤                                │
     │                                  │                                │
```

---

### 3. Acceso a Endpoint Protegido

```
┌──────────┐                      ┌────────────┐                    ┌──────────┐
│  Cliente │                      │  Backend   │                    │PostgreSQL│
└────┬─────┘                      └─────┬──────┘                    └────┬─────┘
     │                                  │                                │
     │ GET /api/mascotas                │                                │
     │ Authorization: Bearer <token>    │                                │
     ├─────────────────────────────────>│                                │
     │                                  │                                │
     │                      ┌───────────┴───────────┐                    │
     │                      │ JwtAuthenticationFilter│                   │
     │                      │                       │                    │
     │                      │ 1. Extraer token      │                    │
     │                      │ 2. Validar firma      │                    │
     │                      │ 3. Verificar expiración│                   │
     │                      │ 4. Extraer alias      │                    │
     │                      │ 5. Autenticar         │                    │
     │                      └───────────┬───────────┘                    │
     │                                  │                                │
     │                      ┌───────────▼───────────┐                    │
     │                      │   SecurityContext      │                    │
     │                      │   alias: "testuser"   │                    │
     │                      └───────────┬───────────┘                    │
     │                                  │                                │
     │                                  │ GET mascotas del usuario       │
     │                                  ├───────────────────────────────>│
     │                                  │<───────────────────────────────┤
     │                                  │                                │
     │ 200 OK                           │                                │
     │ [lista de mascotas]              │                                │
     │<─────────────────────────────────┤                                │
     │                                  │                                │
```

---

## 🔒 Encriptación de Contraseñas

### BCrypt

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

**Características**:
- ✅ Algoritmo de hash unidireccional
- ✅ Salt aleatorio automático
- ✅ Protección contra rainbow tables
- ✅ Resistente a ataques de fuerza bruta

**Uso**:
```java
// Hashear contraseña al registrar
String hashedPassword = passwordEncoder.encode("123456");
// Resultado: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

// Verificar contraseña al hacer login
boolean matches = passwordEncoder.matches("123456", hashedPassword);
```

---

## 🔑 Obtener Usuario Autenticado

### En Controladores

```java
@GetMapping("/api/mascotas")
public ResponseEntity<?> obtenerMascotas(Authentication authentication) {
    String alias = authentication.getName();  // ✅ Obtener alias del token
    // ...
}
```

**Alternativa con Principal**:
```java
@GetMapping("/api/mascotas")
public ResponseEntity<?> obtenerMascotas(Principal principal) {
    String alias = principal.getName();
}
```

---

## 📝 Buenas Prácticas

### ✅ DO (Hacer)
- Usar HTTPS en producción
- Tokens de corta duración (24h máximo)
- Almacenar secret en variables de entorno
- Refresh tokens para renovación
- Logout en cliente (eliminar token)

### ❌ DON'T (Evitar)
- Guardar tokens en LocalStorage (usar HttpOnly cookies)
- Secret keys cortas (< 256 bits)
- Tokens sin expiración
- Enviar contraseñas sin hashear
- Loguear tokens completos

---

**Última actualización**: 17 de noviembre de 2025

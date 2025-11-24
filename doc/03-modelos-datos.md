# 🗄️ Modelos de Datos - PetCare Backend

## 📋 Tabla de Contenidos
1. [Esquema de Base de Datos](#esquema-de-base-de-datos)
2. [Entidades JPA](#entidades-jpa)
3. [Relaciones entre Entidades](#relaciones-entre-entidades)
4. [DTOs (Data Transfer Objects)](#dtos-data-transfer-objects)

---

## 🗂️ Esquema de Base de Datos

### Diagrama ER

```
┌─────────────────┐         ┌─────────────────┐
│    USUARIOS     │         │    ESPECIES     │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │         │ id (PK)         │
│ email (UNIQUE)  │         │ nombre (UNIQUE) │
│ alias (UNIQUE)  │         │ descripcion     │
│ contrasena      │         └────────┬────────┘
│ foto_perfil     │                  │
│ fecha_registro  │                  │ 1:N
│ activo          │                  │
└────────┬────────┘         ┌────────▼────────┐
         │                  │      RAZAS      │
         │ 1:N              ├─────────────────┤
         │                  │ id (PK)         │
┌────────▼────────┐         │ nombre          │
│    MASCOTAS     │         │ descripcion     │
├─────────────────┤         │ id_especie (FK) │
│ id_mascota (PK) │         └─────────────────┘
│ id_usuario (FK) │
│ nombre          │
│ especie         │
│ raza            │
│ especie_pers.   │
│ raza_pers.      │
│ fecha_nacim.    │
│ genero          │
│ peso            │
│ color           │
│ foto_url        │
│ activo          │
│ fecha_registro  │
└────────┬────────┘
         │
         │ 1:N
         │
┌────────▼────────┐         ┌──────────────────────┐
│     PLANES      │         │ RECORDATORIOS_       │
├─────────────────┤         │    GENERALES         │
│ id_plan (PK)    │         ├──────────────────────┤
│ nombre          │         │ id_recordatorio (PK) │
│ descripcion     │         │ id_usuario (FK)      │
│ icono           │         │ titulo               │
│ id_mascota (FK) │         │ descripcion          │
│ id_usuario (FK) │         │ fecha_hora           │
│ activo          │         │ tipo                 │
│ fecha_creacion  │         │ repetir              │
└────────┬────────┘         │ es_pendiente         │
         │                  │ es_cercano           │
         │ 1:N              │ es_vencido           │
         │                  │ es_completado        │
┌────────▼─────────────┐    │ fecha_completado     │
│ RECORDATORIOS_PLANES │    │ notas                │
├──────────────────────┤    │ activo               │
│ id_rec_plan (PK)     │    │ fecha_creacion       │
│ titulo               │    └──────────────────────┘
│ descripcion          │
│ fecha_hora           │
│ tipo                 │
│ repetir              │
│ notas                │
│ id_plan (FK)         │
│ id_usuario (FK)      │
│ activo               │
│ es_completado        │
│ fecha_completado     │
│ es_vencido           │
│ es_cercano           │
│ fecha_creacion       │
└──────────────────────┘
```

---

## 📊 Entidades JPA

### 1. Usuario

**Tabla**: `usuarios`

```java
@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    private String email;
    
    @Column(nullable = false, unique = true, length = 50)
    private String alias;
    
    @Column(nullable = false)
    private String contrasena;  // BCrypt hash
    
    @Column(name = "foto_perfil", length = 255)
    private String fotoPerfil;  // URL de Cloudinary
    
    @CreationTimestamp
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
    
    @Column(nullable = false)
    private Boolean activo = true;
    
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Mascota> mascotas = new ArrayList<>();
}
```

**Constraints**:
- `email`: UNIQUE, NOT NULL
- `alias`: UNIQUE, NOT NULL
- `contrasena`: NOT NULL (hasheada)

---

### 2. Mascota

**Tabla**: `mascotas`

```java
@Entity
@Table(name = "mascotas")
public class Mascota {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mascota")
    private Long idMascota;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnore
    private Usuario usuario;
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Column(nullable = false, length = 50)
    private String especie;
    
    @Column(length = 100)
    private String raza;
    
    @Column(name = "especie_personalizada")
    private Boolean especiePersonalizada = false;
    
    @Column(name = "raza_personalizada")
    private Boolean razaPersonalizada = false;
    
    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;
    
    @Column(length = 20)
    private String genero;
    
    @Column(precision = 5, scale = 2)
    private BigDecimal peso;
    
    @Column(length = 50)
    private String color;
    
    @Column(name = "foto_url", length = 255)
    private String fotoUrl;
    
    @Column(nullable = false)
    private Boolean activo = true;
    
    @CreationTimestamp
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}
```

**Características**:
- Permite especies/razas del catálogo o personalizadas
- Soft delete con campo `activo`
- Relación ManyToOne con Usuario

---

### 3. RecordatorioGeneral

**Tabla**: `recordatorios_generales`

```java
@Entity
@Table(name = "recordatorios_generales")
public class RecordatorioGeneral {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recordatorio")
    private Long idRecordatorio;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    @JsonIgnore
    private Usuario usuario;
    
    @Column(nullable = false, length = 200)
    private String titulo;
    
    @Column(length = 500)
    private String descripcion;
    
    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;  // ✅ UTC
    
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TipoRecordatorio tipo = TipoRecordatorio.OTRO;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Repeticion repetir = Repeticion.NINGUNO;
    
    // Flags de estado
    @Column(name = "es_pendiente", nullable = false)
    private Boolean esPendiente = true;
    
    @Column(name = "es_cercano", nullable = false)
    private Boolean esCercano = false;
    
    @Column(name = "es_vencido", nullable = false)
    private Boolean esVencido = false;
    
    @Column(name = "es_completado", nullable = false)
    private Boolean esCompletado = false;
    
    @Column(name = "fecha_completado")
    private Instant fechaCompletado;
    
    @Column(length = 500)
    private String notas;
    
    @Column(nullable = false)
    private Boolean activo = true;
    
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;
    
    // Enums
    public enum TipoRecordatorio {
        COMPRA, CITA, ADMINISTRATIVO, MEDICAMENTO, LIMPIEZA, OTRO
    }
    
    public enum Repeticion {
        NINGUNO, DIARIO, SEMANAL, MENSUAL, ANUAL
    }
}
```

**Sistema de Flags**:
- Múltiples estados simultáneos posibles
- Actualización automática por Scheduler
- Ver [06-funcionalidades-especiales.md](./06-funcionalidades-especiales.md) para más detalles

---

### 4. Plan

**Tabla**: `planes`

```java
@Entity
@Table(name = "planes")
public class Plan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plan")
    private Long idPlan;
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(length = 10)
    private String icono;  // Emoji
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_mascota", nullable = false)
    private Mascota mascota;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    
    @Column(nullable = false)
    private Boolean activo = true;
    
    @CreationTimestamp
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;
    
    @Column(name = "fecha_actualizacion")
    private Instant fechaActualizacion;
    
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = Instant.now();
    }
}
```

---

### 5. RecordatorioPlan

**Tabla**: `recordatorios_planes`

```java
@Entity
@Table(name = "recordatorios_planes")
public class RecordatorioPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recordatorio_plan")
    private Long idRecordatorioPlan;
    
    @Column(nullable = false, length = 200)
    private String titulo;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column(name = "fecha_hora", nullable = false)
    private Instant fechaHora;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private TipoRecordatorio tipo = TipoRecordatorio.OTRO;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Repeticion repetir = Repeticion.NINGUNO;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_plan", nullable = false)
    private Plan plan;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    
    @Column(nullable = false)
    private Boolean activo = true;
    
    @Column(name = "es_completado", nullable = false)
    private Boolean esCompletado = false;
    
    // ... más campos similares a RecordatorioGeneral
}
```

---

### 6. Especie

**Tabla**: `especies`

```java
@Entity
@Table(name = "especies")
public class Especie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    private String nombre;
    
    @Column(length = 255)
    private String descripcion;
    
    @OneToMany(mappedBy = "especie", cascade = CascadeType.ALL)
    private List<Raza> razas = new ArrayList<>();
}
```

---

### 7. Raza

**Tabla**: `razas`

```java
@Entity
@Table(name = "razas")
public class Raza {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String nombre;
    
    @Column(length = 255)
    private String descripcion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_especie", nullable = false)
    private Especie especie;
}
```

---

## 🔗 Relaciones entre Entidades

### Usuario ↔ Mascota
- **Tipo**: OneToMany (1:N)
- **Usuario**: Un usuario puede tener múltiples mascotas
- **Cascada**: ALL (eliminar usuario elimina sus mascotas)
- **Orphan Removal**: true

### Usuario ↔ RecordatorioGeneral
- **Tipo**: OneToMany (1:N)
- **Cascada**: ALL

### Mascota ↔ Plan
- **Tipo**: OneToMany (1:N)
- **Una mascota puede tener múltiples planes**

### Plan ↔ RecordatorioPlan
- **Tipo**: OneToMany (1:N)
- **Un plan puede tener múltiples recordatorios**

### Especie ↔ Raza
- **Tipo**: OneToMany (1:N)
- **Una especie tiene múltiples razas**

---

## 📦 DTOs (Data Transfer Objects)

### Request DTOs (Entrada)

#### 1. RegistroRequest
```java
public class RegistroRequest {
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Email inválido")
    private String email;
    
    @NotBlank(message = "El alias es obligatorio")
    @Size(min = 3, max = 50)
    private String alias;
    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6)
    private String contrasena;
}
```

#### 2. MascotaRequest
```java
public class MascotaRequest {
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;
    
    @NotBlank(message = "La especie es obligatoria")
    private String especie;
    
    private String raza;
    private LocalDate fechaNacimiento;
    private String genero;
    private BigDecimal peso;
    private String color;
    private String fotoUrl;
}
```

#### 3. RecordatorioRequest
```java
public class RecordatorioRequest {
    @NotBlank
    private String titulo;
    
    private String descripcion;
    
    @NotNull
    private Instant fechaHora;
    
    private String tipo;
    private String repetir;
    private String notas;
}
```

---

### Response DTOs (Salida)

#### 1. AuthResponse
```java
public class AuthResponse {
    private String token;
    private String alias;
    private String email;
    private String mensaje;
}
```

#### 2. MascotaResponse
```java
public class MascotaResponse {
    private Long idMascota;
    private String nombre;
    private String especie;
    private String raza;
    private Boolean especiePersonalizada;
    private Boolean razaPersonalizada;
    private LocalDate fechaNacimiento;
    private String genero;
    private BigDecimal peso;
    private String color;
    private String fotoUrl;
    private Boolean activo;
    private LocalDateTime fechaRegistro;
    private String nombreUsuario;
}
```

#### 3. RecordatorioResponse
```java
public class RecordatorioResponse {
    private Long idRecordatorio;
    private String titulo;
    private String descripcion;
    private Instant fechaHora;
    private String tipo;
    private String repetir;
    private Boolean esPendiente;
    private Boolean esCercano;
    private Boolean esVencido;
    private Boolean esCompletado;
    private Instant fechaCompletado;
    private String notas;
    private Boolean activo;
    private Instant fechaCreacion;
}
```

---

## 🔍 Conversión de Entidades a DTOs

### Ejemplo en Servicio

```java
@Service
public class MascotaService {
    
    private MascotaResponse convertirAResponse(Mascota mascota) {
        MascotaResponse response = new MascotaResponse();
        response.setIdMascota(mascota.getIdMascota());
        response.setNombre(mascota.getNombre());
        response.setEspecie(mascota.getEspecie());
        response.setRaza(mascota.getRaza());
        response.setFotoUrl(mascota.getFotoUrl());
        response.setActivo(mascota.getActivo());
        response.setFechaRegistro(mascota.getFechaRegistro());
        response.setNombreUsuario(mascota.getUsuario().getAlias());
        return response;
    }
}
```

---

## 📝 Notas Importantes

### Instant vs LocalDateTime
- **Instant**: UTC, recomendado para almacenamiento
- **LocalDate**: Solo fecha (sin hora)
- **LocalDateTime**: Fecha + hora sin zona horaria

### Soft Delete
Todas las entidades principales usan `activo` para soft delete en lugar de eliminación física.

### Validaciones
- Bean Validation en Request DTOs
- Constraints de base de datos en entidades
- Validaciones de negocio en servicios

---

**Última actualización**: 17 de noviembre de 2025

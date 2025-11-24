# 📋 Documentación: Filtros de Recordatorios de Planes

## 🎯 Resumen
Los recordatorios de planes funcionan **igual que los recordatorios generales**, con la diferencia de que están asociados a un **Plan** específico de una mascota.

---

## 📌 Estados de Recordatorios de Planes

| Estado | Campo | Condición | Descripción |
|--------|-------|-----------|-------------|
| **Pendiente** | `!esCompletado && !esVencido` | Futuro, no completado, no vencido | Recordatorio por hacer |
| **Cercano** | `esCercano = true` | Próximas 24 horas | Se acerca la fecha/hora |
| **Vencido** | `esVencido = true` | Fecha/hora pasó | Ya se venció |
| **Completado** | `esCompletado = true` | Marcado como hecho | Usuario lo completó |

---

## 🔄 Actualización Automática (Scheduler)

### `RecordatorioPlanScheduler.java`
- **Frecuencia**: Cada 10 minutos (`0 */10 * * * *`)
- **Función**: Actualiza automáticamente los flags `esVencido`, `esCercano`
- **Lógica**:
  ```java
  Instant ahora = Instant.now();
  Instant dentro24h = ahora.plus(24, ChronoUnit.HOURS);

  if (fechaHora.isBefore(ahora)) {
      // → VENCIDO
      esVencido = true;
      esCercano = false;
  } else if (fechaHora.isBefore(dentro24h)) {
      // → CERCANO (próximas 24h)
      esCercano = true;
      esVencido = false;
  } else {
      // → NORMAL (más de 24h)
      esCercano = false;
      esVencido = false;
  }
  ```

---

## 📡 Endpoints (API)

### 1️⃣ **Recordatorios Pendientes**
```http
GET /api/planes/recordatorios/pendientes
Header: alias: usuario123
```
**Query SQL:**
```sql
SELECT * FROM recordatorios_planes 
WHERE usuario = :usuario 
  AND activo = true 
  AND es_completado = false 
  AND es_vencido = false
ORDER BY fecha_hora ASC
```
**Respuesta**: Lista de recordatorios **NO completados** y **NO vencidos** (incluye cercanos)

---

### 2️⃣ **Recordatorios Cercanos**
```http
GET /api/planes/recordatorios/cercanos
Header: alias: usuario123
```
**Query SQL:**
```sql
SELECT * FROM recordatorios_planes 
WHERE usuario = :usuario 
  AND activo = true 
  AND es_completado = false 
  AND es_cercano = true
ORDER BY fecha_hora ASC
```
**Respuesta**: Solo recordatorios con flag `esCercano = true` (próximas 24h)

---

### 3️⃣ **Recordatorios Vencidos**
```http
GET /api/planes/recordatorios/vencidos
Header: alias: usuario123
```
**Query SQL:**
```sql
SELECT * FROM recordatorios_planes 
WHERE usuario = :usuario 
  AND activo = true 
  AND es_completado = false 
  AND es_vencido = true
ORDER BY fecha_hora DESC
```
**Respuesta**: Solo recordatorios con flag `esVencido = true` (fecha/hora pasó)

---

### 4️⃣ **Recordatorios Completados**
```http
GET /api/planes/recordatorios/completados
Header: alias: usuario123
```
**Query SQL:**
```sql
SELECT * FROM recordatorios_planes 
WHERE usuario = :usuario 
  AND activo = true 
  AND es_completado = true
ORDER BY fecha_completado DESC
```
**Respuesta**: Todos los recordatorios marcados como completados

---

## 🗂️ Queries en `RecordatorioPlanRepository`

```java
// 1. Pendientes del usuario (no completados, no vencidos)
@Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
       "AND r.esCompletado = false AND r.esVencido = false " +
       "ORDER BY r.fechaHora ASC")
List<RecordatorioPlan> findPendientesByUsuario(@Param("usuario") Usuario usuario);

// 2. Cercanos del usuario (esCercano = true)
@Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
       "AND r.esCompletado = false AND r.esCercano = true " +
       "ORDER BY r.fechaHora ASC")
List<RecordatorioPlan> findCercanosByUsuario(@Param("usuario") Usuario usuario);

// 3. Vencidos del usuario (esVencido = true)
@Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
       "AND r.esCompletado = false AND r.esVencido = true " +
       "ORDER BY r.fechaHora DESC")
List<RecordatorioPlan> findVencidosByUsuario(@Param("usuario") Usuario usuario);

// 4. Completados del usuario
@Query("SELECT r FROM RecordatorioPlan r WHERE r.usuario = :usuario AND r.activo = true " +
       "AND r.esCompletado = true " +
       "ORDER BY r.fechaCompletado DESC")
List<RecordatorioPlan> findCompletadosByUsuario(@Param("usuario") Usuario usuario);

// 5. Para el scheduler (todos NO completados)
@Query("SELECT r FROM RecordatorioPlan r WHERE r.esCompletado = false AND r.activo = true")
List<RecordatorioPlan> findRecordatoriosNoCompletados();
```

---

## 🔀 Diferencias con Recordatorios Generales

| Aspecto | Recordatorios Generales | Recordatorios de Planes |
|---------|------------------------|-------------------------|
| **Entidad** | `RecordatorioGeneral` | `RecordatorioPlan` |
| **Relación** | Usuario + Mascota (opcional) | Usuario + Plan (obligatorio) |
| **Repository** | `RecordatorioRepository` | `RecordatorioPlanRepository` |
| **Scheduler** | `RecordatorioScheduler` | `RecordatorioPlanScheduler` |
| **Controller** | `/api/recordatorios/*` | `/api/planes/recordatorios/*` |
| **Flag adicional** | `esPendiente` | No tiene (se infiere) |

---

## ✅ Flujo de Actualización Automática

```mermaid
graph TD
    A[Scheduler cada 10 min] --> B{Obtener NO completados}
    B --> C{Comparar fechaHora}
    C -->|< ahora| D[esVencido = true]
    C -->|< ahora+24h| E[esCercano = true]
    C -->|> ahora+24h| F[Normal sin flags]
    D --> G[Guardar cambios]
    E --> G
    F --> G
    G --> H[Log: X actualizados]
```

---

## 🧪 Ejemplo de Respuesta JSON

```json
{
  "idRecordatorioPlan": 1,
  "titulo": "Comprar comida premium",
  "descripcion": "Marca Royal Canin",
  "fechaHora": "2025-01-18T10:00:00Z",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "plan": {
    "idPlan": 5,
    "nombre": "Plan de Alimentación",
    "icono": "🍖",
    "mascota": {
      "idMascota": 3,
      "nombre": "Max",
      "especie": "PERRO",
      "foto": "https://..."
    }
  },
  "esCompletado": false,
  "esVencido": false,
  "esCercano": true,
  "fechaCreacion": "2025-01-10T08:00:00Z"
}
```

---

## 🎯 Resumen Final

✅ **4 endpoints nuevos** agregados en `PlanController`  
✅ **4 queries nuevas** en `RecordatorioPlanRepository`  
✅ **4 métodos** en `PlanService` (pendientes, cercanos, vencidos, completados)  
✅ **Scheduler independiente** (`RecordatorioPlanScheduler`) que actualiza cada 10 min  
✅ **Método auxiliar** `obtenerUsuarioPorAlias()` agregado en `PlanService`  

🔥 **Ahora los recordatorios de planes funcionan exactamente igual que los recordatorios generales** 🔥

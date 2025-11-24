# Sistema de Recordatorios Generales - Guía Completa

## 📋 Tabla de Contenidos
1. [Concepto General](#concepto-general)
2. [Sistema de Estados con Flags](#sistema-de-estados-con-flags)
3. [Modelo de Datos](#modelo-de-datos)
4. [API Endpoints](#api-endpoints)
5. [Ejemplos de Uso](#ejemplos-de-uso)
6. [Manejo de Errores](#manejo-de-errores)
7. [Flujos de Usuario](#flujos-de-usuario)
8. [Guía para Frontend](#guía-para-frontend)
9. [Sistema Automático (Scheduler)](#sistema-automático-scheduler)
10. [Repeticiones Automáticas](#repeticiones-automáticas)

---

## Concepto General

Los **Recordatorios Generales** son tareas o eventos que el usuario necesita recordar, **NO están ligados a una mascota específica**.

### Casos de Uso:
- 🛒 Comprar comida para mascotas
- 📅 Cita en la veterinaria
- 📄 Renovar documentos/seguros
- 💊 Recordar tomar medicamentos
- 🧹 Limpieza o mantenimiento general

---

## Sistema de Estados con Flags

### ⚠️ IMPORTANTE: Múltiples Estados Simultáneos

A diferencia de sistemas tradicionales con **un solo estado**, este sistema usa **4 flags booleanos** que pueden estar activos al mismo tiempo.

### Los 4 Flags:

#### 1. `esPendiente` 🟡
**Significado:** El recordatorio está pendiente de completarse.

**Se activa cuando:**
- Se crea el recordatorio con fecha futura
- La fecha aún no ha llegado

**Se desactiva cuando:**
- Se marca como completado
- La fecha ya pasó (se vuelve vencido)

```json
{
  "esPendiente": true
}
```

---

#### 2. `esCercano` 🟠
**Significado:** Faltan menos de 24 horas para la fecha/hora programada.

**Se activa cuando:**
- La fecha está dentro de las próximas 24 horas
- **IMPORTANTE:** Puede estar `true` al mismo tiempo que `esPendiente`

**Se desactiva cuando:**
- La fecha ya pasó
- Se marca como completado

```json
{
  "esPendiente": true,
  "esCercano": true  // ← AMBOS pueden ser true
}
```

**💡 Uso en Frontend:** Mostrar badge naranja "Próximos" o "Hoy"

---

#### 3. `esVencido` 🔴
**Significado:** La fecha/hora ya pasó y NO se ha completado.

**Se activa cuando:**
- La fecha/hora programada ya pasó
- El usuario NO lo ha marcado como completado

**Efecto colateral:**
- Cuando se activa, `esPendiente` y `esCercano` pasan a `false`

```json
{
  "esPendiente": false,
  "esCercano": false,
  "esVencido": true
}
```

**💡 Uso en Frontend:** Mostrar badge rojo "Atrasados" o "Vencidos"

---

#### 4. `esCompletado` ✅
**Significado:** El usuario marcó el recordatorio como hecho.

**Se activa cuando:**
- El usuario hace clic en "Completar"
- Endpoint: `PUT /api/recordatorios/{id}/completar`

**Efecto colateral:**
- Cuando se activa, todos los demás flags pasan a `false`
- Se registra la `fechaCompletado`
- **Si tiene repetición:** Se crea automáticamente el siguiente recordatorio

```json
{
  "esPendiente": false,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": true,
  "fechaCompletado": "2025-01-13T14:30:00"
}
```

---

### Tabla de Combinaciones Posibles

| Situación | `esPendiente` | `esCercano` | `esVencido` | `esCompletado` |
|-----------|---------------|-------------|-------------|----------------|
| Recién creado (faltan 5 días) | ✅ `true` | ❌ `false` | ❌ `false` | ❌ `false` |
| Faltan 12 horas | ✅ `true` | ✅ `true` | ❌ `false` | ❌ `false` |
| Ya pasó (no completado) | ❌ `false` | ❌ `false` | ✅ `true` | ❌ `false` |
| Usuario lo completó | ❌ `false` | ❌ `false` | ❌ `false` | ✅ `true` |

---

## Modelo de Datos

### Entidad: `RecordatorioGeneral`

**Tabla:** `recordatorios_generales`

#### Campos Obligatorios (Usuario debe enviar):

| Campo | Tipo | Descripción | Ejemplo |
|-------|------|-------------|---------|
| `titulo` | String (200) | Título del recordatorio | "Comprar comida" |
| `fechaHora` | LocalDateTime | Fecha y hora programada | "2025-01-15T10:00:00" |

#### Campos Opcionales (Usuario puede enviar):

| Campo | Tipo | Default | Descripción |
|-------|------|---------|-------------|
| `descripcion` | String (500) | null | Descripción detallada |
| `tipo` | Enum | `OTRO` | COMPRA, CITA, ADMINISTRATIVO, MEDICAMENTO, LIMPIEZA, OTRO |
| `repetir` | Enum | `NINGUNO` | NINGUNO, DIARIO, SEMANAL, MENSUAL, ANUAL |
| `notas` | String (500) | null | Notas adicionales |

#### Campos Automáticos (Backend maneja):

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `idRecordatorio` | Long | ID auto-generado |
| `esPendiente` | Boolean | Flag calculado automáticamente |
| `esCercano` | Boolean | Flag calculado automáticamente |
| `esVencido` | Boolean | Flag calculado automáticamente |
| `esCompletado` | Boolean | Se marca al completar |
| `notificacionEnviada` | Boolean | Para sistema de notificaciones |
| `fechaCompletado` | LocalDateTime | Timestamp al completar |
| `fechaCreacion` | LocalDateTime | Timestamp de creación |
| `activo` | Boolean | Soft delete (default: true) |

---

## ⚠️ IMPORTANTE: Manejo de Fechas y Timezones

### Cambio Técnico Reciente: LocalDateTime → Instant

El backend ahora usa **`Instant`** en lugar de `LocalDateTime` para almacenar fechas:

```java
// ✅ AHORA (correcto - usa Instant/UTC)
private Instant fechaHora;

// ❌ ANTES (incorrecto - causaba problemas de timezone)
private LocalDateTime fechaHora;
```

### ¿Por qué Instant?

- **Instant** siempre almacena en **UTC** (Universal Time Coordinated)
- Evita problemas de zonas horarias entre frontend y backend
- El frontend puede convertir a su zona horaria local

### Formato de Fechas en JSON

**Backend espera/devuelve fechas en formato ISO 8601 con UTC:**

```json
{
  "fechaHora": "2025-01-15T15:00:00Z"
}
```

Nota la **"Z"** al final = UTC (Zulu time)

---

### ⚠️ Problema Común: "Le Suma 6 Horas Automáticamente"

**Síntoma:**
```
Usuario selecciona: 15 de Enero, 10:00 AM
Backend guarda:      15 de Enero, 16:00 PM (¡6 horas más!)
```

**Causa:** 
El frontend envía la fecha en UTC, pero el usuario la ve en su zona horaria local (UTC-6).

**Solución en el Frontend:**

#### ❌ INCORRECTO (causa el problema de +6 horas)

```typescript
// Cuando el usuario selecciona fecha en el DateTimePicker
const fechaSeleccionada = new Date('2025-01-15T10:00:00');

// ❌ MAL - Envía en UTC, pero el usuario quiere hora local
await fetch('/api/recordatorios', {
  method: 'POST',
  body: JSON.stringify({
    titulo: "Comprar comida",
    fechaHora: fechaSeleccionada.toISOString()  
    // Resultado: "2025-01-15T16:00:00.000Z" (¡suma 6 horas!)
  })
});
```

#### ✅ CORRECTO (mantiene la hora que el usuario seleccionó)

**Opción 1: Usar biblioteca (RECOMENDADO)**

```typescript
import { format, parseISO } from 'date-fns';
import { zonedTimeToUtc, utcToZonedTime } from 'date-fns-tz';

// Al ENVIAR al backend (hora local → UTC)
const enviarRecordatorio = async (fechaLocal: Date) => {
  // Usuario seleccionó: 15 de Enero 10:00 AM (hora local Perú)
  const zonaHoraria = 'America/Lima'; // O detectar automáticamente
  
  // Convertir hora local a UTC manteniendo la misma hora visual
  const fechaUTC = zonedTimeToUtc(fechaLocal, zonaHoraria);
  
  await fetch('/api/recordatorios', {
    method: 'POST',
    body: JSON.stringify({
      titulo: "Comprar comida",
      fechaHora: fechaUTC.toISOString()
      // Resultado: "2025-01-15T15:00:00.000Z" (10 AM Perú = 3 PM UTC)
    })
  });
};

// Al RECIBIR del backend (UTC → hora local)
const mostrarRecordatorio = (recordatorio: any) => {
  const zonaHoraria = 'America/Lima';
  
  // Backend envía: "2025-01-15T15:00:00.000Z" (3 PM UTC)
  const fechaUTC = parseISO(recordatorio.fechaHora);
  
  // Convertir a hora local
  const fechaLocal = utcToZonedTime(fechaUTC, zonaHoraria);
  // Resultado: 15 de Enero 10:00 AM (hora local Perú)
  
  // Formatear para mostrar
  const fechaFormateada = format(fechaLocal, "d 'de' MMMM yyyy, h:mm a", {
    locale: es
  });
  // Muestra: "15 de enero 2025, 10:00 AM"
  
  return <Text>{fechaFormateada}</Text>;
};
```

**Opción 2: Manual (sin librerías)**

```typescript
// Al ENVIAR - Convertir hora local a UTC
const enviarRecordatorio = async (fechaLocal: Date) => {
  // Usuario seleccionó: 15 de Enero 10:00 AM (hora local)
  
  // Obtener componentes en hora local
  const año = fechaLocal.getFullYear();
  const mes = String(fechaLocal.getMonth() + 1).padStart(2, '0');
  const dia = String(fechaLocal.getDate()).padStart(2, '0');
  const hora = String(fechaLocal.getHours()).padStart(2, '0');
  const minuto = String(fechaLocal.getMinutes()).padStart(2, '0');
  
  // Construir string en formato ISO pero sin timezone
  const fechaString = `${año}-${mes}-${dia}T${hora}:${minuto}:00`;
  
  // Crear fecha asumiendo UTC (esto mantiene la hora visual)
  const fechaParaEnviar = new Date(fechaString + 'Z');
  
  await fetch('/api/recordatorios', {
    method: 'POST',
    body: JSON.stringify({
      titulo: "Comprar comida",
      fechaHora: fechaParaEnviar.toISOString()
    })
  });
};

// Al RECIBIR - Convertir UTC a hora local
const mostrarRecordatorio = (recordatorio: any) => {
  // Backend envía: "2025-01-15T15:00:00.000Z"
  const fechaUTC = new Date(recordatorio.fechaHora);
  
  // Formatear en hora local del usuario
  const opciones: Intl.DateTimeFormatOptions = {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
    timeZone: 'America/Lima' // Zona horaria del usuario
  };
  
  const fechaFormateada = fechaUTC.toLocaleString('es-ES', opciones);
  // Muestra: "15 de enero de 2025, 10:00 AM"
  
  return <Text>{fechaFormateada}</Text>;
};
```

---

### Código Completo para el Frontend

```typescript
// utils/dateUtils.ts
import { format, parseISO } from 'date-fns';
import { es } from 'date-fns/locale';
import { zonedTimeToUtc, utcToZonedTime } from 'date-fns-tz';

// Detectar zona horaria del dispositivo
const ZONA_HORARIA_LOCAL = Intl.DateTimeFormat().resolvedOptions().timeZone;

/**
 * Convierte fecha local del usuario a formato ISO UTC para enviar al backend
 * Mantiene la hora visual que el usuario seleccionó
 */
export const convertirAISO = (fechaLocal: Date): string => {
  const año = fechaLocal.getFullYear();
  const mes = String(fechaLocal.getMonth() + 1).padStart(2, '0');
  const dia = String(fechaLocal.getDate()).padStart(2, '0');
  const hora = String(fechaLocal.getHours()).padStart(2, '0');
  const minuto = String(fechaLocal.getMinutes()).padStart(2, '0');
  
  return `${año}-${mes}-${dia}T${hora}:${minuto}:00Z`;
};

/**
 * Formatea fecha UTC del backend para mostrar en hora local
 */
export const formatearFechaLocal = (fechaISO: string): string => {
  const fecha = parseISO(fechaISO);
  
  return format(fecha, "d 'de' MMMM yyyy, h:mm a", {
    locale: es
  });
};

/**
 * Calcula tiempo restante de forma amigable
 */
export const tiempoRestante = (fechaISO: string): string => {
  const ahora = new Date();
  const fecha = parseISO(fechaISO);
  const diff = fecha.getTime() - ahora.getTime();
  const horas = Math.floor(diff / (1000 * 60 * 60));
  const dias = Math.floor(horas / 24);
  
  if (diff < 0) {
    const horasPasadas = Math.abs(horas);
    if (horasPasadas < 24) {
      return `Hace ${horasPasadas} horas`;
    }
    return `Hace ${Math.abs(dias)} días`;
  }
  
  if (horas < 1) {
    const minutos = Math.floor(diff / (1000 * 60));
    return `En ${minutos} minutos`;
  }
  
  if (horas < 24) {
    return `En ${horas} horas`;
  }
  
  if (dias === 1) {
    return 'Mañana';
  }
  
  return `En ${dias} días`;
};
```

**Uso en componentes:**
```typescript
// CrearRecordatorio.tsx
import { convertirAISO } from './utils/dateUtils';

const CrearRecordatorio = () => {
  const [fechaHora, setFechaHora] = useState(new Date());
  
  const guardar = async () => {
    const response = await fetch('/api/recordatorios', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({
        titulo: titulo,
        fechaHora: convertirAISO(fechaHora)  // ✅ Convierte correctamente
      })
    });
    
    // ...
  };
  
  return (
    <DateTimePicker
      value={fechaHora}
      onChange={setFechaHora}
      mode="datetime"
    />
  );
};
```

```typescript
// RecordatorioCard.tsx
import { formatearFechaLocal, tiempoRestante } from './utils/dateUtils';

const RecordatorioCard = ({ recordatorio }) => {
  return (
    <View>
      <Text>{recordatorio.titulo}</Text>
      <Text>{formatearFechaLocal(recordatorio.fechaHora)}</Text>
      <Text style={{ color: 'gray' }}>
        {tiempoRestante(recordatorio.fechaHora)}
      </Text>
    </View>
  );
};
```

---

### Instalación de Dependencias (Opción 1 - Recomendado)

```bash
# React Native / Expo
npm install date-fns date-fns-tz

# O con yarn
yarn add date-fns date-fns-tz
```

---

### Tabla Comparativa: LocalDateTime vs Instant

| Aspecto | LocalDateTime (Antes ❌) | Instant (Ahora ✅) |
|---------|-------------------------|-------------------|
| Zona horaria | Sin información de timezone | Siempre UTC |
| Serialización JSON | "2025-01-15T10:00:00" | "2025-01-15T15:00:00Z" |
| Problema común | Confusión de zonas horarias | Requiere conversión explícita |
| Base de datos | DATETIME | DATETIME (pero conceptualmente UTC) |
| Frontend | Debe asumir timezone | Sabe que es UTC, convierte |

---

### Ejemplo Completo de Flujo

```
USUARIO (Perú, UTC-5):
├─ Selecciona: "15 de Enero 2025, 10:00 AM" (hora local)
│
FRONTEND:
├─ Convierte a UTC: "2025-01-15T15:00:00Z"
├─ Envía POST /api/recordatorios
│
BACKEND:
├─ Recibe: Instant("2025-01-15T15:00:00Z")
├─ Guarda en MySQL: DATETIME '2025-01-15 15:00:00' (como UTC)
├─ Responde: "2025-01-15T15:00:00Z"
│
FRONTEND:
├─ Recibe: "2025-01-15T15:00:00Z"
├─ Convierte a hora local (UTC-5)
└─ Muestra: "15 de enero 2025, 10:00 AM" ✅ (mismo que seleccionó)
```

---

### Errores Comunes y Soluciones

#### Error 1: "Me suma 6 horas"
**Causa:** No estás convirtiendo correctamente entre UTC y hora local
**Solución:** Usa `convertirAISO()` al enviar

#### Error 2: "La fecha se ve rara"
**Causa:** Mostrando fecha UTC directamente sin convertir
**Solución:** Usa `formatearFechaLocal()` al mostrar

#### Error 3: "Me resta horas"
**Causa:** Estás haciendo conversión doble (frontend + backend)
**Solución:** Solo convierte en el frontend, backend maneja UTC puro

---

### Resumen para el Frontend

**Al CREAR/EDITAR recordatorio:**
```typescript
// ✅ HACER
fechaHora: convertirAISO(fechaSeleccionada)

// ❌ NO HACER
fechaHora: fechaSeleccionada.toISOString()  // Suma/resta horas
```

**Al MOSTRAR recordatorio:**
```typescript
// ✅ HACER
<Text>{formatearFechaLocal(recordatorio.fechaHora)}</Text>

// ❌ NO HACER
<Text>{new Date(recordatorio.fechaHora).toLocaleString()}</Text>  // Hora incorrecta
```

---

## API Endpoints

**Base URL:** `http://localhost:8080/api/recordatorios`

**Autenticación:** Todos los endpoints requieren `Authorization: Bearer <token>`

### ⚠️ IMPORTANTE: Endpoints Recomendados para el Frontend

**✅ USA ESTOS (los 4 principales):**
```
GET /api/recordatorios/cercanos     → Para tab "Cercanos" 🟠
GET /api/recordatorios/pendientes   → Para tab "Pendientes" 🟡
GET /api/recordatorios/vencidos     → Para tab "Vencidos" 🔴
GET /api/recordatorios/completados  → Para tab "Completados" ✅
```

**❌ NO USES ESTE (innecesario y confuso):**
```
GET /api/recordatorios              → Devuelve TODOS mezclados (NO recomendado)
```

**¿Por qué NO usar `/api/recordatorios`?**
- Mezcla pendientes + cercanos + vencidos + completados
- Hace que tu UI se vea desordenada
- Duplica los cercanos (aparecen en "Todos" Y en "Cercanos")
- No tiene sentido si ya tienes tabs separados

---

### 1. Crear Recordatorio

**POST** `/api/recordatorios`

**Headers:**
```
Authorization: Bearer <token>
Content-Type: application/json
```

**Body Mínimo (solo obligatorios):**
```json
{
  "titulo": "Comprar comida para perros",
  "fechaHora": "2025-01-15T10:00:00"
}
```

**Body Completo (con opcionales):**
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

**Respuesta Exitosa (201 Created):**
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida para perros",
  "descripcion": "Comprar 2 bolsas de 15kg de Royal Canin",
  "fechaHora": "2025-01-15T10:00:00",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "esPendiente": true,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": false,
  "notificacionEnviada": false,
  "fechaCompletado": null,
  "notas": "Aprovechar descuento del 15%",
  "fechaCreacion": "2025-01-13T16:30:00"
}
```

---

### 2. ~~Obtener Todos los Recordatorios~~ (NO RECOMENDADO)

**GET** `/api/recordatorios`

**⚠️ NO USES ESTE ENDPOINT EN EL FRONTEND**

**Problema:** Devuelve TODOS los recordatorios mezclados (pendientes + cercanos + vencidos + completados), lo que causa confusión en la UI.

**Mejor alternativa:** Usa los 4 endpoints específicos según tu tab activo:
- `/api/recordatorios/cercanos`
- `/api/recordatorios/pendientes`
- `/api/recordatorios/vencidos`
- `/api/recordatorios/completados`

**Ejemplo de lo que NO hacer:**
```typescript
// ❌ MAL - Mezcla todo
const todos = await fetch('/api/recordatorios');
// Resultado: [cercano, pendiente, cercano, vencido, completado, pendiente...]
// Confuso y desordenado
```

**Ejemplo de lo que SÍ hacer:**
```typescript
// ✅ BIEN - Separados por categoría
const cercanos = await fetch('/api/recordatorios/cercanos');
const pendientes = await fetch('/api/recordatorios/pendientes');
const vencidos = await fetch('/api/recordatorios/vencidos');
const completados = await fetch('/api/recordatorios/completados');
```

---

### 3. Obtener Recordatorios Cercanos (USAR ESTE)

**GET** `/api/recordatorios/cercanos`

**Descripción:** Devuelve recordatorios donde `esCercano = true` Y `esCompletado = false`

**Uso:** Para el tab "Cercanos" 🟠

**Respuesta (200 OK):**
```json
[
  {
    "idRecordatorio": 1,
    "titulo": "Comprar comida",
    "esPendiente": true,
    "esCercano": true,
    "esVencido": false,
    "esCompletado": false,
    "fechaHora": "2025-01-14T10:00:00",
    ...
  }
]
```

---

### 4. Obtener Recordatorios Vencidos (USAR ESTE)

**GET** `/api/recordatorios/vencidos`

**Descripción:** Devuelve recordatorios donde `esVencido = true` Y `esCompletado = false`

**Uso:** Para el tab "Vencidos" 🔴

**Respuesta (200 OK):**
```json
[
  {
    "idRecordatorio": 3,
    "titulo": "Cita veterinario",
    "esPendiente": false,
    "esCercano": false,
    "esVencido": true,
    "esCompletado": false,
    "fechaHora": "2025-01-10T15:00:00",
    ...
  }
]
```

---

### 5. Obtener Recordatorios Pendientes (USAR ESTE)

**GET** `/api/recordatorios/pendientes`

**Descripción:** Devuelve recordatorios donde:
- `esPendiente = true`
- `esVencido = false`
- `esCompletado = false`

**⚠️ IMPORTANTE:** Los recordatorios CERCANOS **SÍ aparecen** en pendientes porque también están pendientes de completarse.

**Uso:** Para el tab "Pendientes" 🟡 - Muestra TODOS los recordatorios futuros (incluyendo los cercanos)

**Respuesta (200 OK):**
```json
[
  {
    "idRecordatorio": 1,
    "titulo": "Comprar comida",
    "esPendiente": true,
    "esCercano": true,
    "esVencido": false,
    "esCompletado": false,
    "fechaHora": "2025-01-14T10:00:00",
    ...
  },
  {
    "idRecordatorio": 2,
    "titulo": "Renovar seguro",
    "esPendiente": true,
    "esCercano": false,
    "esVencido": false,
    "esCompletado": false,
    "fechaHora": "2025-02-01T09:00:00",
    ...
  }
]
```

**💡 Nota:** Si un recordatorio es CERCANO, tendrá ambos flags activos: `esPendiente: true` Y `esCercano: true`

---

### 6. Obtener Recordatorios Completados (USAR ESTE)

**GET** `/api/recordatorios/completados`

**Descripción:** Devuelve recordatorios donde `esCompletado = true`

**Uso:** Para el tab "Completados" ✅

**Respuesta (200 OK):**
```json
[
  {
    "idRecordatorio": 5,
    "titulo": "Comprar juguetes",
    "esPendiente": false,
    "esCercano": false,
    "esVencido": false,
    "esCompletado": true,
    "fechaCompletado": "2025-01-12T14:00:00",
    ...
  }
]
```

---

### 7. Obtener Recordatorio por ID

**GET** `/api/recordatorios/{id}`

**Ejemplo:** `GET /api/recordatorios/1`

**Respuesta (200 OK):** Objeto completo del recordatorio

**Respuesta (404 Not Found):**
```json
{
  "error": "Recordatorio no encontrado",
  "status": 400
}
```

---

### 8. Actualizar Recordatorio

**PUT** `/api/recordatorios/{id}`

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

**⚠️ Restricción:** No se puede editar un recordatorio completado

**Error (400 Bad Request):**
```json
{
  "error": "No se puede editar un recordatorio completado",
  "status": 400
}
```

---

### 9. Marcar como Completado

**PUT** `/api/recordatorios/{id}/completar`

**Body:** Ninguno (vacío)

**Respuesta (200 OK):**
```json
{
  "idRecordatorio": 1,
  "titulo": "Comprar comida",
  "esPendiente": false,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": true,
  "fechaCompletado": "2025-01-13T17:00:00",
  "tieneRepeticionPendiente": true,
  "siguienteFecha": "2025-02-13T10:00:00",
  ...
}
```

**✨ IMPORTANTE - Nuevo Comportamiento:**

Al completar un recordatorio con repetición (`repetir != NINGUNO`):

1. ✅ Se marca como completado (ya NO hace nada más)
2. ✅ La respuesta incluye:
   - `tieneRepeticionPendiente: true` (indica que puede crear el siguiente)
   - `siguienteFecha`: La fecha calculada para el siguiente recordatorio

3. ⚠️ **El backend YA NO crea automáticamente el siguiente**
4. 🎯 **El frontend debe preguntar al usuario** si quiere crear el siguiente

**Flujo Recomendado en Frontend:**
```typescript
const completar = async (id: number) => {
  const response = await fetch(`/api/recordatorios/${id}/completar`, {
    method: 'PUT',
    headers: { 'Authorization': `Bearer ${token}` }
  });
  
  const completado = await response.json();
  
  // ✨ Si tiene repetición pendiente, preguntar al usuario
  if (completado.tieneRepeticionPendiente) {
    const fechaFormateada = formatearFecha(completado.siguienteFecha);
    
    Alert.alert(
      '✅ Recordatorio Completado',
      `Este recordatorio es ${completado.repetir}.\n\n¿Crear el siguiente para ${fechaFormateada}?`,
      [
        {
          text: 'No, gracias',
          style: 'cancel'
        },
        {
          text: 'Sí, crear',
          onPress: () => crearSiguiente(id)
        }
      ]
    );
  } else {
    Alert.alert('✅ Completado', 'Recordatorio marcado como completado');
  }
};
```

---

### 9.1. Crear Siguiente Recordatorio (Nuevo)

**POST** `/api/recordatorios/{id}/crear-siguiente`

**Descripción:** Crea el siguiente recordatorio basado en uno completado con repetición.

**Headers:**
```
Authorization: Bearer <token>
```

**Body:** Ninguno (vacío)

**Request:**
```http
POST /api/recordatorios/1/crear-siguiente
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Respuesta Exitosa (201 Created):**
```json
{
  "idRecordatorio": 8,
  "titulo": "Comprar comida",
  "descripcion": "Comprar 2 bolsas de 15kg",
  "fechaHora": "2025-02-13T10:00:00",
  "tipo": "COMPRA",
  "repetir": "MENSUAL",
  "esPendiente": true,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": false,
  ...
}
```

**Errores Posibles:**
```json
{
  "error": "El recordatorio debe estar completado para crear el siguiente",
  "status": 400
}
```

```json
{
  "error": "Este recordatorio no tiene repetición configurada",
  "status": 400
}
```

---

### 10. Eliminar Recordatorio (Soft Delete)

**DELETE** `/api/recordatorios/{id}`

**Descripción:** Marca el recordatorio como inactivo (soft delete). No se borra físicamente de la base de datos.

**Headers:**
```
Authorization: Bearer <token>
```

**Request:**
```http
DELETE /api/recordatorios/1
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Respuesta Exitosa (200 OK):**
```json
{
  "mensaje": "Recordatorio eliminado exitosamente"
}
```

**Errores Posibles:**
```json
{
  "error": "Recordatorio no encontrado",
  "status": 400
}
```

**⚠️ Nota Importante:** 
- Es un **soft delete**: El recordatorio se marca como `activo = false`
- **NO se borra físicamente** de la base de datos
- El recordatorio eliminado **NO aparecerá** en ninguna de las listas (cercanos, pendientes, vencidos, completados)
- El usuario **NO puede recuperar** un recordatorio eliminado (considera agregar un endpoint de "Papelera" en el futuro si es necesario)

**Cuándo usar DELETE:**
- Usuario creó recordatorio por error
- Usuario ya no necesita el recordatorio
- Usuario quiere limpiar su lista

**Alternativa:** Si solo quieres "terminar" con un recordatorio, usa `PUT /api/recordatorios/{id}/completar` en lugar de eliminarlo.

---

## Resumen de Todos los Endpoints

| Método | Endpoint | Descripción | Uso |
|--------|----------|-------------|-----|
| POST | `/api/recordatorios` | Crear recordatorio | Formulario "Nuevo recordatorio" |
| GET | `/api/recordatorios/cercanos` | Listar cercanos (< 24h) | Tab "Cercanos" 🟠 |
| GET | `/api/recordatorios/pendientes` | Listar pendientes (> 24h) | Tab "Pendientes" 🟡 |
| GET | `/api/recordatorios/vencidos` | Listar vencidos | Tab "Vencidos" 🔴 |
| GET | `/api/recordatorios/completados` | Listar completados | Tab "Completados" ✅ |
| GET | `/api/recordatorios/{id}` | Obtener uno por ID | Ver detalles / Editar |
| PUT | `/api/recordatorios/{id}` | Actualizar recordatorio | Formulario "Editar" |
| PUT | `/api/recordatorios/{id}/completar` | Marcar como completado | Botón "✓ Completar" |
| POST | `/api/recordatorios/{id}/crear-siguiente` | Crear siguiente (repetición) | Dialog de confirmación |
| DELETE | `/api/recordatorios/{id}` | Eliminar (soft delete) | Botón "🗑 Eliminar" |
| ~~GET~~ | ~~/api/recordatorios~~ | ~~Obtener todos~~ | ❌ NO USAR |

---

## Ejemplos de Uso

### Ejemplo 1: Crear Recordatorio Simple (sin repetición)

**Request:**
```http
POST /api/recordatorios
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "titulo": "Comprar juguetes",
  "fechaHora": "2025-01-20T15:00:00"
}
```

**Response:**
```json
{
  "idRecordatorio": 5,
  "titulo": "Comprar juguetes",
  "fechaHora": "2025-01-20T15:00:00",
  "tipo": "OTRO",
  "repetir": "NINGUNO",
  "esPendiente": true,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": false
}
```

---

### Ejemplo 2: Crear Recordatorio con Repetición

**Request:**
```http
POST /api/recordatorios
{
  "titulo": "Desparasitación mensual",
  "descripcion": "Dar pastilla antiparasitaria",
  "fechaHora": "2025-01-15T10:00:00",
  "tipo": "MEDICAMENTO",
  "repetir": "MENSUAL",
  "notas": "Comprar en farmacia"
}
```

**Response:**
```json
{
  "idRecordatorio": 6,
  "titulo": "Desparasitación mensual",
  "repetir": "MENSUAL",
  ...
}
```

**Flujo:**
1. Usuario completa el recordatorio el 15 de enero
2. **Automáticamente** se crea uno nuevo para el 15 de febrero
3. El original queda como `esCompletado: true`
4. El nuevo queda como `esPendiente: true`

---

### Ejemplo 3: Marcar como Completado

**Request:**
```http
PUT /api/recordatorios/6/completar
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "idRecordatorio": 6,
  "titulo": "Desparasitación mensual",
  "esPendiente": false,
  "esCercano": false,
  "esVencido": false,
  "esCompletado": true,
  "fechaCompletado": "2025-01-15T10:30:00",
  "tieneRepeticionPendiente": true,
  "siguienteFecha": "2025-02-15T10:00:00"
}
```

**Y en el backend se crea automáticamente:**
```json
{
  "idRecordatorio": 7,
  "titulo": "Desparasitación mensual",
  "fechaHora": "2025-02-15T10:00:00",
  "repetir": "MENSUAL",
  "esPendiente": true,
  "esCercano": false
}
```

---

### Ejemplo 4: Eliminar Recordatorio

**Request:**
```http
DELETE /api/recordatorios/5
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "mensaje": "Recordatorio eliminado exitosamente"
}
```

**Flujo:**
1. Usuario hace clic en botón "🗑 Eliminar"
2. Frontend muestra confirmación: "¿Eliminar este recordatorio?"
3. Si confirma, envía DELETE
4. Backend marca como `activo = false`
5. Frontend remueve de la lista actual
6. Muestra toast: "Recordatorio eliminado"

**⚠️ Confirmación Recomendada:**
```typescript
const eliminarRecordatorio = async (id: number, titulo: string) => {
  Alert.alert(
    'Eliminar Recordatorio',
    `¿Estás seguro de eliminar "${titulo}"?`,
    [
      {
        text: 'Cancelar',
        style: 'cancel'
      },
      {
        text: 'Eliminar',
        style: 'destructive',
        onPress: async () => {
          const response = await fetch(`/api/recordatorios/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${token}` }
          });
          
          if (response.ok) {
            Alert.alert('✓ Eliminado', 'Recordatorio eliminado');
            cargarRecordatorios(); // Recargar lista
          }
        }
      }
    ]
  );
};
```

---

## Manejo de Errores

### Formato de Errores de Validación

**Error (400 Bad Request):**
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

### Formato de Errores Genéricos

**Error (400 Bad Request):**
```json
{
  "error": "No se puede editar un recordatorio completado",
  "status": 400
}
```

### Posibles Errores

| Código | Error | Causa |
|--------|-------|-------|
| 400 | `El título es obligatorio` | Falta campo `titulo` |
| 400 | `La fecha y hora son obligatorias` | Falta campo `fechaHora` |
| 400 | `El título no puede exceder 200 caracteres` | Título muy largo |
| 400 | `No se puede editar un recordatorio completado` | Intentar editar uno completado |
| 404 | `Recordatorio no encontrado` | ID no existe o no pertenece al usuario |
| 401 | `Unauthorized` | Token inválido o expirado |

### Manejo en el Frontend

```typescript
try {
  const response = await fetch('/api/recordatorios', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    },
    body: JSON.stringify(recordatorioData)
  });

  if (!response.ok) {
    const error = await response.json();
    
    // Errores de validación por campo
    if (error.errores) {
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
  
} catch (error) {
  Alert.alert('Error de red', 'Verifica tu conexión');
}
```

---

## Flujos de Usuario

### Flujo 1: Crear Recordatorio

```
Usuario → Formulario
  ├─ Ingresa título*
  ├─ Ingresa fecha/hora*
  ├─ (Opcional) Ingresa descripción
  ├─ (Opcional) Selecciona tipo
  ├─ (Opcional) Selecciona repetición
  └─ Click "Guardar"

Frontend → Backend
  POST /api/recordatorios
  {
    "titulo": "...",
    "fechaHora": "..."
  }

Backend → Cálculo Automático
  ├─ Calcula flags según fecha
  ├─ Si faltan >24h → esPendiente: true
  ├─ Si faltan <24h → esPendiente: true, esCercano: true
  └─ Si ya pasó → esVencido: true

Backend → Response
  {
    "idRecordatorio": 1,
    "esPendiente": true,
    "esCercano": false,
    ...
  }

Frontend → Actualiza UI
  ├─ Agrega a lista "Pendientes"
  └─ Navega de vuelta a lista
```

---

### Flujo 2: Ver Recordatorios (Pantalla Principal)

```
Usuario → Abre "Recordatorios"

Frontend → Hace 3 llamadas
  ├─ GET /api/recordatorios/vencidos
  ├─ GET /api/recordatorios/cercanos
  └─ GET /api/recordatorios/pendientes

Frontend → Muestra UI
  ├─ 🔴 Vencidos (2) ← Badge rojo
  ├─ 🟠 Cercanos (1) ← Badge naranja
  └─ 🟡 Pendientes (5) ← Lista principal
```

---

### Flujo 3: Completar Recordatorio (ACTUALIZADO)

```
Usuario → Click "Completar" en recordatorio

Frontend → Backend
  PUT /api/recordatorios/{id}/completar

Backend → Procesa
  ├─ Marca esCompletado: true
  ├─ Registra fechaCompletado
  ├─ Resetea otros flags
  └─ Si tiene repetir != NINGUNO:
      └─ Calcula siguienteFecha
      └─ Agrega tieneRepeticionPendiente: true a la respuesta

Backend → Response
  {
    "esCompletado": true,
    "fechaCompletado": "2025-01-13T17:00:00",
    "tieneRepeticionPendiente": true,
    "siguienteFecha": "2025-02-13T10:00:00"
  }

Frontend → Verifica Response
  ├─ Si tieneRepeticionPendiente = false
  │   └─ Muestra: "✅ Completado"
  │
  └─ Si tieneRepeticionPendiente = true
      └─ Muestra Dialog:
          ┌─────────────────────────────────────┐
          │ ✅ Recordatorio Completado          │
          │                                     │
          │ Este recordatorio es MENSUAL        │
          │                                     │
          │ ¿Crear el siguiente para            │
          │ 13 de Febrero a las 10:00 AM?      │
          │                                     │
          │  [No, gracias]  [Sí, crear] ✓      │
          └─────────────────────────────────────┘

Usuario → Click "Sí, crear"

Frontend → Backend
  POST /api/recordatorios/{id}/crear-siguiente

Backend → Crea Nuevo Recordatorio
  {
    "idRecordatorio": 8,
    "titulo": "Comprar comida",
    "fechaHora": "2025-02-13T10:00:00",
    "repetir": "MENSUAL",
    "esPendiente": true,
    "esCercano": false
  }

Frontend → Actualiza UI
  ├─ Remueve completado de lista actual
  ├─ Agrega el nuevo a "Pendientes"
  └─ Muestra: "✅ Siguiente recordatorio creado"
```

---

## Guía para Frontend

### Estructura de Pantalla Recomendada (ACTUALIZADA)

```
📱 Recordatorios
│
├── Header con Badges
│   ├── 🔴 Vencidos (2)
│   └── 🟠 Cercanos (1)
│
└── Tabs
    ├── 🟠 Cercanos (1)        ← Solo los urgentes
    ├── 🟡 Pendientes (5)      ← Todos los futuros (incluyendo cercanos)
    ├── 🔴 Vencidos (2)        ← Los atrasados
    └── ✅ Completados         ← Historial
```

**Flujo del usuario:**
1. Ve badge "🟠 Cercanos (1)" → Sabe que tiene algo urgente
2. Entra a "Cercanos" → Ve solo el urgente
3. Si quiere ver todo → Va a "Pendientes" → Ve los 5 (incluyendo el cercano con badge 🟠)

---

### ❌ NO HAGAS ESTO (Confuso)

```typescript
// MAL - Cargar todos y filtrar localmente
const [todos, setTodos] = useState([]);

useEffect(() => {
  fetch('/api/recordatorios')
    .then(res => res.json())
    .then(setTodos);
}, []);

// Filtrar localmente
const cercanos = todos.filter(r => r.esCercano);    // ❌ Ineficiente
const pendientes = todos.filter(r => r.esPendiente && !r.esCercano); // ❌ Complicado
const vencidos = todos.filter(r => r.esVencido);    // ❌ Innecesario
```

**Problemas:**
- Carga datos innecesarios
- Filtrado manual propenso a errores
- UI desordenada si se muestra "todos"
- Duplicados (cercanos aparecen 2 veces)

---

### ✅ SÍ HAGAS ESTO (Correcto)

```typescript
// BIEN - Cargar cada lista por separado según el tab activo
const [cercanos, setCercanos] = useState([]);
const [pendientes, setPendientes] = useState([]);
const [vencidos, setVencidos] = useState([]);
const [completados, setCompletados] = useState([]);

// Solo cargar lo necesario según tab
useEffect(() => {
  cargarSegunTab(tabActivo);
}, [tabActivo]);

const cargarSegunTab = async (tab: string) => {
  const token = await obtenerToken();
  
  switch(tab) {
    case 'cercanos':
      const resCercanos = await fetch('/api/recordatorios/cercanos', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      setCercanos(await resCercanos.json());
      break;
      
    case 'pendientes':
      const resPendientes = await fetch('/api/recordatorios/pendientes', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      setPendientes(await resPendientes.json());
      break;
      
    case 'vencidos':
      const resVencidos = await fetch('/api/recordatorios/vencidos', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      setVencidos(await resVencidos.json());
      break;
      
    case 'completados':
      const resCompletados = await fetch('/api/recordatorios/completados', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      setCompletados(await resCompletados.json());
      break;
  }
};
  
const obtenerListaActual = () => {
  switch(tabActivo) {
    case 'cercanos': return cercanos;
    case 'pendientes': return pendientes;
    case 'vencidos': return vencidos;
    case 'completados': return completados;
  }
};
  
return (
  <View>
    {/* Header con badges */}
    <View style={styles.header}>
      <Badge color="red" visible={vencidosCount > 0}>
        🔴 Vencidos ({vencidosCount})
      </Badge>
      <Badge color="orange" visible={cercanosCount > 0}>
        🟠 Cercanos ({cercanosCount})
      </Badge>
    </View>
    
    {/* Tabs */}
    <Tabs>
      <Tab 
        active={tabActivo === 'cercanos'}
        onPress={() => setTabActivo('cercanos')}
        badge={cercanosCount}
      >
        🟠 Cercanos
      </Tab>
      <Tab 
        active={tabActivo === 'pendientes'}
        onPress={() => setTabActivo('pendientes')}
      >
        🟡 Pendientes
      </Tab>
      <Tab 
        active={tabActivo === 'vencidos'}
        onPress={() => setTabActivo('vencidos')}
        badge={vencidosCount}
      >
        🔴 Vencidos
      </Tab>
      <Tab 
        active={tabActivo === 'completados'}
        onPress={() => setTabActivo('completados')}
      >
        ✅ Completados
      </Tab>
    </Tabs>
    
    {/* Lista del tab activo */}
    <FlatList
      data={obtenerListaActual()}
      keyExtractor={(item) => item.idRecordatorio.toString()}
      renderItem={({ item }) => <RecordatorioCard recordatorio={item} />}
      ListEmptyComponent={() => (
        <EmptyState>
          {tabActivo === 'cercanos' && 'No tienes recordatorios próximos'}
          {tabActivo === 'pendientes' && 'No tienes recordatorios pendientes'}
          {tabActivo === 'vencidos' && 'No tienes recordatorios vencidos'}
          {tabActivo === 'completados' && 'No has completado ningún recordatorio'}
        </EmptyState>
      )}
    />
    
    {/* Botón flotante para crear */}
    <FAB onPress={() => navigation.navigate('CrearRecordatorio')} />
  </View>
);
```

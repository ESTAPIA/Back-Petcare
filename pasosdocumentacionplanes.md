📋 API PLANES - DOCUMENTACIÓN COMPLETA
Fecha: 16/11/2025
Versión: 1.0
Base URL: http://tu-servidor:8080/api

📑 TABLA DE CONTENIDOS
Autenticación

Estructura de Datos

Endpoints de Planes

Endpoints de Recordatorios de Plan

Códigos de Estado HTTP

Ejemplos de Uso Frontend

Manejo de Errores

🔐 AUTENTICACIÓN
Todos los endpoints requieren el header de autenticación:

text
alias: nombreusuario
Ejemplo:

typescript
const config = {
  headers: {
    'alias': userInfo.alias,
    'Content-Type': 'application/json'
  }
};
📦 ESTRUCTURA DE DATOS
PlanRequest (Para crear/editar)
typescript
interface PlanRequest {
  nombre: string;          // Requerido, máx 100 chars
  descripcion?: string;    // Opcional
  icono: string;          // Emoji o identificador
  idMascota: number;      // Requerido, ID de la mascota
}
Ejemplo:

json
{
  "nombre": "Plan Vacunación 2025",
  "descripcion": "Vacunas anuales de Max",
  "icono": "💉",
  "idMascota": 3
}
PlanResponse (Respuesta del servidor)
typescript
interface PlanResponse {
  idPlan: number;
  nombre: string;
  descripcion: string;
  icono: string;
  
  // Datos de la mascota
  mascota: {
    idMascota: number;
    nombre: string;
    especie: string;
    foto: string;
  };
  
  // Estadísticas calculadas
  totalRecordatorios: number;
  completados: number;
  pendientes: number;
  porcentajeProgreso: number;  // 0-100
  
  // Próximo recordatorio (puede ser null)
  proximoRecordatorio?: {
    idRecordatorioPlan: number;
    titulo: string;
    fechaHora: string;        // ISO 8601
    tipo: string;
    esCompletado: boolean;
    esCercano: boolean;
    esVencido: boolean;
  };
  
  // Metadata
  activo: boolean;
  fechaCreacion: string;      // ISO 8601
  fechaActualizacion?: string; // ISO 8601
}
RecordatorioPlanRequest (Para crear/editar)
typescript
interface RecordatorioPlanRequest {
  titulo: string;           // Requerido, máx 200 chars
  descripcion?: string;     // Opcional
  fechaHora: string;        // Requerido, ISO 8601
  tipo: TipoRecordatorio;   // Requerido
  repetir: Repeticion;      // Requerido
  notas?: string;           // Opcional
  idPlan: number;           // Requerido
}

type TipoRecordatorio = 
  | 'COMPRA' 
  | 'CITA' 
  | 'ADMINISTRATIVO' 
  | 'MEDICAMENTO' 
  | 'LIMPIEZA' 
  | 'OTRO';

type Repeticion = 
  | 'NINGUNO' 
  | 'DIARIO' 
  | 'SEMANAL' 
  | 'MENSUAL' 
  | 'ANUAL';
Ejemplo:

json
{
  "titulo": "Vacuna Triple",
  "descripcion": "Segunda dosis",
  "fechaHora": "2025-12-15T15:00:00.000Z",
  "tipo": "MEDICAMENTO",
  "repetir": "ANUAL",
  "notas": "Recordar llevar cartilla",
  "idPlan": 5
}
RecordatorioPlanResponse (Respuesta del servidor)
typescript
interface RecordatorioPlanResponse {
  idRecordatorioPlan: number;
  titulo: string;
  descripcion: string;
  fechaHora: string;        // ISO 8601
  tipo: string;
  repetir: string;
  notas: string;
  
  // Datos del plan
  plan: {
    idPlan: number;
    nombre: string;
    icono: string;
    mascota: {
      idMascota: number;
      nombre: string;
      especie: string;
      foto: string;
    };
  };
  
  // Estados
  activo: boolean;
  esCompletado: boolean;
  fechaCompletado?: string; // ISO 8601
  esVencido: boolean;
  esCercano: boolean;
  
  // Metadata
  fechaCreacion: string;    // ISO 8601
  fechaActualizacion?: string; // ISO 8601
}
🎯 ENDPOINTS DE PLANES
1. Listar todos los planes del usuario
text
GET /api/planes
Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK):

json
[
  {
    "idPlan": 1,
    "nombre": "Plan Vacunación Max",
    "descripcion": "Vacunas 2025",
    "icono": "💉",
    "mascota": {
      "idMascota": 3,
      "nombre": "Max",
      "especie": "Perro",
      "foto": "https://..."
    },
    "totalRecordatorios": 5,
    "completados": 2,
    "pendientes": 3,
    "porcentajeProgreso": 40,
    "proximoRecordatorio": {
      "idRecordatorioPlan": 10,
      "titulo": "Vacuna Triple",
      "fechaHora": "2025-12-15T15:00:00.000Z",
      "tipo": "MEDICAMENTO",
      "esCompletado": false,
      "esCercano": true,
      "esVencido": false
    },
    "activo": true,
    "fechaCreacion": "2025-11-10T10:00:00.000Z"
  }
]
2. Obtener planes de una mascota específica
text
GET /api/planes/mascota/{idMascota}
Parámetros:

idMascota (path) - ID de la mascota

Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK): (Misma estructura que endpoint anterior)

3. Obtener un plan por ID
text
GET /api/planes/{idPlan}
Parámetros:

idPlan (path) - ID del plan

Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK): (Objeto PlanResponse)

Errores:

400 Bad Request - Plan no encontrado

401 Unauthorized - Usuario no autenticado

4. Crear un nuevo plan
text
POST /api/planes
Headers:

text
alias: nombreusuario
Content-Type: application/json
Body:

json
{
  "nombre": "Plan Vacunación 2025",
  "descripcion": "Vacunas anuales de Max",
  "icono": "💉",
  "idMascota": 3
}
Respuesta exitosa (201 Created): (Objeto PlanResponse)

Errores:

400 Bad Request - Datos inválidos o plan duplicado

404 Not Found - Mascota no encontrada

5. Actualizar un plan existente
text
PUT /api/planes/{idPlan}
Parámetros:

idPlan (path) - ID del plan

Headers:

text
alias: nombreusuario
Content-Type: application/json
Body: (Igual que crear plan)

Respuesta exitosa (200 OK): (Objeto PlanResponse)

6. Eliminar un plan (soft delete)
text
DELETE /api/planes/{idPlan}
Parámetros:

idPlan (path) - ID del plan

Headers:

text
alias: nombreusuario
Respuesta exitosa (204 No Content): (Sin contenido)

Nota: Esto también desactiva todos los recordatorios del plan.

7. Buscar planes por nombre
text
GET /api/planes/buscar?query=vacuna
Parámetros:

query (query string) - Texto a buscar

Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK): (Array de PlanResponse)

📅 ENDPOINTS DE RECORDATORIOS DE PLAN
8. Obtener todos los recordatorios de un plan
text
GET /api/planes/{idPlan}/recordatorios
Parámetros:

idPlan (path) - ID del plan

Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK):

json
[
  {
    "idRecordatorioPlan": 10,
    "titulo": "Vacuna Triple",
    "descripcion": "Segunda dosis",
    "fechaHora": "2025-12-15T15:00:00.000Z",
    "tipo": "MEDICAMENTO",
    "repetir": "ANUAL",
    "notas": "Recordar cartilla",
    "plan": {
      "idPlan": 1,
      "nombre": "Plan Vacunación",
      "icono": "💉",
      "mascota": {
        "idMascota": 3,
        "nombre": "Max",
        "especie": "Perro",
        "foto": "https://..."
      }
    },
    "activo": true,
    "esCompletado": false,
    "esVencido": false,
    "esCercano": true,
    "fechaCreacion": "2025-11-10T10:00:00.000Z"
  }
]
9. Crear un recordatorio dentro de un plan
text
POST /api/planes/recordatorios
Headers:

text
alias: nombreusuario
Content-Type: application/json
Body:

json
{
  "titulo": "Vacuna Triple",
  "descripcion": "Segunda dosis",
  "fechaHora": "2025-12-15T15:00:00.000Z",
  "tipo": "MEDICAMENTO",
  "repetir": "ANUAL",
  "notas": "Recordar llevar cartilla",
  "idPlan": 1
}
Respuesta exitosa (201 Created): (Objeto RecordatorioPlanResponse)

10. Actualizar un recordatorio de plan
text
PUT /api/planes/recordatorios/{idRecordatorioPlan}
Parámetros:

idRecordatorioPlan (path) - ID del recordatorio

Headers:

text
alias: nombreusuario
Content-Type: application/json
Body: (Igual que crear recordatorio)

Respuesta exitosa (200 OK): (Objeto RecordatorioPlanResponse)

11. Eliminar un recordatorio de plan
text
DELETE /api/planes/recordatorios/{idRecordatorioPlan}
Parámetros:

idRecordatorioPlan (path) - ID del recordatorio

Headers:

text
alias: nombreusuario
Respuesta exitosa (204 No Content): (Sin contenido)

12. Completar un recordatorio de plan
text
PUT /api/planes/recordatorios/{idRecordatorioPlan}/completar
Parámetros:

idRecordatorioPlan (path) - ID del recordatorio

Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK): (Objeto RecordatorioPlanResponse con esCompletado: true)

13. Obtener recordatorios cercanos (próximas 24 horas)
text
GET /api/planes/recordatorios/cercanos
Headers:

text
alias: nombreusuario
Respuesta exitosa (200 OK): (Array de RecordatorioPlanResponse)

Uso: Para mostrar notificaciones o sección "Próximos recordatorios"

🚦 CÓDIGOS DE ESTADO HTTP
Código	Significado	Cuándo se usa
200 OK	Éxito	GET, PUT exitosos
201 Created	Creado	POST exitoso
204 No Content	Sin contenido	DELETE exitoso
400 Bad Request	Solicitud inválida	Datos incorrectos, validación fallida
401 Unauthorized	No autenticado	Header alias faltante o inválido
404 Not Found	No encontrado	Recurso no existe
500 Internal Server Error	Error del servidor	Error inesperado
💻 EJEMPLOS DE USO FRONTEND (TypeScript/React Native)
Servicio planService.ts
typescript
// services/planService.ts
import { API_BASE_URL } from './api.config';

export interface PlanRequest {
  nombre: string;
  descripcion?: string;
  icono: string;
  idMascota: number;
}

export interface RecordatorioPlanRequest {
  titulo: string;
  descripcion?: string;
  fechaHora: string;
  tipo: string;
  repetir: string;
  notas?: string;
  idPlan: number;
}

class PlanService {
  // ==================== PLANES ====================
  
  async getPlanes(token: string) {
    const response = await fetch(`${API_BASE_URL}/planes`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.mensaje || 'Error al obtener planes');
    }

    return await response.json();
  }

  async getPlanesPorMascota(token: string, idMascota: number) {
    const response = await fetch(`${API_BASE_URL}/planes/mascota/${idMascota}`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Error al obtener planes de la mascota');
    }

    return await response.json();
  }

  async getPlanById(token: string, idPlan: number) {
    const response = await fetch(`${API_BASE_URL}/planes/${idPlan}`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Plan no encontrado');
    }

    return await response.json();
  }

  async createPlan(token: string, plan: PlanRequest) {
    const response = await fetch(`${API_BASE_URL}/planes`, {
      method: 'POST',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(plan),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.mensaje || 'Error al crear plan');
    }

    return await response.json();
  }

  async updatePlan(token: string, idPlan: number, plan: PlanRequest) {
    const response = await fetch(`${API_BASE_URL}/planes/${idPlan}`, {
      method: 'PUT',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(plan),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.mensaje || 'Error al actualizar plan');
    }

    return await response.json();
  }

  async deletePlan(token: string, idPlan: number) {
    const response = await fetch(`${API_BASE_URL}/planes/${idPlan}`, {
      method: 'DELETE',
      headers: {
        'alias': token,
      },
    });

    if (!response.ok) {
      throw new Error('Error al eliminar plan');
    }
  }

  async buscarPlanes(token: string, query: string) {
    const response = await fetch(`${API_BASE_URL}/planes/buscar?query=${encodeURIComponent(query)}`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Error al buscar planes');
    }

    return await response.json();
  }

  // ==================== RECORDATORIOS DE PLAN ====================

  async getRecordatoriosPorPlan(token: string, idPlan: number) {
    const response = await fetch(`${API_BASE_URL}/planes/${idPlan}/recordatorios`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Error al obtener recordatorios del plan');
    }

    return await response.json();
  }

  async createRecordatorioPlan(token: string, recordatorio: RecordatorioPlanRequest) {
    const response = await fetch(`${API_BASE_URL}/planes/recordatorios`, {
      method: 'POST',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(recordatorio),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.mensaje || 'Error al crear recordatorio');
    }

    return await response.json();
  }

  async updateRecordatorioPlan(token: string, idRecordatorioPlan: number, recordatorio: RecordatorioPlanRequest) {
    const response = await fetch(`${API_BASE_URL}/planes/recordatorios/${idRecordatorioPlan}`, {
      method: 'PUT',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(recordatorio),
    });

    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.mensaje || 'Error al actualizar recordatorio');
    }

    return await response.json();
  }

  async deleteRecordatorioPlan(token: string, idRecordatorioPlan: number) {
    const response = await fetch(`${API_BASE_URL}/planes/recordatorios/${idRecordatorioPlan}`, {
      method: 'DELETE',
      headers: {
        'alias': token,
      },
    });

    if (!response.ok) {
      throw new Error('Error al eliminar recordatorio');
    }
  }

  async completarRecordatorioPlan(token: string, idRecordatorioPlan: number) {
    const response = await fetch(`${API_BASE_URL}/planes/recordatorios/${idRecordatorioPlan}/completar`, {
      method: 'PUT',
      headers: {
        'alias': token,
      },
    });

    if (!response.ok) {
      throw new Error('Error al completar recordatorio');
    }

    return await response.json();
  }

  async getRecordatoriosCercanos(token: string) {
    const response = await fetch(`${API_BASE_URL}/planes/recordatorios/cercanos`, {
      method: 'GET',
      headers: {
        'alias': token,
        'Content-Type': 'application/json',
      },
    });

    if (!response.ok) {
      throw new Error('Error al obtener recordatorios cercanos');
    }

    return await response.json();
  }
}

export default new PlanService();
Ejemplo de uso en un componente React Native
typescript
// screens/PlansScreen.tsx
import React, { useEffect, useState } from 'react';
import { View, FlatList, ActivityIndicator } from 'react-native';
import planService from '../services/planService';
import Toast from 'react-native-toast-message';

const PlansScreen = () => {
  const [planes, setPlanes] = useState([]);
  const [loading, setLoading] = useState(true);
  const { userInfo } = useAuth();

  useEffect(() => {
    loadPlanes();
  }, []);

  const loadPlanes = async () => {
    if (!userInfo?.alias) return;
    
    try {
      const data = await planService.getPlanes(userInfo.alias);
      setPlanes(data);
    } catch (error: any) {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message,
        position: 'top',
      });
    } finally {
      setLoading(false);
    }
  };

  const handleCrearPlan = async (plan: PlanRequest) => {
    if (!userInfo?.alias) return;
    
    try {
      await planService.createPlan(userInfo.alias, plan);
      Toast.show({
        type: 'success',
        text1: '✅ Plan creado',
        position: 'top',
      });
      loadPlanes();
    } catch (error: any) {
      Toast.show({
        type: 'error',
        text1: 'Error',
        text2: error.message,
        position: 'top',
      });
    }
  };

  if (loading) {
    return <ActivityIndicator size="large" />;
  }

  return (
    <View>
      <FlatList
        data={planes}
        keyExtractor={(item) => item.idPlan.toString()}
        renderItem={({ item }) => (
          <PlanCard plan={item} onPress={() => navigation.navigate('PlanDetalle', { idPlan: item.idPlan })} />
        )}
      />
    </View>
  );
};
⚠️ MANEJO DE ERRORES
Formato de error del servidor
json
{
  "mensaje": "Descripción del error"
}
Ejemplos de errores comunes
Error	Causa	Solución
"Usuario no encontrado"	Header alias incorrecto	Verificar autenticación
"Mascota no encontrada"	idMascota inválido	Verificar que la mascota existe y pertenece al usuario
"Plan no encontrado"	idPlan inválido	Verificar que el plan existe y pertenece al usuario
"Ya existe un plan con ese nombre para esta mascota"	Nombre duplicado	Cambiar el nombre del plan
"Recordatorio no encontrado"	idRecordatorioPlan inválido	Verificar que el recordatorio existe
🔄 FLUJO COMPLETO: CREAR PLAN CON RECORDATORIOS
Crear el plan:

typescript
const plan = await planService.createPlan(token, {
  nombre: "Plan Vacunación 2025",
  descripcion: "Vacunas anuales",
  icono: "💉",
  idMascota: 3
});
// plan.idPlan = 5
Agregar recordatorios al plan:

typescript
await planService.createRecordatorioPlan(token, {
  titulo: "Vacuna Triple",
  fechaHora: "2025-12-15T15:00:00.000Z",
  tipo: "MEDICAMENTO",
  repetir: "ANUAL",
  idPlan: plan.idPlan  // 5
});

await planService.createRecordatorioPlan(token, {
  titulo: "Vacuna Rabia",
  fechaHora: "2026-01-20T10:00:00.000Z",
  tipo: "MEDICAMENTO",
  repetir: "ANUAL",
  idPlan: plan.idPlan
});
Ver progreso del plan:

typescript
const planActualizado = await planService.getPlanById(token, plan.idPlan);
console.log(planActualizado.porcentajeProgreso); // 0 (ninguno completado)
console.log(planActualizado.totalRecordatorios); // 2
Completar un recordatorio:

typescript
await planService.completarRecordatorioPlan(token, idRecordatorioPlan);

// Recargar para ver nuevo progreso
const planActualizado = await planService.getPlanById(token, plan.idPlan);
console.log(planActualizado.porcentajeProgreso); // 50 (1 de 2)
📊 CONSIDERACIONES DE BASE DE DATOS
Migraciones SQL necesarias
sql
-- Crear tabla planes
CREATE TABLE planes (
    id_plan BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    icono VARCHAR(10),
    id_mascota BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    FOREIGN KEY (id_mascota) REFERENCES mascotas(id_mascota),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    INDEX idx_usuario (id_usuario),
    INDEX idx_mascota (id_mascota),
    INDEX idx_activo (activo)
);

-- Crear tabla recordatorios_planes
CREATE TABLE recordatorios_planes (
    id_recordatorio_plan BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT,
    fecha_hora TIMESTAMP NOT NULL,
    tipo VARCHAR(50) NOT NULL DEFAULT 'OTRO',
    repetir VARCHAR(50) NOT NULL DEFAULT 'NINGUNO',
    notas TEXT,
    id_plan BIGINT NOT NULL,
    id_usuario BIGINT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    es_completado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_completado TIMESTAMP,
    es_vencido BOOLEAN NOT NULL DEFAULT FALSE,
    es_cercano BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    FOREIGN KEY (id_plan) REFERENCES planes(id_plan) ON DELETE CASCADE,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    INDEX idx_plan (id_plan),
    INDEX idx_usuario (id_usuario),
    INDEX idx_fecha_hora (fecha_hora),
    INDEX idx_estado (es_completado, es_vencido, es_cercano)
);
✅ CHECKLIST DE IMPLEMENTACIÓN FRONTEND
 Crear planService.ts con todos los métodos

 Crear tipos TypeScript (PlanRequest, PlanResponse, etc.)

 Implementar PlansListScreen.tsx

 Implementar PlanDetalleScreen.tsx

 Implementar PlanFormModal.tsx

 Implementar RecordatorioPlanFormModal.tsx

 Agregar manejo de errores con Toast

 Agregar loading states

 Implementar búsqueda de planes

 Implementar filtros por mascota

 Mostrar progreso visual (barra de progreso)

 Mostrar recordatorios cercanos en home

 Integrar notificaciones (Notifee) para recordatorios

🎯 PRÓXIMOS PASOS
Probar todos los endpoints con Postman o Thunder Client

Crear el servicio frontend (planService.ts)

Implementar las pantallas de UI

Agregar notificaciones para recordatorios cercanos

Testing con diferentes escenarios

Fin de la documentación
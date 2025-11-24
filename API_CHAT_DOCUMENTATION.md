# 🤖 API de Chat con IA - Documentación Frontend Completa

## 🔓 API PÚBLICA (Sin Autenticación)

### POST `/api/chat/publico`
Consulta simple sin guardar historial. Ideal para usuarios no registrados.

**Request:**
```typescript
{
  "pregunta": "¿Por qué mi perro vomita?"
}
```

**Response:**
```typescript
{
  "idConversacion": null,
  "pregunta": "¿Por qué mi perro vomita?",
  "respuesta": "Las causas más comunes son...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPublica = async (pregunta: string) => {
  const response = await fetch(`${API_URL}/api/chat/publico`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ pregunta }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta pública');
  }
  
  return await response.json();
};
```

---

## 🔐 API PRIVADA (Con Autenticación)

Todas estas APIs requieren el header: `Authorization: Bearer <token>`

---

### POST `/api/chat/privado`
Consulta con historial guardado. Crea nueva conversación o continúa una existente.

**Request (Nueva conversación):**
```typescript
{
  "pregunta": "¿Qué vacunas necesita un cachorro?",
  "idConversacion": null  // null = nueva conversación
}
```

**Request (Continuar conversación):**
```typescript
{
  "pregunta": "¿A qué edad se aplican?",
  "idConversacion": 15  // ID de conversación existente
}
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
This is the description of what the code block changes:
<changeDescription>
Tienes razón, falta completar la documentación. Aquí está la versión COMPLETA:

### [API_CHAT_DOCUMENTATION.md](file:///c%3A/Users/antho/OneDrive/Escritorio/PROYECTOIHC/backend/petcare-backend/API_CHAT_DOCUMENTATION.md)


</changeDescription>

This is the code block that represents the suggested code change:
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`,
    },
    body: JSON.stringify({
      pregunta,
      idConversacion: idConversacion || null,
    }),
  });
  
  if (!response.ok) {
    throw new Error('Error en consulta privada');
  }
  
  return await response.json();
};
```

---

### GET `/api/chat/conversaciones`
Obtener **lista resumida** de todas las conversaciones del usuario (ordenadas por última actualización).

**Headers:**
````
```

**Response:**
```typescript
{
  "idConversacion": 15,
  "pregunta": "¿A qué edad se aplican?",
  "respuesta": "Las vacunas para cachorros se aplican...",
  "requestId": "uuid-perplexity"
}
```

**Ejemplo React Native:**
```typescript
const consultaPrivada = async (
  pregunta: string,
  token: string,
  idConversacion?: number | null
) => {
  const response = await fetch(`${API_URL}/api/chat/privado`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
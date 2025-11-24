# 🔐 API de Recuperación de Contraseña - Guía Postman

## 📋 Pre-requisitos

1. ✅ Backend corriendo en `http://localhost:8080`
2. ✅ Gmail configurado en `application.properties`:
   ```properties
   spring.mail.username=tu-email@gmail.com
   spring.mail.password=tu-app-password-de-16-digitos
   ```
3. ✅ Usuario registrado con email real para probar

---

## 🧪 Pruebas en Postman

### Test 1: Solicitar Código de Recuperación

**Endpoint:** `POST http://localhost:8080/api/auth/recuperacion/solicitar-codigo`

**Headers:**
````
userPrompt
Provide the fully rewritten file, incorporating the suggested code change. You must produce the complete file.
userPrompt
```

**Body:**
```json
{
  "email": "usuario@ejemplo.com"
}
```

### Test 2: Validar Código de Recuperación

**Endpoint:** `POST http://localhost:8080/api/auth/recuperacion/validar-codigo`

**Headers:**
````
userPrompt
Provide the fully rewritten file, incorporating the suggested code change. You must produce the complete file.
userPrompt
```

**Body:**
```json
{
  "email": "usuario@ejemplo.com",
  "codigo": "123456"
}
```

### Test 3: Cambiar Contraseña

**Endpoint:** `POST http://localhost:8080/api/auth/recuperacion/cambiar-contraseña`

**Headers:**
````
userPrompt
Provide the fully rewritten file, incorporating the suggested code change. You must produce the complete file.
userPrompt
```

**Body:**
```json
{
  "email": "usuario@ejemplo.com",
  "contraseña": "nueva-contraseña"
}
```


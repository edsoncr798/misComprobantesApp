# Configuración de Firebase para Mis Comprobantes

## Pasos para configurar Firebase

### 1. Crear proyecto en Firebase Console
1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Crea un nuevo proyecto o selecciona uno existente
3. Agrega una aplicación Android al proyecto
4. Usa el package name: `com.sales.miscomprobantes`

### 2. Descargar google-services.json
1. Descarga el archivo `google-services.json` desde Firebase Console
2. Reemplaza el archivo `/app/google-services.json` con tu archivo real
3. **IMPORTANTE**: El archivo actual es solo un ejemplo y debe ser reemplazado

### 3. Configurar Firestore Database
1. En Firebase Console, ve a "Firestore Database"
2. Crea una base de datos en modo "Producción" o "Prueba"
3. Configura las reglas de seguridad (ver abajo)

### 4. Estructura de la Collection 'userRecibo'

La aplicación creará automáticamente la collection `userRecibo` con la siguiente estructura:

```javascript
{
  "dni": "12345678",           // DNI del usuario
  "codigo": "ABC123",          // Código de empleado
  "nombre": "Juan Pérez",      // Nombre completo
  "hashedPassword": "$2a$10...", // Contraseña hasheada con BCrypt
  "createdAt": 1640995200000,   // Timestamp de creación
  "lastLogin": 1640995200000    // Timestamp del último login
}
```

### 5. Reglas de Seguridad de Firestore

Configura las siguientes reglas en Firestore:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Permitir lectura y escritura en la collection userRecibo
    match /userRecibo/{document} {
      allow read, write: if true; // Cambiar por reglas más restrictivas en producción
    }
  }
}
```

**NOTA**: Las reglas anteriores son permisivas para desarrollo. En producción, implementa reglas más restrictivas.

### 6. Flujo de Autenticación Implementado

#### Primer acceso (usuario nuevo):
1. Usuario ingresa DNI + Código
2. Se valida con el servidor existente
3. Si es válido, se crea el usuario en Firestore
4. Se solicita crear contraseña
5. Se guarda la contraseña hasheada en Firestore

#### Accesos posteriores:
1. Usuario ingresa DNI + Código
2. Se verifica si existe en Firestore
3. Si existe, solo se solicita la contraseña
4. Se autentica localmente con la contraseña hasheada

#### Acceso desde nuevo dispositivo:
1. Usuario ingresa DNI + Código
2. Se encuentra en Firestore
3. Se solicita la contraseña
4. Se autentica y sincroniza datos

### 7. Dependencias Agregadas

```gradle
// Firebase
implementation platform('com.google.firebase:firebase-bom:32.7.0')
implementation 'com.google.firebase:firebase-firestore'
implementation 'com.google.firebase:firebase-auth'

// Security for password hashing
implementation 'org.mindrot:jbcrypt:0.4'
```

### 8. Clases Principales

- **FirebaseManager**: Clase principal para manejar operaciones de Firestore
- **UserData**: Modelo de datos para usuarios
- Callbacks para operaciones asíncronas

### 9. Métodos Principales de FirebaseManager

- `checkUserExists()`: Verifica si un usuario existe
- `createUser()`: Crea un nuevo usuario
- `updateUserPassword()`: Actualiza la contraseña
- `authenticateUser()`: Autentica con DNI, código y contraseña
- `getUserById()`: Obtiene datos de usuario por ID

### 10. Próximos Pasos

1. Reemplazar `google-services.json` con tu archivo real
2. Configurar las reglas de Firestore
3. Probar la aplicación
4. Ajustar reglas de seguridad para producción

## Notas Importantes

- Las contraseñas se almacenan hasheadas usando BCrypt
- Los timestamps se almacenan en milisegundos
- La aplicación maneja automáticamente la sincronización entre dispositivos
- Se mantiene compatibilidad con el sistema de validación existente
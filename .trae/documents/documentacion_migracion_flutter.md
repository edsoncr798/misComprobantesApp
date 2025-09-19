# Documentación Técnica - Migración Android a Flutter
## Proyecto: Mis Comprobantes

---

## 1. Información General del Proyecto

### 1.1 Descripción
**Mis Comprobantes** es una aplicación empresarial Android que permite a los trabajadores:
- Buscar y consultar comprobantes de venta
- Generar recibos digitales con firma
- Gestionar reportes de ventas
- Autenticación con Firebase
- Integración con APIs REST para datos de comprobantes

### 1.2 Configuración Actual
- **Plataforma:** Android nativo (Java)
- **Min SDK:** 23 (Android 6.0)
- **Target SDK:** 33
- **Compile SDK:** 34
- **Version Code:** 2
- **Version Name:** 1.0-compatible

---

## 2. Arquitectura del Proyecto

### 2.1 Estructura de Archivos
```
app/
├── src/main/
│   ├── java/com/sales/miscomprobantes/
│   │   ├── ApiService.java              # Servicios API
│   │   ├── ComprobanteResponse.java     # Modelo de respuesta API
│   │   ├── LoginActivity.java           # Pantalla de login
│   │   ├── MainActivity.java            # Pantalla principal
│   │   ├── ReceiptActivity.java         # Generación de recibos
│   │   ├── ReportsActivity.java         # Reportes
│   │   ├── SignatureActivity.java       # Captura de firma
│   │   ├── CreatePasswordActivity.java  # Crear contraseña
│   │   └── ReciboDetalleActivity.java   # Detalle de recibo
│   ├── res/
│   │   ├── layout/                      # Layouts XML
│   │   ├── values/                      # Strings, colors, styles
│   │   └── xml/
│   │       ├── network_security_config.xml
│   │       └── file_paths.xml
│   └── AndroidManifest.xml
├── build.gradle                         # Configuración del módulo
└── proguard-rules.pro                   # Reglas de ofuscación
```

### 2.2 Patrón de Arquitectura
- **Patrón:** MVC (Model-View-Controller)
- **Activities:** Manejan UI y lógica de presentación
- **ApiService:** Centraliza llamadas a APIs
- **Models:** Clases POJO para datos (ComprobanteResponse, etc.)
- **Storage:** SharedPreferences + Firebase

---

## 3. APIs y Endpoints

### 3.1 Base URL
```
Base URL: https://api.comsanjuan.com:8443
```

### 3.2 Endpoints Principales

#### 3.2.1 Validación de Documento
```http
GET /api/validate-doc/{dni}
```
**Parámetros:**
- `dni`: String - Número de documento

**Respuesta:**
```json
{
  "success": boolean,
  "message": "string",
  "data": {
    "nombre": "string",
    "codigo": "string",
    "userId": "string"
  }
}
```

#### 3.2.2 Búsqueda de Comprobantes
```http
GET /api/comprobante/{tipo}/{numero}
```
**Parámetros:**
- `tipo`: Integer - Tipo de comprobante (1=Factura, 2=Boleta, etc.)
- `numero`: String - Número de comprobante

**Respuesta:**
```json
{
  "IdCp": "string",
  "NumCp": "string",
  "Total": "string",
  "NombreCliente": "string",
  "NombreResponsable": "string",
  "DocumentoIdentidad": "string",
  "FechaEmision": "string",
  "Estado": "string",
  "TipoComprobante": "string"
}
```

#### 3.2.3 Detalle de Comprobante
```http
GET /api/comprobante-detalle/{idComprobante}
```
**Respuesta:**
```json
[
  {
    "descripcion": "string",
    "cantidad": "string",
    "precioUnitario": "string",
    "total": "string"
  }
]
```

### 3.3 Configuración HTTP
- **Timeout Conexión:** 30 segundos
- **Timeout Lectura:** 30 segundos
- **SSL:** Certificados auto-firmados permitidos (desarrollo)
- **Headers:**
  - `Accept: application/json`
  - `Content-Type: application/json`

---

## 4. Autenticación y Manejo de Datos

### 4.1 Firebase Configuration
- **Firestore:** Almacenamiento de datos de usuario
- **Auth:** Autenticación (opcional, principalmente local)

### 4.2 SharedPreferences (Datos Locales)
**Claves almacenadas:**
```java
// Datos de usuario
"userCode"           // Código del usuario
"userName"           // Nombre completo
"userDni"            // Documento de identidad
"numeroTelefono"     // Teléfono
"canal"              // Canal de ventas
"grupoVentas"        // Grupo de ventas
"authToken"          // Token de autenticación generado
"isLoggedIn"         // Estado de sesión

// Configuraciones
"selectedCompanyType" // Tipo de empresa seleccionada
```

### 4.3 Generación de Auth Token
```java
private String generateAuthToken(String codigo, String userId) {
    String timestamp = String.valueOf(System.currentTimeMillis());
    String rawToken = codigo + "|" + userId + "|" + timestamp;
    return Base64.encodeToString(rawToken.getBytes(), Base64.DEFAULT).trim();
}
```

---

## 5. Modelos de Datos

### 5.1 ComprobanteResponse.java
```java
public class ComprobanteResponse {
    private String IdCp;
    private String NumCp;
    private String Total;
    private String NombreCliente;
    private String NombreResponsable;
    @SerializedName("DocCliente")
    private String DocumentoIdentidad;
    private String FechaEmision;
    private String Estado;
    private String TipoComprobante;
    
    // Getters y Setters...
}
```

### 5.2 ApiResponse.java
```java
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;
    
    // Getters y Setters...
}
```

### 5.3 PersonaResponse.java
```java
public class PersonaResponse {
    private String nombre;
    private String codigo;
    private String userId;
    private String numeroTelefono;
    private String canal;
    private String grupoVentas;
    
    // Getters y Setters...
}
```

---

## 6. Funcionalidades Principales

### 6.1 Flujo de Login
1. **Validación de DNI** → API `/validate-doc/{dni}`
2. **Verificación en Firebase** (opcional)
3. **Creación/Validación de contraseña**
4. **Almacenamiento en SharedPreferences**
5. **Generación de authToken**
6. **Redirección a MainActivity**

### 6.2 Búsqueda de Comprobantes
1. **Selección de tipo** (Dropdown: Factura, Boleta, etc.)
2. **Ingreso de número** de comprobante
3. **Llamada API** → `/api/comprobante/{tipo}/{numero}`
4. **Mostrar resultado** en RecyclerView
5. **Opción de ver detalle** → `/api/comprobante-detalle/{id}`

### 6.3 Generación de Recibos Digitales
1. **Captura de datos** del comprobante
2. **Formulario de recibo** (cliente, monto, concepto)
3. **Captura de firma** (SignatureActivity)
4. **Generación PDF** con iText7
5. **Almacenamiento local** y opción de compartir

### 6.4 Reportes
1. **Filtros por fecha** y tipo
2. **Lista de comprobantes** procesados
3. **Exportación** a PDF
4. **Compartir** vía Intent

---

## 7. Generación de PDFs

### 7.1 Dependencia
```gradle
implementation 'com.itextpdf:itext7-core:7.2.5'
```

### 7.2 Estructura del PDF
- **Header:** Logo y datos de la empresa
- **Datos del cliente:** Nombre, DNI, teléfono
- **Detalle:** Descripción, cantidad, precio
- **Firma digital:** Imagen capturada
- **Footer:** Fecha y hora de generación

### 7.3 Almacenamiento
- **Ruta:** `/storage/emulated/0/MisComprobantes/`
- **Formato:** `recibo_{timestamp}.pdf`
- **Permisos:** `WRITE_EXTERNAL_STORAGE`, `READ_EXTERNAL_STORAGE`

---

## 8. Firma Digital

### 8.1 Dependencia
```gradle
implementation 'com.github.gcacace:signature-pad:1.3.1'
```

### 8.2 Implementación
- **SignatureActivity:** Pantalla dedicada para captura
- **SignaturePad:** Widget para dibujar firma
- **Exportación:** Bitmap → PNG → Inserción en PDF
- **Validación:** Verificar que la firma no esté vacía

---

## 9. Configuración de Red y Seguridad

### 9.1 Network Security Config
```xml
<network-security-config>
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">api.comsanjuan.com</domain>
        <trust-anchors>
            <certificates src="system"/>
            <certificates src="user"/>
        </trust-anchors>
    </domain-config>
</network-security-config>
```

### 9.2 Permisos en AndroidManifest.xml
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.MANAGE_EXTERNAL_STORAGE" />
```

### 9.3 Configuración SSL
```java
// Cliente HTTP que acepta certificados auto-firmados
private static OkHttpClient getUnsafeOkHttpClient() {
    TrustManager[] trustAllCerts = new TrustManager[] {
        new X509TrustManager() {
            @Override
            public void checkClientTrusted(X509Certificate[] chain, String authType) {}
            @Override
            public void checkServerTrusted(X509Certificate[] chain, String authType) {}
            @Override
            public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[]{}; }
        }
    };
    
    SSLContext sslContext = SSLContext.getInstance("SSL");
    sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
    SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();
    
    OkHttpClient.Builder builder = new OkHttpClient.Builder();
    builder.sslSocketFactory(sslSocketFactory, (X509TrustManager)trustAllCerts[0]);
    builder.hostnameVerifier((hostname, session) -> true);
    builder.connectTimeout(30, TimeUnit.SECONDS);
    builder.readTimeout(30, TimeUnit.SECONDS);
    
    return builder.build();
}
```

---

## 10. Dependencias Principales

### 10.1 build.gradle (app)
```gradle
dependencies {
    // UI
    implementation 'androidx.appcompat:appcompat:1.7.1'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.cardview:cardview:1.0.0'
    
    // Network
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.google.code.gson:gson:2.10'
    
    // PDF
    implementation 'com.itextpdf:itext7-core:7.2.5'
    
    // Signature
    implementation 'com.github.gcacace:signature-pad:1.3.1'
    
    // Animations
    implementation 'com.airbnb.android:lottie:4.1.0'
    
    // Firebase
    implementation platform('com.google.firebase:firebase-bom:32.7.0')
    implementation 'com.google.firebase:firebase-firestore'
    implementation 'com.google.firebase:firebase-auth'
    
    // Security
    implementation 'org.mindrot:jbcrypt:0.4'
}
```

---

## 11. Flujos de Trabajo Principales

### 11.1 Flujo de Autenticación
```
1. LoginActivity
   ├── Validar DNI (API)
   ├── Verificar en Firebase (opcional)
   ├── CreatePasswordActivity (si es nuevo)
   ├── Validar contraseña (si existe)
   ├── Guardar datos en SharedPreferences
   ├── Generar authToken
   └── → MainActivity
```

### 11.2 Flujo de Búsqueda
```
2. MainActivity
   ├── Seleccionar tipo de comprobante
   ├── Ingresar número
   ├── Llamar API /comprobante/{tipo}/{numero}
   ├── Mostrar resultado
   ├── Opción "Ver Detalle"
   │   └── API /comprobante-detalle/{id}
   └── Opción "Generar Recibo"
       └── → ReceiptActivity
```

### 11.3 Flujo de Recibo Digital
```
3. ReceiptActivity
   ├── Formulario de datos
   ├── → SignatureActivity (captura firma)
   ├── Generar PDF con iText7
   ├── Guardar en almacenamiento
   ├── Mostrar preview
   └── Opción compartir
```

---

## 12. Consideraciones para Flutter

### 12.1 Equivalencias de Packages
```yaml
# Android → Flutter
OkHttp → dio
iText7 → pdf
SignaturePad → signature
SharedPreferences → shared_preferences
Firebase → firebase_core, cloud_firestore
Gson → dart:convert (JSON nativo)
Lottie → lottie
```

### 12.2 Estructura Recomendada Flutter
```
lib/
├── main.dart
├── models/
│   ├── comprobante_response.dart
│   ├── api_response.dart
│   └── persona_response.dart
├── services/
│   ├── api_service.dart
│   ├── auth_service.dart
│   └── storage_service.dart
├── screens/
│   ├── login_screen.dart
│   ├── main_screen.dart
│   ├── receipt_screen.dart
│   ├── reports_screen.dart
│   └── signature_screen.dart
├── widgets/
│   └── custom_widgets.dart
└── utils/
    ├── constants.dart
    └── helpers.dart
```

### 12.3 Configuraciones Específicas
- **android/app/src/main/AndroidManifest.xml:** Permisos de internet y almacenamiento
- **android/app/src/main/res/xml/network_security_config.xml:** Configuración SSL
- **pubspec.yaml:** Dependencias equivalentes

---

## 13. Datos de Prueba

### 13.1 Usuarios de Prueba
- **DNI:** 12345678
- **Código:** USR001
- **Nombre:** Usuario Prueba

### 13.2 Comprobantes de Prueba
- **Tipo:** 1 (Factura)
- **Número:** F001-00000001
- **Cliente:** Cliente Ejemplo

---

## 14. Problemas Conocidos y Soluciones

### 14.1 Conectividad en Dispositivos Corporativos
- **Problema:** DNS resolution failed
- **Causa:** Proxy corporativo, certificados SSL
- **Solución Flutter:** Configuración más flexible de HTTP client

### 14.2 Permisos de Almacenamiento
- **Android 11+:** Requiere MANAGE_EXTERNAL_STORAGE
- **Flutter:** Usar path_provider y permission_handler

### 14.3 Certificados SSL
- **Desarrollo:** Permitir certificados auto-firmados
- **Producción:** Usar certificados válidos

---

**Esta documentación contiene toda la información necesaria para replicar la funcionalidad completa en Flutter. Cada sección incluye detalles técnicos específicos, configuraciones, y equivalencias para facilitar la migración.**
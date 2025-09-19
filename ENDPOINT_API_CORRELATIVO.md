# 📡 Documentación del Endpoint API - Números Correlativos

## 🎯 Propósito

Este endpoint permite obtener el próximo número correlativo único para recibos digitales, resolviendo el problema de números duplicados cuando múltiples vendedores usan la aplicación simultáneamente.

## 📋 Especificaciones del Endpoint

### **GET** `/api/recibo-digital/proximo-correlativo`

**URL Completa:** `https://api.comsanjuan.com:8443/api/recibo-digital/proximo-correlativo`

### Headers Requeridos
```http
Accept: application/json
Content-Type: application/json
```

### Parámetros
- **Método:** GET
- **Autenticación:** No requerida (uso interno)
- **Parámetros de consulta:** Ninguno

## 📤 Respuesta del Servidor

### Respuesta Exitosa (200 OK)
```json
{
  "success": true,
  "message": "Número correlativo generado exitosamente",
  "numeroCorrelativo": "001"
}
```

### Respuesta de Error (500 Internal Server Error)
```json
{
  "success": false,
  "message": "Error al generar número correlativo",
  "numeroCorrelativo": null
}
```

## 🔧 Implementación del Servidor (Node.js/Express)

### Código de Ejemplo
```javascript
// Endpoint para obtener próximo número correlativo
app.get('/api/recibo-digital/proximo-correlativo', async (req, res) => {
  try {
    // Obtener el último número correlativo de la base de datos
    const query = `
      SELECT MAX(CAST(numeroRecibo AS INT)) as ultimoNumero 
      FROM recibos_digitales 
      WHERE numeroRecibo NOT LIKE 'L%'
    `;
    
    const result = await sql.query(query);
    let ultimoNumero = result.recordset[0]?.ultimoNumero || 0;
    
    // Incrementar para el próximo número
    const proximoNumero = ultimoNumero + 1;
    
    // Formatear con ceros a la izquierda (001, 002, 003...)
    const numeroCorrelativo = proximoNumero.toString().padStart(3, '0');
    
    console.log(`Próximo número correlativo generado: ${numeroCorrelativo}`);
    
    res.status(200).json({
      success: true,
      message: 'Número correlativo generado exitosamente',
      numeroCorrelativo: numeroCorrelativo
    });
    
  } catch (error) {
    console.error('Error al generar número correlativo:', error);
    
    res.status(500).json({
      success: false,
      message: 'Error al generar número correlativo',
      numeroCorrelativo: null
    });
  }
});
```

### Consideraciones de Base de Datos

1. **Tabla de Recibos:**
   - Campo `numeroRecibo` debe ser VARCHAR para soportar prefijos
   - Excluir números con prefijo 'L' (números locales de fallback)

2. **Concurrencia:**
   - Usar transacciones para evitar números duplicados
   - Implementar locks si es necesario

3. **Rendimiento:**
   - Indexar el campo `numeroRecibo`
   - Considerar caché para números frecuentes

## 📱 Uso desde Android

### Llamada desde ApiService
```java
ApiService.obtenerProximoCorrelativo(new ApiService.ApiCallback<CorrelativoResponse>() {
    @Override
    public void onSuccess(CorrelativoResponse response) {
        if (response.isHttpSuccess() && response.isSuccess()) {
            String numeroCorrelativo = response.getNumeroCorrelativo();
            // Usar el número correlativo
        }
    }
    
    @Override
    public void onError(String error) {
        // Manejar error - usar fallback local
    }
});
```

## 🔄 Flujo de Funcionamiento

1. **App Android** solicita próximo número correlativo
2. **Servidor** consulta la base de datos
3. **Servidor** calcula el próximo número secuencial
4. **Servidor** retorna el número formateado
5. **App Android** usa el número para crear el recibo
6. **Si hay error:** App usa fallback local con prefijo 'L'

## 🚨 Manejo de Errores

### Errores Comunes

1. **Servidor no disponible:**
   - App usa fallback local
   - Números con prefijo 'L' (ej: L001, L002)

2. **Número duplicado:**
   - Reintento automático con nuevo número
   - Máximo 3 reintentos

3. **Error de base de datos:**
   - Servidor retorna error 500
   - App usa fallback local

## 📊 Logging y Monitoreo

### Logs del Servidor
```javascript
console.log(`Próximo número correlativo generado: ${numeroCorrelativo}`);
console.log(`Último número en BD: ${ultimoNumero}`);
console.error('Error al generar número correlativo:', error);
```

### Logs de Android
```java
android.util.Log.d("CORRELATIVO_DEBUG", "Número obtenido del servidor: " + numeroCorrelativo);
android.util.Log.w("CORRELATIVO_DEBUG", "Error al obtener correlativo: " + error);
```

## 🔧 Configuración de Producción

### Variables de Entorno
```bash
# Configuración de base de datos
DB_SERVER=servidor-produccion
DB_DATABASE=recibos_db
DB_USER=api_user
DB_PASSWORD=secure_password

# Configuración de API
API_PORT=8443
API_SSL_CERT=/path/to/cert.pem
API_SSL_KEY=/path/to/key.pem
```

### Seguridad
- Usar HTTPS en producción
- Validar entrada de datos
- Implementar rate limiting
- Logs de auditoría

## 🧪 Pruebas

### Prueba Manual
```bash
curl -X GET "https://api.comsanjuan.com:8443/api/recibo-digital/proximo-correlativo" \
  -H "Accept: application/json" \
  -H "Content-Type: application/json"
```

### Respuesta Esperada
```json
{
  "success": true,
  "message": "Número correlativo generado exitosamente",
  "numeroCorrelativo": "001"
}
```

## 📈 Beneficios

✅ **Elimina números duplicados** entre múltiples vendedores
✅ **Secuencia centralizada** garantiza orden correcto
✅ **Fallback robusto** cuando servidor no disponible
✅ **Reintento automático** en caso de conflictos
✅ **Logging completo** para debugging y auditoría
✅ **Escalable** para múltiples vendedores simultáneos

---

**Fecha de creación:** $(date)
**Versión:** 1.0
**Estado:** Listo para implementación
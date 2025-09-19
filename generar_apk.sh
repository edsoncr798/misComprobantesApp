#!/bin/bash

# Script para generar APK de MisComprobantes para uso interno
# Autor: Sistema de Desarrollo
# Fecha: $(date)

echo "🚀 Generando APK de MisComprobantes para uso interno..."
echo "================================================="

# Limpiar builds anteriores
echo "🧹 Limpiando builds anteriores..."
./gradlew clean

# Generar APK de debug
echo "📦 Generando APK de debug..."
./gradlew assembleDebug

# Verificar si se generó correctamente
if [ -f "./app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo "✅ APK generado exitosamente!"
    echo ""
    echo "📍 Ubicación del APK:"
    echo "   ./app/build/outputs/apk/debug/app-debug.apk"
    echo ""
    echo "📊 Información del archivo:"
    ls -lh ./app/build/outputs/apk/debug/app-debug.apk
    echo ""
    echo "🔍 Detalles del APK:"
    echo "   - Nombre: app-debug.apk"
    echo "   - Tipo: Debug (para uso interno)"
    echo "   - Versión: 1.0"
    echo "   - Package: com.sales.miscomprobantes"
    echo ""
    echo "📱 Próximos pasos:"
    echo "   1. Distribuir el APK a los trabajadores"
    echo "   2. Seguir las instrucciones en INSTRUCCIONES_INSTALACION_APK.md"
    echo "   3. Verificar que los dispositivos permitan fuentes desconocidas"
    echo ""
    echo "✨ ¡APK listo para distribución interna!"
else
    echo "❌ Error: No se pudo generar el APK"
    echo "   Revisa los logs de compilación arriba"
    exit 1
fi

echo "================================================="
echo "🎉 Proceso completado exitosamente"
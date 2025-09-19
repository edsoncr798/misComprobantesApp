package com.sales.miscomprobantes;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Clase utilitaria para manejar sesiones de usuario
 * Centraliza la lógica de limpieza selectiva de SharedPreferences
 */
public class SessionManager {
    private static final String PREFS_NAME = "UserSession";
    
    /**
     * Limpia solo los datos de sesión específicos, manteniendo userCodigo para SQLite
     * @param context Contexto de la aplicación
     */
    public static void clearSessionDataOnly(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        
        // Logging detallado ANTES del logout
        android.util.Log.d("SessionManager", "=== INICIANDO LOGOUT - Estado ANTES ===");
        android.util.Log.d("SessionManager", "userName ANTES: " + prefs.getString("userName", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "userCodigo ANTES: " + prefs.getString("userCodigo", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "userDni ANTES: " + prefs.getString("userDni", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "isLoggedIn ANTES: " + prefs.getBoolean("isLoggedIn", false));
        
        SharedPreferences.Editor editor = prefs.edit();
        
        // Eliminar solo datos de sesión específicos
        editor.remove("isLoggedIn");
        editor.remove("loginTime");
        editor.remove("authToken");
        
        // IMPORTANTE: NO eliminar "userCodigo", "userName", "userDni", "userId" 
        // - necesarios para consultar SQLite y preservar datos del usuario
        
        editor.apply();
        
        // Logging detallado DESPUÉS del logout
        android.util.Log.d("SessionManager", "=== LOGOUT COMPLETADO - Estado DESPUÉS ===");
        android.util.Log.d("SessionManager", "userName DESPUÉS: " + prefs.getString("userName", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "userCodigo DESPUÉS: " + prefs.getString("userCodigo", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "userDni DESPUÉS: " + prefs.getString("userDni", "NO_ENCONTRADO"));
        android.util.Log.d("SessionManager", "isLoggedIn DESPUÉS: " + prefs.getBoolean("isLoggedIn", false));
        
        android.util.Log.i("SessionManager", "Datos de sesión limpiados, datos de usuario preservados");
    }
    
    /**
     * Limpia TODOS los datos de SharedPreferences (incluyendo userCodigo)
     * Solo usar cuando se quiera resetear completamente
     * @param context Contexto de la aplicación
     */
    public static void clearAllData(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        
        android.util.Log.i("SessionManager", "Todos los datos de sesión eliminados");
    }
    
    /**
     * Verifica si el usuario está logueado
     * @param context Contexto de la aplicación
     * @return true si está logueado y la sesión es válida
     */
    public static boolean isUserLoggedIn(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        long loginTime = prefs.getLong("loginTime", 0);
        long currentTime = System.currentTimeMillis();
        
        // Sesión válida por 24 horas
        long sessionDuration = 24 * 60 * 60 * 1000;
        
        return isLoggedIn && (currentTime - loginTime) < sessionDuration;
    }
    
    /**
     * Obtiene el código del usuario desde SharedPreferences
     * @param context Contexto de la aplicación
     * @return Código del usuario o null si no existe
     */
    public static String getUserCode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString("userCodigo", null);
    }
}
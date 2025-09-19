package com.sales.miscomprobantes;

import android.graphics.Bitmap;
import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class SignatureUtils {
    
    private static final String TAG = "SignatureUtils";
  
    /**
     * Convierte un Bitmap a String en formato Base64
     * @param bitmap El bitmap de la firma
     * @return String en formato Base64 o null si hay error
     */
    public static String bitmapToBase64(Bitmap bitmap) {
        if (bitmap == null) {
            Log.w(TAG, "Bitmap es null, no se puede convertir a Base64");
            return null;
        }
        
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            
            // Comprimir el bitmap a PNG con calidad alta
            boolean compressed = bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
            
            if (!compressed) {
                Log.e(TAG, "Error al comprimir el bitmap");
                return null;
            }
            
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            byteArrayOutputStream.close();
            
            // Convertir a Base64
            String base64String = Base64.encodeToString(byteArray, Base64.DEFAULT);
            
            Log.d(TAG, "Bitmap convertido a Base64. Tamaño: " + base64String.length() + " caracteres");
            
            return base64String;
            
        } catch (IOException e) {
            Log.e(TAG, "Error al convertir bitmap a Base64: " + e.getMessage());
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Error inesperado al convertir bitmap a Base64: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Convierte un String Base64 a Bitmap
     * @param base64String El string en formato Base64
     * @return Bitmap o null si hay error
     */
    public static Bitmap base64ToBitmap(String base64String) {
        if (base64String == null || base64String.trim().isEmpty()) {
            Log.w(TAG, "String Base64 es null o vacío");
            return null;
        }
        
        try {
            // Decodificar Base64 a byte array
            byte[] decodedBytes = Base64.decode(base64String, Base64.DEFAULT);
            
            // Convertir byte array a Bitmap
            Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            
            if (bitmap != null) {
                Log.d(TAG, "Base64 convertido a Bitmap. Dimensiones: " + bitmap.getWidth() + "x" + bitmap.getHeight());
            } else {
                Log.e(TAG, "Error al decodificar Base64 a Bitmap");
            }
            
            return bitmap;
            
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Error al decodificar Base64: " + e.getMessage());
            return null;
        } catch (Exception e) {
            Log.e(TAG, "Error inesperado al convertir Base64 a Bitmap: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Valida si un Bitmap es válido para ser usado como firma
     * @param bitmap El bitmap a validar
     * @return true si es válido, false en caso contrario
     */
    public static boolean isValidSignatureBitmap(Bitmap bitmap) {
        if (bitmap == null) {
            Log.w(TAG, "Bitmap es null");
            return false;
        }
        
        if (bitmap.isRecycled()) {
            Log.w(TAG, "Bitmap está reciclado");
            return false;
        }
        
        if (bitmap.getWidth() <= 0 || bitmap.getHeight() <= 0) {
            Log.w(TAG, "Bitmap tiene dimensiones inválidas: " + bitmap.getWidth() + "x" + bitmap.getHeight());
            return false;
        }
        
        // Verificar que el bitmap no esté completamente vacío (todos los píxeles transparentes)
        if (isEmptyBitmap(bitmap)) {
            Log.w(TAG, "Bitmap está vacío (sin contenido)");
            return false;
        }
        
        Log.d(TAG, "Bitmap es válido. Dimensiones: " + bitmap.getWidth() + "x" + bitmap.getHeight());
        return true;
    }
    
    /**
     * Verifica si un bitmap está vacío (todos los píxeles son transparentes)
     * @param bitmap El bitmap a verificar
     * @return true si está vacío, false en caso contrario
     */
    private static boolean isEmptyBitmap(Bitmap bitmap) {
        if (bitmap == null) return true;
        
        try {
            // Verificar algunos píxeles para determinar si hay contenido
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            
            // Verificar píxeles en diferentes posiciones
            int[] positions = {
                width / 4, height / 4,
                width / 2, height / 2,
                3 * width / 4, 3 * height / 4
            };
            
            for (int i = 0; i < positions.length; i += 2) {
                int x = Math.min(positions[i], width - 1);
                int y = Math.min(positions[i + 1], height - 1);
                
                int pixel = bitmap.getPixel(x, y);
                int alpha = (pixel >> 24) & 0xff;
                
                // Si encontramos un píxel con alpha > 0, no está vacío
                if (alpha > 0) {
                    return false;
                }
            }
            
            return true; // Todos los píxeles verificados son transparentes
            
        } catch (Exception e) {
            Log.e(TAG, "Error al verificar si el bitmap está vacío: " + e.getMessage());
            return true; // En caso de error, asumir que está vacío
        }
    }
    
    /**
     * Redimensiona un bitmap manteniendo la proporción
     * @param bitmap El bitmap original
     * @param maxWidth Ancho máximo
     * @param maxHeight Alto máximo
     * @return Bitmap redimensionado o el original si no necesita redimensión
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        if (bitmap == null) {
            return null;
        }
        
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        // Si ya está dentro de los límites, devolver el original
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap;
        }
        
        // Calcular la escala manteniendo la proporción
        float scaleWidth = (float) maxWidth / width;
        float scaleHeight = (float) maxHeight / height;
        float scale = Math.min(scaleWidth, scaleHeight);
        
        int newWidth = Math.round(width * scale);
        int newHeight = Math.round(height * scale);
        
        try {
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
            Log.d(TAG, "Bitmap redimensionado de " + width + "x" + height + " a " + newWidth + "x" + newHeight);
            return resizedBitmap;
        } catch (Exception e) {
            Log.e(TAG, "Error al redimensionar bitmap: " + e.getMessage());
            return bitmap; // Devolver el original en caso de error
        }
    }
    
    /**
     * Obtiene información detallada de un bitmap
     * @param bitmap El bitmap a analizar
     * @return String con información del bitmap
     */
    public static String getBitmapInfo(Bitmap bitmap) {
        if (bitmap == null) {
            return "Bitmap: null";
        }
        
        return "Bitmap: " + bitmap.getWidth() + "x" + bitmap.getHeight() + 
               ", Config: " + bitmap.getConfig() + 
               ", Bytes: " + bitmap.getByteCount() + 
               ", Recycled: " + bitmap.isRecycled();
    }
}
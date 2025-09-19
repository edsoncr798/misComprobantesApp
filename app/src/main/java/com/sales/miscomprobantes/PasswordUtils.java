package com.sales.miscomprobantes;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtils {
    
    private static final String HASH_ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    
    /**
     * Genera un hash seguro de la contraseña usando SHA-256 con salt
     * @param password Contraseña en texto plano
     * @return Hash de la contraseña con salt incluido
     */
    public static String hashPassword(String password) {
        try {
            // Generar salt aleatorio
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            
            // Crear hash con salt
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Combinar salt + hash y codificar en Base64
            byte[] saltAndHash = new byte[salt.length + hashedPassword.length];
            System.arraycopy(salt, 0, saltAndHash, 0, salt.length);
            System.arraycopy(hashedPassword, 0, saltAndHash, salt.length, hashedPassword.length);
            
            return android.util.Base64.encodeToString(saltAndHash, android.util.Base64.DEFAULT);
            
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar hash de contraseña", e);
        }
    }
    
    /**
     * Verifica si una contraseña coincide con el hash almacenado
     * @param password Contraseña en texto plano
     * @param storedHash Hash almacenado en la base de datos
     * @return true si la contraseña es correcta
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // Decodificar el hash almacenado
            byte[] saltAndHash = android.util.Base64.decode(storedHash, android.util.Base64.DEFAULT);
            
            // Extraer el salt (primeros 16 bytes)
            byte[] salt = new byte[SALT_LENGTH];
            System.arraycopy(saltAndHash, 0, salt, 0, SALT_LENGTH);
            
            // Extraer el hash original
            byte[] originalHash = new byte[saltAndHash.length - SALT_LENGTH];
            System.arraycopy(saltAndHash, SALT_LENGTH, originalHash, 0, originalHash.length);
            
            // Generar hash de la contraseña proporcionada con el mismo salt
            MessageDigest md = MessageDigest.getInstance(HASH_ALGORITHM);
            md.update(salt);
            byte[] testHash = md.digest(password.getBytes());
            
            // Comparar los hashes
            return MessageDigest.isEqual(originalHash, testHash);
            
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Valida que la contraseña cumpla con los requisitos mínimos
     * @param password Contraseña a validar
     * @return true si la contraseña es válida
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        // Requisitos mínimos:
        // - Al menos 6 caracteres
        // - Al menos una letra
        // - Al menos un número
        String trimmedPassword = password.trim();
        
        if (trimmedPassword.length() < 6) {
            return false;
        }
        
        boolean hasLetter = false;
        boolean hasDigit = false;
        
        for (char c : trimmedPassword.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        
        return hasLetter && hasDigit;
    }
    
    /**
     * Obtiene el mensaje de error para contraseñas inválidas
     * @param password Contraseña a validar
     * @return Mensaje de error específico
     */
    public static String getPasswordValidationError(String password) {
        if (password == null || password.trim().isEmpty()) {
            return "La contraseña no puede estar vacía";
        }
        
        String trimmedPassword = password.trim();
        
        if (trimmedPassword.length() < 6) {
            return "La contraseña debe tener al menos 6 caracteres";
        }
        
        boolean hasLetter = false;
        boolean hasDigit = false;
        
        for (char c : trimmedPassword.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        
        if (!hasLetter) {
            return "La contraseña debe contener al menos una letra";
        }
        
        if (!hasDigit) {
            return "La contraseña debe contener al menos un número";
        }
        
        return null; // Contraseña válida
    }
}
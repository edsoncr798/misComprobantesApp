package com.sales.miscomprobantes;

import android.util.Log;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import org.mindrot.jbcrypt.BCrypt;
import java.util.HashMap;
import java.util.Map;

/**
 * Clase para manejar todas las operaciones de Firebase Firestore
 * relacionadas con la gestión de usuarios y autenticación
 */
public class FirebaseManager {
    private static final String TAG = "FirebaseManager";
    private static final String COLLECTION_USER_RECIBO = "userRecibo";
    
    private FirebaseFirestore db;
    private static FirebaseManager instance;
    
    // Interfaces para callbacks
    public interface OnUserCheckListener {
        void onUserExists(UserData userData);
        void onUserNotExists();
        void onError(String error);
    }
    
    public interface OnUserCreateListener {
        void onUserCreated(String userId);
        void onError(String error);
    }
    
    public interface OnPasswordUpdateListener {
        void onPasswordUpdated();
        void onError(String error);
    }
    
    public interface OnAuthListener {
        void onAuthSuccess(UserData userData);
        void onAuthFailed(String error);
    }
    
    // Clase para datos de usuario
    public static class UserData {
        public int userId;
        public String dni;
        public String codigo;
        public String nombre;
        public String hashedPassword;
        public long createdAt;
        public long lastLogin;
        
        // Nuevos campos del stored procedure
        public String numeroTelefono;
        public int idCanal;
        public String canal;
        public int idGrupoVentas;
        public String grupoVentas;
        
        public UserData() {}
        
        public UserData(String dni, String codigo, String nombre) {
            this.dni = dni;
            this.codigo = codigo;
            this.nombre = nombre;
            this.createdAt = System.currentTimeMillis();
            this.lastLogin = System.currentTimeMillis();
        }
        
        public UserData(String dni, String codigo, String nombre, String numeroTelefono, int idCanal, String canal, int idGrupoVentas, String grupoVentas) {
            this.dni = dni;
            this.codigo = codigo;
            this.nombre = nombre;
            this.numeroTelefono = numeroTelefono;
            this.idCanal = idCanal;
            this.canal = canal;
            this.idGrupoVentas = idGrupoVentas;
            this.grupoVentas = grupoVentas;
            this.createdAt = System.currentTimeMillis();
            this.lastLogin = System.currentTimeMillis();
        }
    }
    
    private FirebaseManager() {
        db = FirebaseFirestore.getInstance();
    }
    
    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }
    
    /**
     * Verifica si un usuario existe en Firestore usando DNI y código
     */
    public void checkUserExists(String dni, String codigo, OnUserCheckListener listener) {
        Log.d(TAG, "Verificando usuario con DNI: " + dni + " y código: " + codigo);
        
        db.collection(COLLECTION_USER_RECIBO)
                .whereEqualTo("dni", dni)
                .whereEqualTo("codigo", codigo)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                            UserData userData = document.toObject(UserData.class);
                            if (userData != null) {
                                // El userId ya está en el documento, no necesitamos asignar document.getId()
                                Log.d(TAG, "Usuario encontrado: " + userData.nombre + " con userId: " + userData.userId);
                                listener.onUserExists(userData);
                            } else {
                                listener.onUserNotExists();
                            }
                        } else {
                            Log.d(TAG, "Usuario no encontrado en Firestore");
                            listener.onUserNotExists();
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                        Log.e(TAG, "Error al verificar usuario: " + error);
                        listener.onError(error);
                    }
                });
    }
    
    /**
     * Crea un nuevo usuario en Firestore
     */
    public void createUser(String dni, String codigo, String nombre, int idPersona, OnUserCreateListener listener) {
        Log.d(TAG, "Creando nuevo usuario: " + nombre + " con IdPersona: " + idPersona);
        
        UserData userData = new UserData(dni, codigo, nombre);
        userData.userId = idPersona; // Usar IdPersona de la API directamente como int
        
        db.collection(COLLECTION_USER_RECIBO)
                .add(userData)
                .addOnSuccessListener(documentReference -> {
                    String documentId = documentReference.getId();
                    Log.d(TAG, "Usuario creado con documento ID: " + documentId + " y userId: " + idPersona);
                    listener.onUserCreated(String.valueOf(idPersona));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al crear usuario: " + e.getMessage());
                    listener.onError(e.getMessage());
                });
    }
    
    /**
     * Crea un nuevo usuario en Firestore con todos los campos del stored procedure
     */
    public void createUserWithAllData(String dni, String codigo, String nombre, int idPersona, 
                                     String numeroTelefono, int idCanal, String canal, 
                                     int idGrupoVentas, String grupoVentas, OnUserCreateListener listener) {
        Log.d(TAG, "Creando nuevo usuario completo: " + nombre + " con IdPersona: " + idPersona);
        
        UserData userData = new UserData(dni, codigo, nombre, numeroTelefono, idCanal, canal, idGrupoVentas, grupoVentas);
        userData.userId = idPersona; // Usar IdPersona de la API directamente como int
        
        db.collection(COLLECTION_USER_RECIBO)
                .add(userData)
                .addOnSuccessListener(documentReference -> {
                    String documentId = documentReference.getId();
                    Log.d(TAG, "Usuario creado con documento ID: " + documentId + " y userId: " + idPersona);
                    listener.onUserCreated(String.valueOf(idPersona));
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al crear usuario: " + e.getMessage());
                    listener.onError(e.getMessage());
                });
    }
    
    /**
     * Actualiza la contraseña de un usuario existente
     */
    public void updateUserPassword(int userId, String password, OnPasswordUpdateListener listener) {
        Log.d(TAG, "Actualizando contraseña para usuario: " + userId);
        
        // Hashear la contraseña
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("hashedPassword", hashedPassword);
        updates.put("lastLogin", System.currentTimeMillis());
        
        // Buscar el documento por el campo userId
        db.collection(COLLECTION_USER_RECIBO)
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        document.getReference().update(updates)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Contraseña actualizada exitosamente");
                                    listener.onPasswordUpdated();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Error al actualizar contraseña: " + e.getMessage());
                                    listener.onError(e.getMessage());
                                });
                    } else {
                        Log.e(TAG, "Usuario no encontrado para actualizar contraseña");
                        listener.onError("Usuario no encontrado");
                    }
                });
    }
    
    /**
     * Autentica un usuario con DNI, código y contraseña
     */
    public void authenticateUser(String dni, String codigo, String password, OnAuthListener listener) {
        Log.d(TAG, "Autenticando usuario con DNI: " + dni);
        
        checkUserExists(dni, codigo, new OnUserCheckListener() {
            @Override
            public void onUserExists(UserData userData) {
                if (userData.hashedPassword != null && !userData.hashedPassword.isEmpty()) {
                    // Verificar contraseña
                    if (BCrypt.checkpw(password, userData.hashedPassword)) {
                        // Actualizar último login
                        updateLastLogin(userData.userId);
                        Log.d(TAG, "Autenticación exitosa");
                        listener.onAuthSuccess(userData);
                    } else {
                        Log.d(TAG, "Contraseña incorrecta");
                        listener.onAuthFailed("Contraseña incorrecta");
                    }
                } else {
                    Log.d(TAG, "Usuario sin contraseña configurada");
                    listener.onAuthFailed("Usuario sin contraseña configurada");
                }
            }
            
            @Override
            public void onUserNotExists() {
                Log.d(TAG, "Usuario no existe");
                listener.onAuthFailed("Usuario no encontrado");
            }
            
            @Override
            public void onError(String error) {
                listener.onAuthFailed(error);
            }
        });
    }
    
    /**
     * Actualiza el timestamp del último login
     */
    private void updateLastLogin(int userId) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("lastLogin", System.currentTimeMillis());
        
        // Buscar el documento por el campo userId
        db.collection(COLLECTION_USER_RECIBO)
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        DocumentSnapshot document = task.getResult().getDocuments().get(0);
                        document.getReference().update(updates)
                                .addOnFailureListener(e -> Log.e(TAG, "Error al actualizar último login: " + e.getMessage()));
                    } else {
                        Log.e(TAG, "Usuario no encontrado para actualizar último login");
                    }
                });
    }
    
    /**
     * Obtiene los datos de un usuario por su ID
     */
    public void getUserById(int userId, OnUserCheckListener listener) {
        // Buscar el documento por el campo userId
        db.collection(COLLECTION_USER_RECIBO)
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            DocumentSnapshot document = querySnapshot.getDocuments().get(0);
                            UserData userData = document.toObject(UserData.class);
                            if (userData != null) {
                                // El userId ya está en el documento
                                listener.onUserExists(userData);
                            } else {
                                listener.onUserNotExists();
                            }
                        } else {
                            listener.onUserNotExists();
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                        listener.onError(error);
                    }
                });
    }
}
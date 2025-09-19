package com.sales.miscomprobantes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class CreatePasswordActivity extends AppCompatActivity {
    
    public static final String EXTRA_USER_CODE = "user_code";
    private static final String PREFS_NAME = "MisComprobantesPrefs";
    private static final String KEY_HAS_PASSWORD = "has_password_";
    
    private TextInputEditText etNewPassword, etConfirmPassword;
    private MaterialButton btnCreatePassword, btnCancel;
    private String userCode;
    private String userDni;
    private String userName;
    private int userIdPersona;
    
    // Nuevos campos del stored procedure
    private String numeroTelefono;
    private int idCanal;
    private String canal;
    private int idGrupoVentas;
    private String grupoVentas;
    
    private SharedPreferences sharedPreferences;
    private FirebaseManager firebaseManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_password);
        
        // Obtener todos los datos del usuario del intent
        userCode = getIntent().getStringExtra(EXTRA_USER_CODE);
        userDni = getIntent().getStringExtra("user_dni");
        userName = getIntent().getStringExtra("user_name");
        userIdPersona = getIntent().getIntExtra("user_id_persona", -1);
        
        // Obtener nuevos campos del stored procedure
        numeroTelefono = getIntent().getStringExtra("numero_telefono");
        idCanal = getIntent().getIntExtra("id_canal", -1);
        canal = getIntent().getStringExtra("canal");
        idGrupoVentas = getIntent().getIntExtra("id_grupo_ventas", -1);
        grupoVentas = getIntent().getStringExtra("grupo_ventas");
        
        // Validar que todos los datos necesarios estén presentes
        if (userCode == null || userCode.trim().isEmpty() || 
            userDni == null || userDni.trim().isEmpty() ||
            userName == null || userName.trim().isEmpty() ||
            userIdPersona == -1) {
            Toast.makeText(this, "Error: Datos de usuario incompletos", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        initializeViews();
        setupListeners();
        
        sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        firebaseManager = FirebaseManager.getInstance();
    }
    
    private void initializeViews() {
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnCreatePassword = findViewById(R.id.btnCreatePassword);
        btnCancel = findViewById(R.id.btnCancel);
        
        // Inicialmente deshabilitar el botón
        btnCreatePassword.setEnabled(false);
    }
    
    private void setupListeners() {
        // TextWatcher para validar en tiempo real
        TextWatcher passwordWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePasswords();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        };
        
        etNewPassword.addTextChangedListener(passwordWatcher);
        etConfirmPassword.addTextChangedListener(passwordWatcher);
        
        // Botón crear contraseña
        btnCreatePassword.setOnClickListener(v -> createPassword());
        
        // Botón cancelar
        btnCancel.setOnClickListener(v -> {
            // Regresar a LoginActivity en lugar de cerrar la app
            navigateToLogin();
        });
    }
    
    private void validatePasswords() {
        String newPassword = etNewPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        
        boolean isValid = false;
        
        if (!newPassword.isEmpty() && !confirmPassword.isEmpty()) {
            // Validar que la contraseña cumpla los requisitos
            if (PasswordUtils.isValidPassword(newPassword)) {
                // Validar que las contraseñas coincidan
                if (newPassword.equals(confirmPassword)) {
                    isValid = true;
                }
            }
        }
        
        btnCreatePassword.setEnabled(isValid);
    }
    
    private void createPassword() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();
        
        // Validaciones finales
        if (!PasswordUtils.isValidPassword(newPassword)) {
            String error = PasswordUtils.getPasswordValidationError(newPassword);
            Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Deshabilitar botón durante el proceso
        btnCreatePassword.setEnabled(false);
        btnCreatePassword.setText("Creando usuario...");
        
        // PRIMERO crear el usuario en Firebase con todos los datos del stored procedure
        firebaseManager.createUserWithAllData(userDni, userCode, userName, userIdPersona, 
                                             numeroTelefono != null ? numeroTelefono : "", 
                                             idCanal, canal != null ? canal : "", 
                                             idGrupoVentas, grupoVentas != null ? grupoVentas : "", 
                                             new FirebaseManager.OnUserCreateListener() {
            @Override
            public void onUserCreated(String firebaseUserId) {
                // Usuario creado exitosamente en Firebase, ahora guardar la contraseña
                btnCreatePassword.setText("Guardando contraseña...");
                
                // Guardar contraseña en Firebase
                firebaseManager.updateUserPassword(Integer.parseInt(firebaseUserId), newPassword, new FirebaseManager.OnPasswordUpdateListener() {
                    @Override
                    public void onPasswordUpdated() {
                        // Contraseña guardada en Firebase, ahora guardar datos localmente
                        savePasswordLocally(newPassword);
                        saveUserSessionData(firebaseUserId);
                        completePasswordCreation();
                    }
                    
                    @Override
                    public void onError(String error) {
                        android.util.Log.e("CreatePasswordActivity", "Error al guardar contraseña en Firebase: " + error);
                        // Si falla guardar la contraseña, aún así completar el proceso localmente
                        savePasswordLocally(newPassword);
                        saveUserSessionData(firebaseUserId);
                        completePasswordCreation();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("CreatePasswordActivity", "Error al crear usuario en Firebase: " + error);
                // Si falla crear en Firebase, mostrar error y resetear
                runOnUiThread(() -> {
                    Toast.makeText(CreatePasswordActivity.this, "Error al crear usuario. Intente nuevamente.", Toast.LENGTH_LONG).show();
                    resetButton();
                });
            }
        });
    }
    
    /**
     * Guarda la contraseña localmente en SharedPreferences
     */
    private void savePasswordLocally(String password) {
        try {
            // Generar hash de la contraseña
            String passwordHash = PasswordUtils.hashPassword(password);
            
            // Guardar en SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("password_" + userCode, passwordHash);
            editor.putBoolean(KEY_HAS_PASSWORD + userCode, true);
            editor.apply();
            
            android.util.Log.d("CreatePasswordActivity", "Contraseña guardada localmente para código: " + userCode);
            
        } catch (Exception e) {
            android.util.Log.e("CreatePasswordActivity", "Error al guardar contraseña localmente: " + e.getMessage());
        }
    }
    
    /**
     * Guarda los datos de la sesión del usuario en SharedPreferences
     */
    private void saveUserSessionData(String firebaseUserId) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        
        // Guardar datos de la sesión actual
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userDni", userDni);
        editor.putString("userCodigo", userCode);
        editor.putString("userName", userName);
        editor.putInt("firebaseUserId", Integer.parseInt(firebaseUserId));
        editor.putInt("userId", userIdPersona);
        editor.putLong("loginTime", System.currentTimeMillis());
        
        // Guardar datos del usuario por código para uso futuro
        editor.putString("userName_" + userCode, userName);
        editor.putString("userDni_" + userCode, userDni);
        editor.putInt("userId_" + userCode, userIdPersona);
        
        // Guardar los 5 nuevos campos del vendedor en SharedPreferences
        editor.putString("userTelefono", numeroTelefono != null ? numeroTelefono : "");
        editor.putInt("userIdCanal", idCanal);
        editor.putString("userCanal", canal != null ? canal : "");
        editor.putInt("userIdGrupoVentas", idGrupoVentas);
        editor.putString("userGrupoVentas", grupoVentas != null ? grupoVentas : "");
        
        // Generar token de autenticación
        String authToken = generateAuthToken(userCode, Integer.parseInt(firebaseUserId));
        editor.putString("authToken", authToken);
        
        editor.apply();
        
        android.util.Log.d("CreatePasswordActivity", "Datos de usuario guardados - Código: " + userCode + ", Nombre: " + userName);
        android.util.Log.d("CreatePasswordActivity", "Campos adicionales guardados - Teléfono: " + numeroTelefono + ", Canal: " + canal + ", Grupo: " + grupoVentas);
    }
    
    /**
     * Genera un token de autenticación para usuarios de Firebase
     */
    private String generateAuthToken(String codigo, int firebaseUserId) {
        try {
            // Crear un token simple usando Base64
            String tokenData = firebaseUserId + ":" + codigo + ":" + System.currentTimeMillis();
            return android.util.Base64.encodeToString(tokenData.getBytes(), android.util.Base64.DEFAULT).trim();
        } catch (Exception e) {
            // Fallback: token simple con timestamp
            return "TOKEN_" + codigo + "_" + System.currentTimeMillis();
        }
    }
    
    /**
     * Completa el proceso de creación de contraseña
     */
    private void completePasswordCreation() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Contraseña creada exitosamente", Toast.LENGTH_SHORT).show();
            
            // Regresar a MainActivity con resultado exitoso
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
    
    private void resetButton() {
        btnCreatePassword.setEnabled(true);
        btnCreatePassword.setText("Crear Contraseña");
    }
    
    @Override
    @android.annotation.SuppressLint("MissingSuperCall")
    public void onBackPressed() {
        // Regresar a LoginActivity en lugar de cerrar la app
        navigateToLogin();
    }
    
    /**
     * Navega de regreso a LoginActivity limpiando la sesión
     */
    private void navigateToLogin() {
        // Limpiar cualquier sesión parcial
        SessionManager.clearSessionDataOnly(this);
        
        // Crear intent para LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Ya no necesitamos cerrar DatabaseHelper
    }
    
    /**
     * Método estático para verificar si un usuario ya tiene contraseña
     */
    public static boolean userHasPassword(String userCode, SharedPreferences sharedPreferences) {
        String storedHash = sharedPreferences.getString("password_" + userCode, null);
        return storedHash != null && !storedHash.isEmpty();
    }
}
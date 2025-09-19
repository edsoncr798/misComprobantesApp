package com.sales.miscomprobantes;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilCodigo, tilDni, tilPassword;
    private TextInputEditText etCodigo, etDni, etPassword;
    private MaterialButton btnLogin;
    private TextView instructionsText;
    private SharedPreferences sharedPreferences;
    private AlertDialog progressDialog;
    private String userDni = "";
    private String userCodigo = "";
    private boolean isPasswordMode = false;
    private FirebaseManager firebaseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar SharedPreferences y FirebaseManager
        sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        firebaseManager = FirebaseManager.getInstance();

        // Verificar si ya está logueado
        if (isUserLoggedIn()) {
            navigateToMain();
            return;
        }

        initializeViews();
        setupClickListeners();
        setupCodeWatcher();
        
        // Configurar modo inicial (DNI) - se cambiará automáticamente cuando se ingrese código
        setupDniMode();
    }

    private void initializeViews() {
        tilCodigo = findViewById(R.id.tilCodigo);
        tilDni = findViewById(R.id.tilDni);
        tilPassword = findViewById(R.id.tilPassword);
        etCodigo = findViewById(R.id.etCodigo);
        etDni = findViewById(R.id.etDni);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        instructionsText = findViewById(R.id.instructionsText);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                validateUser();
            }
        });
    }
    
    private void setupCodeWatcher() {
        etCodigo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String codigo = s.toString().trim();
                
                if (!codigo.isEmpty()) {
                    // Verificar si el usuario ya tiene contraseña guardada (primero Firebase, luego SharedPreferences)
                    checkUserModeAsync(codigo);
                } else {
                    // Si no hay código, mostrar modo DNI por defecto
                    if (isPasswordMode) {
                        setupDniMode();
                    }
                }
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    /**
     * Verifica de forma asíncrona si el usuario existe en Firebase para determinar el modo
     */
    private void checkUserModeAsync(String codigo) {
        // Primero verificar en SharedPreferences para respuesta rápida
        boolean hasLocalPassword = hasStoredPassword(codigo);
        String localDni = sharedPreferences.getString("userDni_" + codigo, "");
        
        if (hasLocalPassword && !localDni.isEmpty()) {
            // Verificar en Firebase si el usuario existe
            firebaseManager.checkUserExists(localDni, codigo, new FirebaseManager.OnUserCheckListener() {
                @Override
                public void onUserExists(FirebaseManager.UserData userData) {
                    runOnUiThread(() -> {
                        if (!isPasswordMode) {
                            setupPasswordMode();
                        }
                    });
                }
                
                @Override
                public void onUserNotExists() {
                    runOnUiThread(() -> {
                        if (isPasswordMode) {
                            setupDniMode();
                        }
                    });
                }
                
                @Override
                public void onError(String error) {
                    // En caso de error, usar datos locales como fallback
                    runOnUiThread(() -> {
                        if (hasLocalPassword && !isPasswordMode) {
                            setupPasswordMode();
                        } else if (!hasLocalPassword && isPasswordMode) {
                            setupDniMode();
                        }
                    });
                }
            });
        } else {
            // No hay datos locales, mostrar modo DNI
            if (isPasswordMode) {
                setupDniMode();
            }
        }
    }

    private void validateUser() {
        String codigo = etCodigo.getText().toString().trim();
        
        // Limpiar errores previos
        tilCodigo.setError(null);
        tilDni.setError(null);
        tilPassword.setError(null);

        // Validar código
        if (codigo.isEmpty()) {
            tilCodigo.setError("Ingrese su código de trabajador");
            etCodigo.requestFocus();
            return;
        }
        
        if (isPasswordMode) {
            // Modo contraseña - validar con Firebase
            validateWithFirebasePassword(codigo);
        } else {
            // Modo DNI - verificar si existe en Firebase primero
            validateWithDniAndFirebase(codigo);
        }
    }
    
    /**
     * Valida usuario con contraseña usando Firebase como fuente principal
     */
    private void validateWithFirebasePassword(String codigo) {
        String password = etPassword.getText().toString().trim();
        
        if (password.isEmpty()) {
            tilPassword.setError("Ingrese su contraseña");
            etPassword.requestFocus();
            return;
        }
        
        // Mostrar progress
        showProgressDialog("Validando contraseña...");
        
        // Obtener DNI desde SharedPreferences para verificar en Firebase
        String localDni = sharedPreferences.getString("userDni_" + codigo, "");
        
        if (!localDni.isEmpty()) {
            // Autenticar con Firebase
            firebaseManager.authenticateUser(localDni, codigo, password, new FirebaseManager.OnAuthListener() {
                @Override
                public void onAuthSuccess(FirebaseManager.UserData userData) {
                    hideProgressDialog();
                    
                    // Guardar sesión actualizada
                    saveFirebaseUserSession(userData);
                    
                    Toast.makeText(LoginActivity.this, "¡Bienvenido de nuevo, " + userData.nombre + "!", Toast.LENGTH_SHORT).show();
                    navigateToMain();
                }
                
                @Override
                public void onAuthFailed(String error) {
                    hideProgressDialog();
                    
                    if (error.contains("Contraseña incorrecta")) {
                        tilPassword.setError("Contraseña incorrecta");
                        etPassword.requestFocus();
                    } else {
                        // Fallback a validación local si Firebase falla
                        validateWithPasswordLocal(codigo, password);
                    }
                }
            });
        } else {
            hideProgressDialog();
            // No hay DNI local, solicitar DNI
            setupDniMode();
            showErrorDialog("Datos Incompletos", "No se encontraron datos locales. Por favor, ingrese su DNI.");
        }
    }
    
    /**
     * Valida usuario con DNI verificando primero en Firebase
     */
    private void validateWithDniAndFirebase(String codigo) {
        String dni = etDni.getText().toString().trim();
        
        if (dni.isEmpty()) {
            tilDni.setError("Ingrese su DNI");
            etDni.requestFocus();
            return;
        }

        if (dni.length() != 8) {
            tilDni.setError("El DNI debe tener 8 dígitos");
            etDni.requestFocus();
            return;
        }

        // Mostrar progress
        showProgressDialog("Verificando usuario...");
        
        // Primero verificar si existe en Firebase
        firebaseManager.checkUserExists(dni, codigo, new FirebaseManager.OnUserCheckListener() {
            @Override
            public void onUserExists(FirebaseManager.UserData userData) {
                hideProgressDialog();
                
                if (userData.hashedPassword != null && !userData.hashedPassword.isEmpty()) {
                    // Usuario existe y tiene contraseña - cambiar a modo contraseña
                    userDni = dni;
                    userCodigo = codigo;
                    
                    // Guardar datos localmente para futuras referencias
                    saveLocalUserData(userData);
                    
                    setupPasswordMode();
                    showErrorDialog("Usuario Existente", "Este usuario ya tiene una contraseña configurada. Por favor, ingrese su contraseña.");
                } else {
                    // Usuario existe pero sin contraseña - solicitar crear contraseña
                    userDni = dni;
                    userCodigo = codigo;
                    
                    // Guardar datos localmente
                    saveLocalUserData(userData);
                    
                    // Redirigir a crear contraseña
                    Intent intent = new Intent(LoginActivity.this, CreatePasswordActivity.class);
                    intent.putExtra(CreatePasswordActivity.EXTRA_USER_CODE, codigo);
                    intent.putExtra("firebase_user_id", userData.userId);
                    startActivity(intent);
                    finish();
                }
            }
            
            @Override
            public void onUserNotExists() {
                // Usuario no existe en Firebase - validar con servidor original
                validateWithServerAndCreateFirebaseUser(dni, codigo);
            }
            
            @Override
            public void onError(String error) {
                // Error de Firebase - fallback a validación original
                validateWithDni(codigo);
            }
        });
    }
    
    /**
     * Valida con el servidor original y pasa datos a CreatePasswordActivity sin crear en Firebase
     */
    private void validateWithServerAndCreateFirebaseUser(String dni, String codigo) {
        // Llamar a la API original
        ApiService.validatePersona(dni, codigo, new ApiService.ApiCallback<PersonaResponse>() {
            @Override
            public void onSuccess(PersonaResponse response) {
                hideProgressDialog();
                
                if (response.isSuccess() && response.isPersona()) {
                    // Es personal válido - pasar datos a CreatePasswordActivity sin crear en Firebase
                    PersonaResponse.PersonaData userData = response.getData();
                    
                    userDni = dni;
                    userCodigo = codigo;
                    
                    // NO guardar en SharedPreferences ni Firebase aquí
                    // Solo pasar todos los datos necesarios a CreatePasswordActivity
                    Intent intent = new Intent(LoginActivity.this, CreatePasswordActivity.class);
                    intent.putExtra(CreatePasswordActivity.EXTRA_USER_CODE, codigo);
                    intent.putExtra("user_dni", dni);
                    intent.putExtra("user_name", userData.getNombre());
                    intent.putExtra("user_id_persona", userData.getIdPersona());
                    
                    // Pasar nuevos campos del stored procedure
                    intent.putExtra("numero_telefono", userData.getNumeroTelefono());
                    intent.putExtra("id_canal", userData.getIdCanal());
                    intent.putExtra("canal", userData.getCanal());
                    intent.putExtra("id_grupo_ventas", userData.getIdGrupoVentas());
                    intent.putExtra("grupo_ventas", userData.getGrupoVentas());
                    startActivity(intent);
                    finish();
                } else {
                    // No es personal de la empresa o no existe
                    String errorMsg = response.getMessage() != null ? response.getMessage() : "Usted no es miembro de la empresa o los datos ingresados son incorrectos.";
                    showErrorDialog("Acceso Denegado", errorMsg);
                    resetForm();
                }
            }

            @Override
            public void onError(String error) {
                hideProgressDialog();
                showErrorDialog("Error de Conexión", "No se pudo validar el usuario. Verifique su conexión a internet.\n\nError: " + error);
            }
        });
    }
    
    private void validateWithDni(String codigo) {
        String dni = etDni.getText().toString().trim();
        
        if (dni.isEmpty()) {
            tilDni.setError("Ingrese su DNI");
            etDni.requestFocus();
            return;
        }

        if (dni.length() != 8) {
            tilDni.setError("El DNI debe tener 8 dígitos");
            etDni.requestFocus();
            return;
        }

        // Mostrar progress
        showProgressDialog("Validando usuario...");

        // Llamar a la API
        ApiService.validatePersona(dni, codigo, new ApiService.ApiCallback<PersonaResponse>() {
            @Override
            public void onSuccess(PersonaResponse response) {
                hideProgressDialog();
                
                if (response.isSuccess() && response.isPersona()) {
                    // Es personal de la empresa - pasar datos a CreatePasswordActivity sin guardar
                    PersonaResponse.PersonaData userData = response.getData();
                    
                    userDni = dni;
                    userCodigo = codigo;
                    
                    // NO guardar datos en SharedPreferences aquí
                    // Solo pasar todos los datos necesarios a CreatePasswordActivity
                    Intent intent = new Intent(LoginActivity.this, CreatePasswordActivity.class);
                    intent.putExtra(CreatePasswordActivity.EXTRA_USER_CODE, codigo);
                    intent.putExtra("user_dni", dni);
                    intent.putExtra("user_name", userData.getNombre());
                    intent.putExtra("user_id_persona", userData.getIdPersona());
                    
                    // Pasar nuevos campos del stored procedure
                    intent.putExtra("numero_telefono", userData.getNumeroTelefono());
                    intent.putExtra("id_canal", userData.getIdCanal());
                    intent.putExtra("canal", userData.getCanal());
                    intent.putExtra("id_grupo_ventas", userData.getIdGrupoVentas());
                    intent.putExtra("grupo_ventas", userData.getGrupoVentas());
                    startActivity(intent);
                    finish();
                    
                } else {
                    // No es personal de la empresa o no existe
                    String errorMsg = response.getMessage() != null ? response.getMessage() : "Usted no es miembro de la empresa o los datos ingresados son incorrectos.";
                    showErrorDialog("Acceso Denegado", errorMsg);
                    resetForm();
                }
            }

            @Override
            public void onError(String error) {
                hideProgressDialog();
                showErrorDialog("Error de Conexión", "No se pudo validar el usuario. Verifique su conexión a internet.\n\nError: " + error);
            }
        });
    }
    
    /**
     * Validación local con contraseña (fallback)
     */
    private void validateWithPasswordLocal(String codigo, String password) {
        // Verificar contraseña en SharedPreferences como fallback
        String storedHash = getStoredPasswordHash(codigo);
        
        if (storedHash != null && PasswordUtils.verifyPassword(password, storedHash)) {
            android.util.Log.d("LoginActivity", "Contraseña correcta para código: " + codigo);
            
            // Contraseña correcta - obtener datos desde SharedPreferences
            userCodigo = codigo;
            
            // Restaurar sesión con datos guardados
            restoreUserSession(codigo);
            
            // Obtener el nombre para el mensaje de bienvenida
            String welcomeName = sharedPreferences.getString("userName_" + codigo, "Usuario");
            
            Toast.makeText(this, "¡Bienvenido de nuevo, " + welcomeName + "!", Toast.LENGTH_SHORT).show();
            navigateToMain();
            
        } else {
            tilPassword.setError("Contraseña incorrecta");
            etPassword.requestFocus();
        }
    }
    
    private void validateWithPassword(String codigo) {
        String password = etPassword.getText().toString().trim();
        
        if (password.isEmpty()) {
            tilPassword.setError("Ingrese su contraseña");
            etPassword.requestFocus();
            return;
        }
        
        // Mostrar progress
        showProgressDialog("Validando contraseña...");
        
        // Verificar contraseña en SharedPreferences
        String storedHash = getStoredPasswordHash(codigo);
        android.util.Log.d("LoginActivity", "Verificando contraseña para código: " + codigo + ", hash encontrado: " + (storedHash != null));
        
        if (storedHash != null && PasswordUtils.verifyPassword(password, storedHash)) {
            hideProgressDialog();
            android.util.Log.d("LoginActivity", "Contraseña correcta para código: " + codigo);
            
            // Contraseña correcta - obtener datos desde SharedPreferences
            userCodigo = codigo;
            
            // Restaurar sesión con datos guardados
            restoreUserSession(codigo);
            
            // Obtener el nombre para el mensaje de bienvenida
            String welcomeName = sharedPreferences.getString("userName_" + codigo, "Usuario");
            
            Toast.makeText(this, "¡Bienvenido de nuevo, " + welcomeName + "!", Toast.LENGTH_SHORT).show();
            navigateToMain();
            
        } else {
            hideProgressDialog();
            tilPassword.setError("Contraseña incorrecta");
            etPassword.requestFocus();
        }
    }



    /**
     * Guarda la sesión de usuario desde datos de Firebase
     */
    private void saveFirebaseUserSession(FirebaseManager.UserData userData) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userDni", userData.dni);
        editor.putString("userCodigo", userData.codigo);
        editor.putString("userName", userData.nombre);
        editor.putInt("firebaseUserId", userData.userId);
        editor.putInt("userId", userData.userId); // Agregar userId para compatibilidad
        editor.putLong("loginTime", System.currentTimeMillis());
        
        // Guardar los 5 campos adicionales del vendedor
        editor.putString("userTelefono", userData.numeroTelefono != null ? userData.numeroTelefono : "");
        editor.putInt("userIdCanal", userData.idCanal);
        editor.putString("userCanal", userData.canal != null ? userData.canal : "");
        editor.putInt("userIdGrupoVentas", userData.idGrupoVentas);
        editor.putString("userGrupoVentas", userData.grupoVentas != null ? userData.grupoVentas : "");
        
        // Guardar datos del usuario por código para uso futuro
        editor.putString("userName_" + userData.codigo, userData.nombre);
        editor.putString("userDni_" + userData.codigo, userData.dni);
        editor.putInt("firebaseUserId_" + userData.codigo, userData.userId);
        
        // Generar token de autenticación
        String authToken = generateAuthToken(userData.codigo, userData.userId);
        editor.putString("authToken", authToken);
        
        editor.apply();
        
        android.util.Log.d("LoginActivity", "Datos de Firebase guardados - Código: " + userData.codigo + ", Nombre: " + userData.nombre);
        android.util.Log.d("LoginActivity", "Campos adicionales guardados - Teléfono: " + userData.numeroTelefono + ", Canal: " + userData.canal + ", Grupo Ventas: " + userData.grupoVentas);
    }
    
    /**
     * Guarda datos de usuario localmente desde Firebase
     */
    private void saveLocalUserData(FirebaseManager.UserData userData) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        
        // Guardar datos del usuario por código para uso futuro
        editor.putString("userName_" + userData.codigo, userData.nombre);
        editor.putString("userDni_" + userData.codigo, userData.dni);
        editor.putInt("firebaseUserId_" + userData.codigo, userData.userId);
        
        editor.apply();
        
        android.util.Log.d("LoginActivity", "Datos locales guardados desde Firebase - Código: " + userData.codigo);
    }
    
    private void saveUserSession(PersonaResponse response) {
        PersonaResponse.PersonaData userData = response.getData();
        String codigo = userData.getCodigo();
        
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userDni", userData.getDocIdentidad());
        editor.putString("userCodigo", codigo);
        editor.putString("userName", userData.getNombre());
        editor.putInt("userId", userData.getIdPersona());
        editor.putLong("loginTime", System.currentTimeMillis());
        
        // Guardar los 5 campos adicionales del vendedor de la API
        editor.putString("userTelefono", userData.getNumeroTelefono() != null ? userData.getNumeroTelefono() : "");
        editor.putInt("userIdCanal", userData.getIdCanal());
        editor.putString("userCanal", userData.getCanal() != null ? userData.getCanal() : "");
        editor.putInt("userIdGrupoVentas", userData.getIdGrupoVentas());
        editor.putString("userGrupoVentas", userData.getGrupoVentas() != null ? userData.getGrupoVentas() : "");
        
        // Guardar datos del usuario por código para uso futuro
        editor.putString("userName_" + codigo, userData.getNombre());
        editor.putString("userDni_" + codigo, userData.getDocIdentidad());
        editor.putInt("userId_" + codigo, userData.getIdPersona());
        
        // Generar token de autenticación
        String authToken = generateAuthToken(userData);
        editor.putString("authToken", authToken);
        
        editor.apply();
        
        android.util.Log.d("LoginActivity", "Datos de usuario guardados - Código: " + codigo + ", Nombre: " + userData.getNombre());
        android.util.Log.d("LoginActivity", "Campos adicionales guardados - Teléfono: " + userData.getNumeroTelefono() + ", Canal: " + userData.getCanal() + ", Grupo Ventas: " + userData.getGrupoVentas());
    }
    
    /**
     * Genera un token de autenticación simple basado en los datos del usuario
     */
    private String generateAuthToken(PersonaResponse.PersonaData userData) {
        try {
            // Crear un token simple usando Base64
            String tokenData = userData.getIdPersona() + ":" + userData.getCodigo() + ":" + System.currentTimeMillis();
            return android.util.Base64.encodeToString(tokenData.getBytes(), android.util.Base64.DEFAULT).trim();
        } catch (Exception e) {
            // Fallback: token simple con timestamp
            return "TOKEN_" + userData.getIdPersona() + "_" + System.currentTimeMillis();
        }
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

    private boolean isUserLoggedIn() {
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        long loginTime = sharedPreferences.getLong("loginTime", 0);
        long currentTime = System.currentTimeMillis();
        
        // Sesión válida por 24 horas
        long sessionDuration = 24 * 60 * 60 * 1000; // 24 horas en milisegundos
        
        if (isLoggedIn && (currentTime - loginTime) < sessionDuration) {
            return true;
        } else {
            // Limpiar sesión expirada
            clearUserSession();
            return false;
        }
    }

    private void clearUserSession() {
        // Usar SessionManager para limpieza selectiva
        SessionManager.clearSessionDataOnly(this);
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void setupDniMode() {
        isPasswordMode = false;
        tilDni.setVisibility(View.VISIBLE);
        tilPassword.setVisibility(View.GONE);
        instructionsText.setText("Ingrese su código de trabajador y DNI para acceder al sistema");
        btnLogin.setText("INGRESAR");
    }
    
    private void setupPasswordMode() {
        isPasswordMode = true;
        tilDni.setVisibility(View.GONE);
        tilPassword.setVisibility(View.VISIBLE);
        instructionsText.setText("Ingrese su código de trabajador y contraseña personal");
        btnLogin.setText("INGRESAR");
    }
    
    /**
     * Verifica si un usuario tiene contraseña guardada en SharedPreferences
     */
    private boolean hasStoredPassword(String codigo) {
        String storedHash = sharedPreferences.getString("password_" + codigo, null);
        return storedHash != null && !storedHash.isEmpty();
    }
    
    /**
     * Obtiene el hash de contraseña guardado en SharedPreferences
     */
    private String getStoredPasswordHash(String codigo) {
        return sharedPreferences.getString("password_" + codigo, null);
    }
    
    /**
     * Restaura la sesión del usuario con datos guardados en SharedPreferences
     */
    private void restoreUserSession(String codigo) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", true);
        editor.putString("userCodigo", codigo);
        editor.putLong("loginTime", System.currentTimeMillis());
        
        // Restaurar datos guardados del usuario
        String userName = sharedPreferences.getString("userName_" + codigo, "Usuario");
        String userDni = sharedPreferences.getString("userDni_" + codigo, "");
        int userId = sharedPreferences.getInt("userId_" + codigo, -1);
        
        editor.putString("userName", userName);
        editor.putString("userDni", userDni);
        editor.putInt("userId", userId);
        
        // Restaurar los 5 campos adicionales del vendedor si existen
        String userTelefono = sharedPreferences.getString("userTelefono", "");
        int userIdCanal = sharedPreferences.getInt("userIdCanal", -1);
        String userCanal = sharedPreferences.getString("userCanal", "");
        int userIdGrupoVentas = sharedPreferences.getInt("userIdGrupoVentas", -1);
        String userGrupoVentas = sharedPreferences.getString("userGrupoVentas", "");
        
        editor.putString("userTelefono", userTelefono);
        editor.putInt("userIdCanal", userIdCanal);
        editor.putString("userCanal", userCanal);
        editor.putInt("userIdGrupoVentas", userIdGrupoVentas);
        editor.putString("userGrupoVentas", userGrupoVentas);
        
        // Generar nuevo token
        String authToken = "TOKEN_" + codigo + "_" + System.currentTimeMillis();
        editor.putString("authToken", authToken);
        
        editor.apply();
        
        android.util.Log.d("LoginActivity", "Sesión restaurada - Código: " + codigo + ", Nombre: " + userName);
        android.util.Log.d("LoginActivity", "Campos adicionales restaurados - Teléfono: " + userTelefono + ", Canal: " + userCanal + ", Grupo Ventas: " + userGrupoVentas);
    }
    

    
    private void resetForm() {
        userDni = "";
        userCodigo = "";
        etDni.setText("");
        etCodigo.setText("");
        etPassword.setText("");
        
        // Limpiar errores
        tilCodigo.setError(null);
        tilDni.setError(null);
        tilPassword.setError(null);
    }

    private void showProgressDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progressView = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progressView);
        builder.setMessage(message);
        builder.setCancelable(false);
        progressDialog = builder.create();
        progressDialog.show();
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private void showSuccessMessage(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Validación Exitosa")
                .setMessage(message)
                .setPositiveButton("Continuar", null)
                .show();
    }

    private void showErrorDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Aceptar", null)
                .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // La detección automática del modo se maneja ahora en setupCodeWatcher()
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Ya no necesitamos cerrar DatabaseHelper
    }
}
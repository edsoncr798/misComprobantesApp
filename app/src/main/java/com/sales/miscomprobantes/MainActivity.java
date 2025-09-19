package com.sales.miscomprobantes;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;



import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText txtComprobante;
    private TextView txtCliente, txtVendedor, txtFechaEmision, txtFechaVencimiento, txtDias, txtSaldo, txtTotal;
    private MaterialButton btnBuscar, btnGenerateDigital;
    private AutoCompleteTextView spinnerTipoBusqueda;
    private TextInputLayout tilTipoBusqueda;
    private AlertDialog alertDialog;
    private final Gson gson = new Gson();
    private cabeceraComprobante miComprobante;
    private List<itemComprobante> itemsComprobante;
    private RecyclerView rvDetalle;
    private SharedPreferences sharedPreferences;
    
    // Opciones para el tipo de búsqueda
    private final String[] tiposBusqueda = {"Comprobante Directo", "Consolidado de Carga"};
    private final int[] valoresTipo = {1, 2}; // 1 = Comprobante Directo, 2 = Consolidado de Carga

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Verificar autenticación
        sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        if (!isUserLoggedIn()) {
            navigateToLogin();
            return;
        }

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        android.util.Log.d("INIT_DEBUG", "=== INICIANDO VISTAS ====");
        
        txtComprobante = findViewById(R.id.main_txtBusqueda);
        btnBuscar = findViewById(R.id.main_btnBuscar);
        btnGenerateDigital = findViewById(R.id.btnGenerateReceipt);
        spinnerTipoBusqueda = findViewById(R.id.main_spinnerTipoBusqueda);
        tilTipoBusqueda = findViewById(R.id.main_tilTipoBusqueda);
        
        android.util.Log.d("INIT_DEBUG", "spinnerTipoBusqueda encontrado: " + (spinnerTipoBusqueda != null));
        android.util.Log.d("INIT_DEBUG", "tilTipoBusqueda encontrado: " + (tilTipoBusqueda != null));
        
        txtCliente = findViewById(R.id.main_txtCliente);
        txtVendedor = findViewById(R.id.main_txtVendedor);
        txtFechaEmision = findViewById(R.id.main_txtFechaEmision);
        txtFechaVencimiento = findViewById(R.id.main_txtFechaVencimiento);
        txtDias = findViewById(R.id.main_txtDias);
        txtSaldo = findViewById(R.id.main_txtSaldo);
        txtTotal = findViewById(R.id.total);
        rvDetalle = findViewById(R.id.recyclerViewItems);
        
        // Configurar el dropdown de tipo de búsqueda
        android.util.Log.d("INIT_DEBUG", "Configurando dropdown de búsqueda...");
        setupSearchTypeDropdown();
        
        // Inicializar botón en estado inactivo
        updateButtonState(false);
        
        android.util.Log.d("INIT_DEBUG", "=== VISTAS INICIALIZADAS ====");
    }
    
    private void setupSearchTypeDropdown() {
        android.util.Log.d("DROPDOWN_DEBUG", "=== CONFIGURANDO DROPDOWN ====");
        
        if (spinnerTipoBusqueda == null) {
            android.util.Log.e("DROPDOWN_DEBUG", "ERROR: spinnerTipoBusqueda es null!");
            return;
        }
        
        // Crear adapter para el dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, tiposBusqueda);
        spinnerTipoBusqueda.setAdapter(adapter);
        
        android.util.Log.d("DROPDOWN_DEBUG", "Adapter configurado con opciones: " + java.util.Arrays.toString(tiposBusqueda));
        
        // Establecer valor por defecto (Comprobante Directo)
        spinnerTipoBusqueda.setText(tiposBusqueda[0], false);
        
        android.util.Log.d("DROPDOWN_DEBUG", "Valor por defecto establecido: " + tiposBusqueda[0]);
        android.util.Log.d("DROPDOWN_DEBUG", "Texto actual del spinner: " + spinnerTipoBusqueda.getText().toString());
        
        // Listener para cambios en la selección
        spinnerTipoBusqueda.setOnItemClickListener((parent, view, position, id) -> {
            android.util.Log.d("SEARCH_TYPE", "Tipo seleccionado: " + tiposBusqueda[position] + " (valor: " + valoresTipo[position] + ")");
            android.util.Log.d("SEARCH_TYPE", "Texto actualizado del spinner: " + spinnerTipoBusqueda.getText().toString());
        });
        
        android.util.Log.d("DROPDOWN_DEBUG", "=== DROPDOWN CONFIGURADO ====");
    }
    
    private int getSelectedSearchType() {
        android.util.Log.d("GET_TYPE_DEBUG", "=== OBTENIENDO TIPO DE BÚSQUEDA ====");
        
        if (spinnerTipoBusqueda == null) {
            android.util.Log.e("GET_TYPE_DEBUG", "ERROR: spinnerTipoBusqueda es null! Devolviendo tipo 1 por defecto");
            return 1;
        }
        
        String selectedText = spinnerTipoBusqueda.getText().toString();
        android.util.Log.d("GET_TYPE_DEBUG", "Texto seleccionado: '" + selectedText + "'");
        android.util.Log.d("GET_TYPE_DEBUG", "Opciones disponibles: " + java.util.Arrays.toString(tiposBusqueda));
        android.util.Log.d("GET_TYPE_DEBUG", "Valores correspondientes: " + java.util.Arrays.toString(valoresTipo));
        
        for (int i = 0; i < tiposBusqueda.length; i++) {
            android.util.Log.d("GET_TYPE_DEBUG", "Comparando '" + selectedText + "' con '" + tiposBusqueda[i] + "'");
            if (tiposBusqueda[i].equals(selectedText)) {
                android.util.Log.d("GET_TYPE_DEBUG", "MATCH encontrado! Devolviendo valor: " + valoresTipo[i]);
                return valoresTipo[i];
            }
        }
        
        android.util.Log.w("GET_TYPE_DEBUG", "NO se encontró match. Devolviendo tipo 1 por defecto");
        return 1; // Por defecto, Comprobante Directo
    }

    private void setupClickListeners() {
        btnBuscar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (txtComprobante.getText().toString().trim().isEmpty()) {
                    Toast.makeText(MainActivity.this, "Ingrese un número de comprobante", Toast.LENGTH_SHORT).show();
                    return;
                }
                buscarComprobante();
                InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        });

        btnGenerateDigital.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateDigitalReceipt();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        } else if (item.getItemId() == R.id.action_reports) {
            openReports();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean isUserLoggedIn() {
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);
        long loginTime = sharedPreferences.getLong("loginTime", 0);
        long currentTime = System.currentTimeMillis();
        
        // Sesión válida por 24 horas
        long sessionDuration = 24 * 60 * 60 * 1000;
        
        return isLoggedIn && (currentTime - loginTime) < sessionDuration;
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Está seguro que desea cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    // Usar SessionManager para limpieza selectiva
                    SessionManager.clearSessionDataOnly(this);
                    navigateToLogin();
                })
                .setNegativeButton("No", null)
                .show();
    }
    
    private void openReports() {
        Intent intent = new Intent(MainActivity.this, ReportsActivity.class);
        startActivity(intent);
    }

    // Constante para request code
    private static final int REQUEST_CODE_RECEIPT = 3001;
    
    private void generateDigitalReceipt() {
        if (miComprobante == null || itemsComprobante == null || itemsComprobante.isEmpty()) {
            Toast.makeText(this, "No hay comprobante para generar", Toast.LENGTH_SHORT).show();
            return;
        }

        // LOGGING DETALLADO PARA DEBUG DEL DOCUMENTO DEL CLIENTE
        android.util.Log.d("MAIN_DEBUG", "=== ENVIANDO DATOS A RECEIPTACTIVITY ===");
        android.util.Log.d("MAIN_DEBUG", "miComprobante.getDocumentoIdentidad(): " + miComprobante.getDocumentoIdentidad());
        
        // Convertir los objetos a JSON para pasarlos a la actividad
        String comprobanteJson = gson.toJson(miComprobante);
        String itemsJson = gson.toJson(itemsComprobante);
        
        android.util.Log.d("MAIN_DEBUG", "JSON del comprobante: " + comprobanteJson);
        android.util.Log.d("MAIN_DEBUG", "=== FIN ENVÍO DATOS ===");
        
        // Crear intent para abrir la actividad de recibo
        Intent intent = new Intent(MainActivity.this.peekAvailableContext(), ReceiptActivity.class);
        intent.putExtra("comprobante", comprobanteJson);
        intent.putExtra("items", itemsJson);
        startActivityForResult(intent, REQUEST_CODE_RECEIPT);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_RECEIPT) {
            // El usuario regresó de ReceiptActivity
            // Limpiar formularios independientemente del resultado
            clearSearchForm();
        }
    }
    
    private void clearSearchForm() {
        // Limpiar campo de búsqueda
        txtComprobante.setText("");
        
        // Resetear dropdown de tipo de búsqueda al valor por defecto
        spinnerTipoBusqueda.setText(tiposBusqueda[0], false);
        
        // Limpiar datos del comprobante
        txtCliente.setText("");
        txtVendedor.setText("");
        txtFechaEmision.setText("");
        txtFechaVencimiento.setText("");
        txtDias.setText("");
        txtSaldo.setText("");
        txtTotal.setText("");
        
        // Limpiar lista de items
        if (rvDetalle != null && rvDetalle.getAdapter() != null) {
            itemsComprobante = new ArrayList<>();
            adaptadorItemComprobante adaItemComprobante = new adaptadorItemComprobante(itemsComprobante, getApplicationContext());
            rvDetalle.setAdapter(adaItemComprobante);
            adaItemComprobante.notifyDataSetChanged();
        }
        
        // Ocultar botón de generar recibo
        updateButtonState(false);
        
        // Limpiar variables
        miComprobante = null;
        itemsComprobante = null;
        
        Toast.makeText(this, "Formulario limpiado", Toast.LENGTH_SHORT).show();
    }

    private void buscarComprobante() {
        android.util.Log.d("SEARCH_DEBUG", "=== INICIANDO BÚSQUEDA ====");
        
        String numero = txtComprobante.getText().toString().trim();
        android.util.Log.d("SEARCH_DEBUG", "Número de comprobante ingresado: '" + numero + "'");
        android.util.Log.d("SEARCH_DEBUG", "Longitud del número: " + numero.length());
        
        if (numero.isEmpty()) {
            android.util.Log.e("SEARCH_DEBUG", "ERROR: Número de comprobante está vacío!");
            mostrarAlerta("Debe ingresar un número de comprobante", "Aviso");
            return;
        }
        
        mostrarProgressBar();
        updateButtonState(false);
        
        int tipoSeleccionado = getSelectedSearchType();
        android.util.Log.d("API_REQUEST", "=== DETALLES DE LA PETICIÓN ====");
        android.util.Log.d("API_REQUEST", "Número: " + numero);
        android.util.Log.d("API_REQUEST", "Tipo seleccionado: " + tipoSeleccionado + " (" + (tipoSeleccionado == 1 ? "Comprobante Directo" : "Consolidado de Carga") + ")");
        android.util.Log.d("API_REQUEST", "=== ENVIANDO PETICIÓN ====");
        
        ApiService.buscarComprobante(numero, tipoSeleccionado, new ApiService.ApiCallback<List<ComprobanteResponse>>() {
            @Override
            public void onSuccess(List<ComprobanteResponse> response) {
                alertDialog.dismiss();
                
                if (response != null && !response.isEmpty()) {
                    ComprobanteResponse comprobanteResponse = response.get(0);
                    android.util.Log.d("API_RESPONSE", "Comprobantes encontrados: " + response.size());
                    android.util.Log.d("API_RESPONSE", "Usando primer comprobante: " + comprobanteResponse.getNumCp());
                    
                    // Logging detallado del documento después del parseo JSON
                    android.util.Log.d("DOCUMENTO_DEBUG", "Después del parseo JSON:");
                    android.util.Log.d("DOCUMENTO_DEBUG", "ComprobanteResponse no es null");
                    android.util.Log.d("DOCUMENTO_DEBUG", "Documento desde API: '" + comprobanteResponse.getDocumentoIdentidad() + "'");
                    android.util.Log.d("DOCUMENTO_DEBUG", "Nombre cliente desde API: '" + comprobanteResponse.getNombreCliente() + "'");
                    
                    // Convertir a cabeceraComprobante para compatibilidad
                    android.util.Log.d("MAIN_DEBUG", "=== CONVERSIÓN DE COMPROBANTE ===");
                    android.util.Log.d("MAIN_DEBUG", "ComprobanteResponse.getDocumentoIdentidad(): " + comprobanteResponse.getDocumentoIdentidad());
                    
                    miComprobante = comprobanteResponse.toCabeceraComprobante();
                    
                    android.util.Log.d("MAIN_DEBUG", "CabeceraComprobante.getDocumentoIdentidad(): " + miComprobante.getDocumentoIdentidad());
                    android.util.Log.d("MAIN_DEBUG", "=== FIN CONVERSIÓN ===");
                    
                    // Actualizar UI
                    txtCliente.setText(miComprobante.getNombreCliente());
                    txtVendedor.setText(miComprobante.getNombreResponsable());
                    txtFechaEmision.setText(miComprobante.getFecha());
                    txtFechaVencimiento.setText(miComprobante.getFechaVencimiento());
                    txtDias.setText(miComprobante.getDias() != null ? miComprobante.getDias().toString() : "0");
                    txtSaldo.setText(miComprobante.getSaldo() != null ? miComprobante.getSaldo().toString() : "0.00");
                    txtTotal.setText(miComprobante.getTotal() != null ? miComprobante.getTotal().toString() : "0.00");
                    
                    // Buscar detalle del comprobante usando ApiService
                    buscarDetalleComprobante();
                } else {
                    mostrarAlerta("No se encontraron comprobantes con el número especificado.", "Aviso");
                }
            }
            
            @Override
            public void onError(String error) {
                alertDialog.dismiss();
                android.util.Log.e("API_ERROR", "Error en búsqueda: " + error);
                mostrarAlerta(error, "Error de Conexión");
            }
        });
    }
    
    private void buscarDetalleComprobante() {
        String numeroComprobante = txtComprobante.getText().toString().trim();
        
        ApiService.buscarDetalleComprobante(numeroComprobante, new ApiService.ApiCallback<List<itemComprobante>>() {
            @Override
            public void onSuccess(List<itemComprobante> response) {
                alertDialog.dismiss();
                
                // Asignar la lista de items (puede estar vacía)
                itemsComprobante = response != null ? response : new ArrayList<>();
                
                android.util.Log.d("API_DETALLE", "Número de items recibidos: " + itemsComprobante.size());
                
                // Configurar RecyclerView con los items (puede estar vacío)
                rvDetalle.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
                adaptadorItemComprobante adaItemComprobante = new adaptadorItemComprobante(itemsComprobante, getApplicationContext());
                rvDetalle.setAdapter(adaItemComprobante);
                adaItemComprobante.notifyDataSetChanged();
                
                // Mostrar botón de generar PDF después de cargar los datos
                updateButtonState(true);
            }
            
            @Override
            public void onError(String error) {
                alertDialog.dismiss();
                android.util.Log.e("API_DETALLE_ERROR", "Error al obtener detalle: " + error);
                
                // En caso de error, crear lista vacía para evitar crashes
                itemsComprobante = new ArrayList<>();
                
                // Configurar RecyclerView con lista vacía
                rvDetalle.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
                adaptadorItemComprobante adaItemComprobante = new adaptadorItemComprobante(itemsComprobante, getApplicationContext());
                rvDetalle.setAdapter(adaItemComprobante);
                adaItemComprobante.notifyDataSetChanged();
                
                // Mostrar botón de generar PDF después de cargar los datos
                updateButtonState(true);
                
                // Mostrar alerta solo si es un error real de conexión
                if (error.contains("Error de conexión") || error.contains("Error inesperado")) {
                    mostrarAlerta(error, "Error de Conexión");
                }
            }
        });
    }



    private void mostrarAlerta(String mensaje, String tipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(tipo);
        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", null);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }

    private void mostrarProgressBar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View progress = getLayoutInflater().inflate(R.layout.progressbar, null);
        builder.setView(progress);
        builder.setCancelable(false);
        alertDialog = builder.create();
        alertDialog.show();
    }
    
    // Métodos de utilidad de base de datos eliminados - ya no usamos SQLite
    
    /**
     * Actualiza el estado visual del botón de generar recibo digital
     * @param isActive true si hay datos cargados (activo), false si no hay datos (inactivo)
     */
    private void updateButtonState(boolean isActive) {
        if (btnGenerateDigital != null) {
            // El botón siempre está visible
            btnGenerateDigital.setVisibility(View.VISIBLE);
            btnGenerateDigital.setEnabled(true); // Siempre habilitado para permitir click
            
            if (isActive) {
                // Estado activo: color naranja brillante
                btnGenerateDigital.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_active));
                btnGenerateDigital.setText("Generar Recibo Digital");
            } else {
                // Estado inactivo: color naranja opaco
                btnGenerateDigital.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_inactive));
                btnGenerateDigital.setText("Generar Recibo Digital");
            }
        }
    }
}
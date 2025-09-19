package com.sales.miscomprobantes;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ReportsActivity extends AppCompatActivity {
    
    private TextInputEditText txtFechaInicio, txtFechaFin;
    private MaterialButton btnFiltrar, btnLimpiar;
    private RecyclerView rvReportes;
    private TextView txtTotalRecibos, txtMontoTotal, txtNoData;
    
    private RecibosAdapter recibosAdapter;
    private List<ReciboDigitalItem> listaRecibos;
    private SharedPreferences userPrefs;
    
    private Calendar calendarInicio, calendarFin;
    private SimpleDateFormat dateFormat;
    
    private FirebaseManager firebaseManager;
    private FirebaseManager.UserData currentUserData;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        
        // Configurar título y botón de retroceso
        Objects.requireNonNull(getSupportActionBar()).setTitle("Reportes de Recibos");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // Inicializar SharedPreferences
        userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        
        // Inicializar Firebase
        firebaseManager = FirebaseManager.getInstance();
        
        // Inicializar vistas
        initializeViews();
        
        // Configurar RecyclerView
        setupRecyclerView();
        
        // Configurar listeners
        setupListeners();
        
        // Inicializar fechas
        initializeDates();
        
        // Cargar datos del usuario desde Firebase
        loadUserDataFromFirebase();
        
        // Cargar datos iniciales (últimos 30 días)
        loadInitialData();
    }
    
    private void initializeViews() {
        txtFechaInicio = findViewById(R.id.txtFechaInicio);
        txtFechaFin = findViewById(R.id.txtFechaFin);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        rvReportes = findViewById(R.id.rvReportes);
        txtTotalRecibos = findViewById(R.id.txtTotalRecibos);
        txtMontoTotal = findViewById(R.id.txtMontoTotal);
        txtNoData = findViewById(R.id.txtNoData);
    }
    
    private void setupRecyclerView() {
        listaRecibos = new ArrayList<>();
        recibosAdapter = new RecibosAdapter(listaRecibos, this);
        rvReportes.setLayoutManager(new LinearLayoutManager(this));
        rvReportes.setAdapter(recibosAdapter);
        
        // Configurar listener para el botón compartir de cada item
        recibosAdapter.setOnCompartirClickListener(this::compartirReciboDesdeReportes);
    }
    
    private void setupListeners() {
        // Listener para fecha inicio
        txtFechaInicio.setOnClickListener(v -> showDatePickerInicio());
        
        // Listener para fecha fin
        txtFechaFin.setOnClickListener(v -> showDatePickerFin());
        
        // Listener para botón filtrar
        btnFiltrar.setOnClickListener(v -> aplicarFiltros());
        
        // Listener para botón limpiar
        btnLimpiar.setOnClickListener(v -> limpiarFiltros());
    }
    
    private void initializeDates() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        calendarInicio = Calendar.getInstance();
        calendarFin = Calendar.getInstance();
        
        // Establecer fecha fin como hoy
        calendarFin.setTimeInMillis(System.currentTimeMillis());
        
        // Establecer fecha inicio como hace 30 días
        calendarInicio.setTimeInMillis(System.currentTimeMillis());
        calendarInicio.add(Calendar.DAY_OF_MONTH, -30);
        
        // Mostrar fechas en los campos
        updateDateFields();
    }
    
    private void updateDateFields() {
        txtFechaInicio.setText(dateFormat.format(calendarInicio.getTime()));
        txtFechaFin.setText(dateFormat.format(calendarFin.getTime()));
    }
    
    private void showDatePickerInicio() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendarInicio.set(Calendar.YEAR, year);
                calendarInicio.set(Calendar.MONTH, month);
                calendarInicio.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                txtFechaInicio.setText(dateFormat.format(calendarInicio.getTime()));
            },
            calendarInicio.get(Calendar.YEAR),
            calendarInicio.get(Calendar.MONTH),
            calendarInicio.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
    
    private void showDatePickerFin() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendarFin.set(Calendar.YEAR, year);
                calendarFin.set(Calendar.MONTH, month);
                calendarFin.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                txtFechaFin.setText(dateFormat.format(calendarFin.getTime()));
            },
            calendarFin.get(Calendar.YEAR),
            calendarFin.get(Calendar.MONTH),
            calendarFin.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }
    
    private void loadInitialData() {
        aplicarFiltros();
    }
    
    private void aplicarFiltros() {
        // Validar fechas
        if (calendarInicio.after(calendarFin)) {
            Toast.makeText(this, "La fecha de inicio no puede ser mayor a la fecha fin", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Obtener ID del usuario desde SharedPreferences
        int idVendedor = getUserIdFromDatabase();
        if (idVendedor == -1) {
            Toast.makeText(this, "Error: No se pudo obtener el ID del usuario", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Mostrar indicador de carga
        mostrarCargando(true);
        
        // Obtener fechas en formato string con horas para incluir el día completo
        String fechaInicio = dateFormat.format(calendarInicio.getTime()) + " 00:00:00";
        String fechaFin = dateFormat.format(calendarFin.getTime()) + " 23:59:59";
        
        // DEBUG: Log de las fechas que se enviarán a la API
        android.util.Log.d("REPORTS_DEBUG", "Fecha inicio enviada: " + fechaInicio);
        android.util.Log.d("REPORTS_DEBUG", "Fecha fin enviada: " + fechaFin);
        
        // Llamar a la API
        ApiService.obtenerRecibosPorUsuario(idVendedor, fechaInicio, fechaFin, new ApiService.ApiCallback<RecibosListResponse>() {
            @Override
            public void onSuccess(RecibosListResponse response) {
                runOnUiThread(() -> {
                    mostrarCargando(false);
                    
                    // DEBUG: Log completo de la respuesta
                    android.util.Log.d("REPORTS_DEBUG", "Response completa: " + response.toString());
                    android.util.Log.d("REPORTS_DEBUG", "HTTP Success: " + response.isHttpSuccess());
                    android.util.Log.d("REPORTS_DEBUG", "API Success: " + response.isSuccess());
                    
                    if (response.isHttpSuccess() && response.isSuccess()) {
                        // DEBUG: Log de los datos recibidos
                        if (response.getData() != null) {
                            android.util.Log.d("REPORTS_DEBUG", "Cantidad de recibos recibidos: " + response.getData().size());
                            for (int i = 0; i < response.getData().size(); i++) {
                                ReciboDigitalItem recibo = response.getData().get(i);
                                android.util.Log.d("REPORTS_DEBUG", "Recibo " + i + ": " + recibo.toString());
                            }
                        } else {
                            android.util.Log.w("REPORTS_DEBUG", "Los datos de respuesta son null");
                        }
                        
                        // Éxito
                        actualizarListaRecibos(response.getData());
                        actualizarEstadisticas(response.getData());
                    } else {
                        // Error en la respuesta
                        android.util.Log.e("REPORTS_DEBUG", "Error en respuesta: " + response.getMessage());
                        Toast.makeText(ReportsActivity.this, "Error: " + response.getMessage(), Toast.LENGTH_LONG).show();
                        mostrarSinDatos();
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    mostrarCargando(false);
                    Toast.makeText(ReportsActivity.this, "Error de conexión: " + error, Toast.LENGTH_LONG).show();
                    mostrarSinDatos();
                });
            }
        });
    }
    
    private void limpiarFiltros() {
        // Restablecer fechas a los últimos 30 días
        initializeDates();
        
        // Aplicar filtros con las nuevas fechas
        aplicarFiltros();
    }
    
    private void actualizarListaRecibos(List<ReciboDigitalItem> recibos) {
        android.util.Log.d("REPORTS_DEBUG", "actualizarListaRecibos - Recibos recibidos: " + (recibos != null ? recibos.size() : "null"));
        
        if (recibos != null && !recibos.isEmpty()) {
            android.util.Log.d("REPORTS_DEBUG", "Limpiando lista actual (tamaño: " + listaRecibos.size() + ")");
            listaRecibos.clear();
            
            android.util.Log.d("REPORTS_DEBUG", "Agregando " + recibos.size() + " recibos a la lista");
            listaRecibos.addAll(recibos);
            
            android.util.Log.d("REPORTS_DEBUG", "Lista actualizada, nuevo tamaño: " + listaRecibos.size());
            recibosAdapter.notifyDataSetChanged();
            
            // Mostrar lista y ocultar mensaje de sin datos
            rvReportes.setVisibility(View.VISIBLE);
            txtNoData.setVisibility(View.GONE);
            
            android.util.Log.d("REPORTS_DEBUG", "RecyclerView visible, mensaje de sin datos oculto");
        } else {
            android.util.Log.w("REPORTS_DEBUG", "Lista de recibos vacía o null, mostrando sin datos");
            mostrarSinDatos();
        }
    }
    
    private void actualizarEstadisticas(List<ReciboDigitalItem> recibos) {
        if (recibos != null && !recibos.isEmpty()) {
            int totalRecibos = recibos.size();
            double montoTotal = 0.0;
            
            for (ReciboDigitalItem recibo : recibos) {
                montoTotal += recibo.getMontoPagado();
            }
            
            txtTotalRecibos.setText(String.format(Locale.getDefault(), "Total: %d recibos", totalRecibos));
            txtMontoTotal.setText(String.format(Locale.getDefault(), "Monto Total: S/ %.2f", montoTotal));
        } else {
            txtTotalRecibos.setText("Total: 0 recibos");
            txtMontoTotal.setText("Monto Total: S/ 0.00");
        }
    }
    
    private void mostrarSinDatos() {
        listaRecibos.clear();
        recibosAdapter.notifyDataSetChanged();
        
        rvReportes.setVisibility(View.GONE);
        txtNoData.setVisibility(View.VISIBLE);
        
        actualizarEstadisticas(null);
    }
    
    private void mostrarCargando(boolean mostrar) {
        btnFiltrar.setEnabled(!mostrar);
        btnFiltrar.setText(mostrar ? "Cargando..." : "Filtrar");
    }
    
    /**
     * Método para compartir un recibo desde la lista de reportes
     */
    private void compartirReciboDesdeReportes(ReciboDigitalItem recibo) {
        try {
            // Generar PDF del recibo seleccionado
            File pdfFile = generatePdfFromRecibo(recibo);
            
            // Verificar que el archivo se creó correctamente
            if (!pdfFile.exists()) {
                Toast.makeText(this, "Error: No se pudo crear el archivo PDF", Toast.LENGTH_LONG).show();
                return;
            }
            
            // Compartir el PDF
            Uri pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
            
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            shareIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Recibo Digital #" + recibo.getNumeroRecibo());
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto el recibo digital para el cliente: " + recibo.getClienteNombre());
            
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            shareIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            shareIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            
            startActivity(Intent.createChooser(shareIntent, "Compartir Recibo Digital"));
            
        } catch (Exception e) {
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            android.util.Log.e("REPORTS_PDF", "Error al generar PDF desde reportes", e);
        }
    }
    
    /**
     * Genera un PDF a partir de los datos de un recibo usando el MISMO diseño que el método original
     */
    private File generatePdfFromRecibo(ReciboDigitalItem recibo) throws IOException {
        // Crear documento PDF
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        
        // Dibujar el contenido en el PDF
        android.graphics.Canvas canvas = page.getCanvas();
        android.graphics.Paint paint = new android.graphics.Paint();
        android.graphics.Paint linePaint = new android.graphics.Paint();
        
        // Configurar estilos
        paint.setColor(android.graphics.Color.BLACK);
        paint.setTextSize(10);
        linePaint.setStyle(android.graphics.Paint.Style.STROKE);
        linePaint.setColor(android.graphics.Color.BLACK);
        linePaint.setStrokeWidth(1);
        
        // === LOGO EN ESQUINA SUPERIOR IZQUIERDA ===
        // Cargar logo real desde drawable
        try {
            android.graphics.drawable.Drawable logoDrawable = getResources().getDrawable(R.drawable.logo_san_juan, null);
            if (logoDrawable != null) {
                // Convertir drawable a bitmap
                android.graphics.Bitmap logoBitmap;
                if (logoDrawable instanceof android.graphics.drawable.BitmapDrawable) {
                    logoBitmap = ((android.graphics.drawable.BitmapDrawable) logoDrawable).getBitmap();
                } else {
                    logoBitmap = android.graphics.Bitmap.createBitmap(logoDrawable.getIntrinsicWidth(), 
                        logoDrawable.getIntrinsicHeight(), android.graphics.Bitmap.Config.ARGB_8888);
                    android.graphics.Canvas logoCanvas = new android.graphics.Canvas(logoBitmap);
                    logoDrawable.setBounds(0, 0, logoCanvas.getWidth(), logoCanvas.getHeight());
                    logoDrawable.draw(logoCanvas);
                }
                
                // Escalar y dibujar el logo (100x80 píxeles)
                android.graphics.Bitmap scaledLogo = android.graphics.Bitmap.createScaledBitmap(logoBitmap, 100, 80, true);
                android.graphics.Rect logoRect = new android.graphics.Rect(50, 40, 150, 120);
                canvas.drawBitmap(scaledLogo, null, logoRect, paint);
                
                // Liberar memoria
                if (scaledLogo != logoBitmap) {
                    scaledLogo.recycle();
                }
            }
        } catch (Exception e) {
            android.util.Log.e("PDF_DEBUG", "Error cargando logo: " + e.getMessage());
            // Fallback: dibujar logo simple si falla la carga
            paint.setColor(android.graphics.Color.BLACK);
            paint.setTextSize(12);
            paint.setFakeBoldText(true);
            canvas.drawText("SAN JUAN", 75, 85, paint);
        }
        
        // === INFORMACIÓN DE LA EMPRESA (CENTRO) ===
        paint.setColor(android.graphics.Color.BLACK);
        paint.setTextSize(16);
        paint.setFakeBoldText(true);
        
        // Centrar el nombre de la empresa
        String empresaNombre = "COMERCIALIZADORA SAN JUAN SAC";
        float empresaWidth = paint.measureText(empresaNombre);
        float empresaX = (595 - empresaWidth) / 2; // Centrar en el ancho de la página
        canvas.drawText(empresaNombre, empresaX, 50, paint);
        
        paint.setTextSize(10);
        paint.setFakeBoldText(false);
        
        // Centrar la dirección
        String direccion = "Av. Augusto Freyre N°737";
        float direccionWidth = paint.measureText(direccion);
        float direccionX = (595 - direccionWidth) / 2;
        canvas.drawText(direccion, direccionX, 70, paint);
        
        // Centrar la ubicación
        String ubicacion = "IQUITOS - PERÚ";
        float ubicacionWidth = paint.measureText(ubicacion);
        float ubicacionX = (595 - ubicacionWidth) / 2;
        canvas.drawText(ubicacion, ubicacionX, 85, paint);
        
        // === MONTO ENCIMA DEL NÚMERO CORRELATIVO ===
        paint.setTextSize(12);
        paint.setFakeBoldText(true);
        String montoTexto = "Por S/ " + String.format(Locale.getDefault(), "%.2f", recibo.getMontoPagado());
        canvas.drawText(montoTexto, 480, 110, paint);
        
        // === TÍTULO Y NÚMERO DE RECIBO ===
        paint.setTextSize(16);
        paint.setFakeBoldText(true);
        canvas.drawText("RECIBO DE COBRANZA", 220, 130, paint);
        
        paint.setTextSize(14);
        canvas.drawText("N°. " + recibo.getNumeroRecibo(), 480, 130, paint);
        
        // === CAMPOS PRINCIPALES ===
        int y = 180;
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        
        // Recibí de: (incluir documento del cliente si está disponible)
        canvas.drawText("Recibí de:", 120, y, paint);
        String clienteInfo = recibo.getClienteNombre();
        if (recibo.getClienteDocumento() != null && !recibo.getClienteDocumento().trim().isEmpty()) {
            clienteInfo += " - DNI: " + recibo.getClienteDocumento();
        }
        canvas.drawText(clienteInfo, 220, y, paint);
        y += 25;
        
        // La cantidad de:
        String montoEnLetras = convertirNumeroALetras(recibo.getMontoPagado());
        canvas.drawText("La cantidad de:", 120, y, paint);
        canvas.drawText(montoEnLetras, 220, y, paint);
        y += 25;
        
        // Por Concepto de:
        String concepto = "amortizacion".equals(recibo.getTipoPago()) ? "Amortización" : "Cancelación";
        canvas.drawText("Por Concepto de:", 120, y, paint);
        canvas.drawText(concepto, 250, y, paint);
        y += 25;
        
        // Tipo de Pago:
        canvas.drawText("Tipo de Pago:", 120, y, paint);
        canvas.drawText(recibo.getMetodoPago(), 250, y, paint);
        y += 25;
        
        // Número de Cheque (si aplica):
        if (recibo.getNumeroCheque() != null && !recibo.getNumeroCheque().isEmpty()) {
            canvas.drawText("Número de Cheque:", 120, y, paint);
            canvas.drawText(recibo.getNumeroCheque(), 250, y, paint);
            y += 25;
        }
        
        // Número de Cuenta (si aplica):
        if (recibo.getNumeroCuenta() != null && !recibo.getNumeroCuenta().isEmpty()) {
            canvas.drawText("Número de Cuenta:", 120, y, paint);
            canvas.drawText(recibo.getNumeroCuenta(), 250, y, paint);
            y += 25;
        }
        
        y += 20;
        
        // === INFORMACIÓN DE BOLETA/FACTURA/SALDO (SIN TABLA) ===
        paint.setTextSize(10);
        
        // Boleta
        canvas.drawText("N°. Boleta:", 120, y, paint);
        canvas.drawText(recibo.getNumeroComprobante(), 200, y, paint);
        y += 20;
        
        // Factura (línea vacía como en el modelo)
        canvas.drawText("N°. Factura:", 120, y, paint);
        y += 20;
        
        // Saldo
        canvas.drawText("Saldo:", 120, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "%.2f", recibo.getSaldoTotal()), 200, y, paint);
        y += 20;
        
        // Saldo Restante (calcular basado en el tipo de pago)
        double saldoRestante = 0.0;
        if ("cancelacion".equals(recibo.getTipoPago())) {
            saldoRestante = 0.0; // Si es cancelación, saldo restante es 0
        } else {
            // Si es amortización, calcular: Saldo Total - Monto Pagado
            saldoRestante = recibo.getSaldoTotal() - recibo.getMontoPagado();
            if (saldoRestante < 0) saldoRestante = 0.0; // Evitar valores negativos
        }
        canvas.drawText("Saldo Restante:", 120, y, paint);
        canvas.drawText(String.format(Locale.getDefault(), "%.2f", saldoRestante), 200, y, paint);
        y += 40;
        
        // === INFORMACIÓN DEL GENERADOR ===
        paint.setTextSize(9);
        canvas.drawText("Generado por:", 120, y, paint);
        canvas.drawText(recibo.getVendedorNombre() != null ? recibo.getVendedorNombre() : "Usuario", 200, y, paint);
        y += 15;
        
        canvas.drawText("Código: " + (recibo.getVendedorCodigo() != null ? recibo.getVendedorCodigo() : "000"), 200, y, paint);
        y += 15;
        
        canvas.drawText("DNI: " + (recibo.getVendedorDni() != null ? recibo.getVendedorDni() : "00000000"), 200, y, paint);
        y += 15;
        
        canvas.drawText("Fecha: " + formatearFechaParaPDF(recibo.getFechaGeneracion()), 200, y, paint);
        
        y += 40;
        
        // === FIRMAS AL FINAL ===
        // Decodificar y dibujar firmas Base64 si están disponibles
        boolean firmaVendedorDibujada = false;
        boolean firmaClienteDibujada = false;
        
        // Firma del Vendedor
        if (recibo.getFirmaVendedor() != null && !recibo.getFirmaVendedor().isEmpty()) {
            try {
                byte[] decodedBytes = android.util.Base64.decode(recibo.getFirmaVendedor(), android.util.Base64.DEFAULT);
                android.graphics.Bitmap firmaBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                if (firmaBitmap != null) {
                    // Escalar la firma para que quepa en el espacio designado
                    android.graphics.Bitmap scaledFirma = android.graphics.Bitmap.createScaledBitmap(firmaBitmap, 200, 60, true);
                    android.graphics.Rect firmaRect = new android.graphics.Rect(80, y + 10, 280, y + 70);
                    canvas.drawBitmap(scaledFirma, null, firmaRect, paint);
                    firmaVendedorDibujada = true;
                    
                    // Liberar memoria
                    if (scaledFirma != firmaBitmap) {
                        scaledFirma.recycle();
                    }
                    firmaBitmap.recycle();
                }
            } catch (Exception e) {
                android.util.Log.e("PDF_DEBUG", "Error decodificando firma del vendedor: " + e.getMessage());
            }
        }
        
        // Si no se pudo dibujar la firma del vendedor, dibujar línea vacía
        if (!firmaVendedorDibujada) {
            canvas.drawLine(80, y + 70, 280, y + 70, linePaint);
        }
        canvas.drawText("Firma del Vendedor", 150, y + 85, paint);
        
        // Firma del Cliente
        if (recibo.getFirmaCliente() != null && !recibo.getFirmaCliente().isEmpty()) {
            try {
                byte[] decodedBytes = android.util.Base64.decode(recibo.getFirmaCliente(), android.util.Base64.DEFAULT);
                android.graphics.Bitmap firmaBitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                if (firmaBitmap != null) {
                    // Escalar la firma para que quepa en el espacio designado
                    android.graphics.Bitmap scaledFirma = android.graphics.Bitmap.createScaledBitmap(firmaBitmap, 200, 60, true);
                    android.graphics.Rect firmaRect = new android.graphics.Rect(320, y + 10, 520, y + 70);
                    canvas.drawBitmap(scaledFirma, null, firmaRect, paint);
                    firmaClienteDibujada = true;
                    
                    // Liberar memoria
                    if (scaledFirma != firmaBitmap) {
                        scaledFirma.recycle();
                    }
                    firmaBitmap.recycle();
                }
            } catch (Exception e) {
                android.util.Log.e("PDF_DEBUG", "Error decodificando firma del cliente: " + e.getMessage());
            }
        }
        
        // Si no se pudo dibujar la firma del cliente, dibujar línea vacía
        if (!firmaClienteDibujada) {
            canvas.drawLine(320, y + 70, 520, y + 70, linePaint);
        }
        canvas.drawText("Firma del Cliente", 390, y + 85, paint);
        
        document.finishPage(page);
        
        // Guardar el PDF
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String pdfName = "Recibo_" + recibo.getNumeroRecibo() + "_" + timeStamp + ".pdf";
        
        File pdfFolder = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Recibos");
        if (!pdfFolder.exists()) {
            pdfFolder.mkdirs();
        }
        
        File pdfFile = new File(pdfFolder, pdfName);
        FileOutputStream fos = new FileOutputStream(pdfFile);
        document.writeTo(fos);
        document.close();
        fos.close();
        
        return pdfFile;
    }
    
    /**
     * Formatea la fecha para mostrar en el PDF
     */
    private String formatearFechaParaPDF(String fechaOriginal) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
            inputFormat.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
            Date fecha = inputFormat.parse(fechaOriginal);
            
            SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            outputFormat.setTimeZone(java.util.TimeZone.getTimeZone("America/Lima"));
            return outputFormat.format(fecha);
        } catch (Exception e) {
            return fechaOriginal;
        }
    }
    
    /**
     * Convierte un número a letras (método copiado del original)
     */
    private String convertirNumeroALetras(Double numero) {
        if (numero == null || numero == 0) return "CERO SOLES";
        
        int parteEntera = numero.intValue();
        int centavos = (int) Math.round((numero - parteEntera) * 100);
        
        String[] unidades = {"", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE"};
        String[] decenas = {"", "", "VEINTE", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"};
        String[] especiales = {"DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE"};
        String[] centenas = {"", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS", "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"};
        
        StringBuilder resultado = new StringBuilder();
        
        if (parteEntera >= 1000) {
            int miles = parteEntera / 1000;
            if (miles == 1) {
                resultado.append("MIL ");
            } else {
                resultado.append(convertirCentenas(miles)).append(" MIL ");
            }
            parteEntera = parteEntera % 1000;
        }
        
        if (parteEntera >= 100) {
            if (parteEntera == 100) {
                resultado.append("CIEN ");
            } else {
                resultado.append(convertirCentenas(parteEntera)).append(" ");
            }
        } else if (parteEntera > 0) {
            resultado.append(convertirDecenas(parteEntera)).append(" ");
        }
        
        if (parteEntera == 1) {
            resultado.append("SOL");
        } else {
            resultado.append("SOLES");
        }
        
        if (centavos > 0) {
            resultado.append(" CON ").append(String.format(Locale.getDefault(), "%02d", centavos)).append("/100");
        }
        
        return resultado.toString().trim();
    }
    
    private String convertirCentenas(int numero) {
        String[] centenas = {"", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS", "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS"};
        
        StringBuilder resultado = new StringBuilder();
        
        if (numero >= 100) {
            resultado.append(centenas[numero / 100]).append(" ");
            numero = numero % 100;
        }
        
        if (numero > 0) {
            resultado.append(convertirDecenas(numero));
        }
        
        return resultado.toString().trim();
    }
    
    private String convertirDecenas(int numero) {
        String[] unidades = {"", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO", "NUEVE"};
        String[] decenas = {"", "", "VEINTE", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA", "OCHENTA", "NOVENTA"};
        String[] especiales = {"DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISÉIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE"};
        
        if (numero >= 10 && numero <= 19) {
            return especiales[numero - 10];
        } else if (numero >= 20) {
            int dec = numero / 10;
            int uni = numero % 10;
            if (uni == 0) {
                return decenas[dec];
            } else {
                return decenas[dec] + " Y " + unidades[uni];
            }
        } else {
            return unidades[numero];
        }
    }
    
    /**
     * Carga los datos del usuario desde Firebase usando el código almacenado en SharedPreferences
     */
    private void loadUserDataFromFirebase() {
        String userCodigo = userPrefs.getString("userCodigo", null);
        String userDni = userPrefs.getString("userDni", null);
        
        if (userCodigo != null && userDni != null) {
            android.util.Log.d("ReportsActivity", "Cargando datos desde Firebase para código: " + userCodigo);
            
            firebaseManager.checkUserExists(userDni, userCodigo, new FirebaseManager.OnUserCheckListener() {
                @Override
                public void onUserExists(FirebaseManager.UserData userData) {
                    runOnUiThread(() -> {
                        currentUserData = userData;
                        android.util.Log.d("ReportsActivity", "Datos del usuario cargados desde Firebase: " + userData.nombre + ", ID: " + userData.userId);
                    });
                }
                
                @Override
                public void onUserNotExists() {
                    android.util.Log.w("ReportsActivity", "Usuario no encontrado en Firebase, usando datos de SharedPreferences como fallback");
                    currentUserData = null;
                }
                
                @Override
                public void onError(String error) {
                    android.util.Log.e("ReportsActivity", "Error al cargar datos desde Firebase: " + error);
                    currentUserData = null;
                }
            });
        } else {
            android.util.Log.w("ReportsActivity", "No hay código de usuario en SharedPreferences");
            currentUserData = null;
        }
    }
    
    /**
     * Obtiene el ID del usuario desde Firebase o SharedPreferences como fallback
     */
    private int getUserIdFromDatabase() {
        if (currentUserData != null) {
            int userId = currentUserData.userId;
            android.util.Log.d("ReportsActivity", "UserId obtenido desde Firebase: " + userId + " (IdPersona)");
            return userId;
        }
        
        // Fallback a SharedPreferences - buscar firebaseUserId primero
        int firebaseUserId = userPrefs.getInt("firebaseUserId", -1);
        if (firebaseUserId != -1) {
            android.util.Log.d("ReportsActivity", "UserId obtenido desde SharedPreferences (firebaseUserId): " + firebaseUserId);
            return firebaseUserId;
        }
        
        // Último recurso: buscar userId tradicional
        int userId = userPrefs.getInt("userId", -1);
        android.util.Log.d("ReportsActivity", "UserId obtenido desde SharedPreferences (userId tradicional): " + userId);
        return userId;
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Ya no necesitamos cerrar DatabaseHelper
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
package com.sales.miscomprobantes;


import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.github.gcacace.signaturepad.views.SignaturePad;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class ReceiptActivity extends AppCompatActivity {

    // Constantes
    private static final int REQUEST_CODE_SHARE = 2001;
    
    // Variables para el nuevo layout
    // Agregar las nuevas variables de clase:
    private TextInputEditText txtNumeroComprobante, txtCliente, txtNumeroRecibo;
    private TextInputEditText txtSaldoTotal, txtSaldoRestante, txtMontoPagar, txtNumeroCheque, txtNumeroCuenta;
    private TextInputLayout tilNumeroCheque, tilNumeroCuenta;
    private TextView txtUsuarioNombre, txtUsuarioCodigo, txtFechaGeneracion;
    private RadioGroup rgTipoDocumento, rgConcepto;
    private RadioButton rbBoleta, rbFactura, rbAmortizacion, rbCancelacion;
    private Spinner spTipoPago;
    private TextInputLayout tilMontoPagar;
    private MaterialButton btnGuardarRecibo, btnFirmas;
    private cabeceraComprobante comprobante;
    private ArrayList<itemComprobante> itemsComprobante;
    private SharedPreferences sharedPreferences;
    
    // Variables para firmas digitales
    private SignaturePad signaturePadVendedor, signaturePadCliente;
    
    // Variable para almacenar el número correlativo generado
    private String numeroCorrelativoGuardado;
    
    // Firebase Manager
    private FirebaseManager firebaseManager;
    
    // Cache de datos del usuario desde Firebase
    private FirebaseManager.UserData currentUserData;
    

    

    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);
        
        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("ReceiptPrefs", MODE_PRIVATE);
        
        // Inicializar Firebase Manager
        firebaseManager = FirebaseManager.getInstance();
        
        // Configurar título y botón de retroceso
        Objects.requireNonNull(getSupportActionBar()).setTitle("Recibo Digital");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        
        // Inicializar vistas
        initializeViews();
        
        // Cargar datos del usuario desde Firebase
        loadUserDataFromFirebase();
        
        // Obtener datos del intent
        String comprobanteJson = getIntent().getStringExtra("comprobante");
        String itemsJson = getIntent().getStringExtra("items");
        
        if (comprobanteJson != null && itemsJson != null) {
            Gson gson = new Gson();
            comprobante = gson.fromJson(comprobanteJson, cabeceraComprobante.class);
            Type type = new TypeToken<ArrayList<itemComprobante>>(){}.getType();
            itemsComprobante = gson.fromJson(itemsJson, type);
            
            // LOGGING DETALLADO PARA DEBUG DEL DOCUMENTO DEL CLIENTE
            android.util.Log.d("DOCUMENTO_DEBUG", "=== DESERIALIZACIÓN JSON EN RECEIPTACTIVITY ===");
            android.util.Log.d("DOCUMENTO_DEBUG", "JSON recibido: " + comprobanteJson);
            android.util.Log.d("DOCUMENTO_DEBUG", "Comprobante no es null: " + (comprobante != null));
            if (comprobante != null) {
                android.util.Log.d("DOCUMENTO_DEBUG", "Después de deserializar JSON:");
                android.util.Log.d("DOCUMENTO_DEBUG", "DocumentoIdentidad: '" + comprobante.getDocumentoIdentidad() + "'");
                android.util.Log.d("DOCUMENTO_DEBUG", "NombreCliente: '" + comprobante.getNombreCliente() + "'");
                android.util.Log.d("DOCUMENTO_DEBUG", "NumCp: '" + comprobante.getNumCp() + "'");
                android.util.Log.d("DOCUMENTO_DEBUG", "Total: " + comprobante.getTotal());
            } else {
                android.util.Log.e("DOCUMENTO_DEBUG", "Comprobante es null después de deserializar JSON");
            }
            android.util.Log.d("DOCUMENTO_DEBUG", "=== FIN DESERIALIZACIÓN RECEIPTACTIVITY ===");
        } else {
            // Crear datos por defecto si no hay datos del intent
            comprobante = new cabeceraComprobante();
            comprobante.setNombreCliente("CLIENTE");
            comprobante.setTotal(0.0);
            comprobante.setFecha(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));
            itemsComprobante = new ArrayList<>();
        }
        
        // Mostrar datos siempre
        displayData();
        
        // Configurar botones
        setupButtons();
    }
    
    private void initializeViews() {
        // Elementos básicos del recibo
        txtNumeroComprobante = findViewById(R.id.txtNumeroComprobante);
        txtCliente = findViewById(R.id.txtCliente);
        txtSaldoTotal = findViewById(R.id.txtSaldoTotal);
        txtSaldoRestante = findViewById(R.id.txtSaldoRestante);
        txtMontoPagar = findViewById(R.id.txtMontoPagar);
        txtNumeroRecibo = findViewById(R.id.txtNumeroRecibo);
        txtNumeroCheque = findViewById(R.id.txtNumeroCheque);
        txtNumeroCuenta = findViewById(R.id.txtNumeroCuenta);
        tilNumeroCheque = findViewById(R.id.tilNumeroCheque);
        tilNumeroCuenta = findViewById(R.id.tilNumeroCuenta);
        
        // Información del usuario
        txtUsuarioNombre = findViewById(R.id.txtUsuarioNombre);
        txtUsuarioCodigo = findViewById(R.id.txtUsuarioCodigo);
        txtFechaGeneracion = findViewById(R.id.txtFechaGeneracion);
        
        // Radio Groups
        rgTipoDocumento = findViewById(R.id.rgTipoDocumento);
        rgConcepto = findViewById(R.id.rgConcepto);
        
        // Radio Buttons
        rbBoleta = findViewById(R.id.rbBoleta);
        rbFactura = findViewById(R.id.rbFactura);
        rbAmortizacion = findViewById(R.id.rbAmortizacion);
        rbCancelacion = findViewById(R.id.rbCancelacion);
        
        // Spinner y otros elementos
        spTipoPago = findViewById(R.id.spTipoPago);
        tilMontoPagar = findViewById(R.id.tilMontoPagar);
        
        // Botones
        btnGuardarRecibo = findViewById(R.id.btnGuardarRecibo);
        btnFirmas = findViewById(R.id.btnFirmas);
        
        // Firmas digitales (solo lectura)
        signaturePadVendedor = findViewById(R.id.signaturePadVendedor);
        signaturePadCliente = findViewById(R.id.signaturePadCliente);
        
        // CRÍTICO: Evitar que los SignaturePad guarden estado automáticamente
        // Esto previene el TransactionTooLargeException
        signaturePadVendedor.setSaveEnabled(false);
        signaturePadCliente.setSaveEnabled(false);
        
        // Configurar spinner de tipo de pago
        setupPaymentTypeSpinner();
        
        // Configurar listeners
        setupFormListeners();
        
        // Configurar listener para el botón de firmas
        setupSignatureButton();
    }
    
    private void setupButtons() {
        // Configurar botón de guardar recibo
        btnGuardarRecibo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateCompleteForm()) {
                    guardarRecibo();
                }
            }
        });
    }
    

    

    
    /**
     * Agrega un método para forzar logout (útil para debugging)
     */
    private void forzarLogout() {
        // Usar SessionManager para limpieza selectiva
        SessionManager.clearSessionDataOnly(this);
        
        android.util.Log.i("AUTH_DEBUG", "Logout forzado ejecutado");
        
        // Regresar a LoginActivity
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    private void generateAndSharePdf() {
        try {
            // Usar el número correlativo ya guardado en la base de datos
            if (numeroCorrelativoGuardado == null) {
                Toast.makeText(this, "Error: No hay número correlativo disponible. Guarde el recibo primero.", Toast.LENGTH_LONG).show();
                return;
            }
            File pdfFile = generatePdf("Recibo_temp", numeroCorrelativoGuardado); // Usar el número ya guardado
            
            // Debug: Verificar información del archivo
            android.util.Log.d("PDF_DEBUG", "Archivo PDF creado en: " + pdfFile.getAbsolutePath());
            android.util.Log.d("PDF_DEBUG", "Archivo existe: " + pdfFile.exists());
            android.util.Log.d("PDF_DEBUG", "Tamaño del archivo: " + pdfFile.length() + " bytes");
            
            // Verificar que el archivo se creó correctamente
            if (!pdfFile.exists()) {
                Toast.makeText(this, "Error: No se pudo crear el archivo PDF", Toast.LENGTH_LONG).show();
                return;
            }
            
            // Compartir el PDF
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            
            try {
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
                android.util.Log.d("PDF_DEBUG", "URI generado: " + uri.toString());
                
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                
                // Agregar múltiples flags de permisos para asegurar acceso
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                shareIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                
                // Usar setClipData para asegurar que los permisos se otorguen correctamente
                android.content.ClipData clipData = android.content.ClipData.newRawUri("PDF", uri);
                shareIntent.setClipData(clipData);
                
                // Verificar que hay aplicaciones que pueden manejar el intent
                if (shareIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(Intent.createChooser(shareIntent, "Compartir Recibo"));
                } else {
                    Toast.makeText(this, "No hay aplicaciones disponibles para compartir PDF", Toast.LENGTH_LONG).show();
                }
            } catch (IllegalArgumentException e) {
                android.util.Log.e("PDF_DEBUG", "Error al generar URI: " + e.getMessage());
                Toast.makeText(this, "Error al generar URI para compartir: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error de permisos: " + e.getMessage() + ". Verifique los permisos de almacenamiento.", Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar el PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error inesperado: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * Genera y comparte PDF, luego navega a ReportsActivity en segundo plano
     */
    private void generateAndSharePdfWithCallback() {
        try {
            // Usar el número correlativo ya guardado en la base de datos
            if (numeroCorrelativoGuardado == null) {
                Toast.makeText(this, "Error: No hay número correlativo disponible. Guarde el recibo primero.", Toast.LENGTH_LONG).show();
                return;
            }
            File pdfFile = generatePdf("Recibo_temp", numeroCorrelativoGuardado);
            
            // Verificar que el archivo se creó correctamente
            if (!pdfFile.exists()) {
                Toast.makeText(this, "Error: No se pudo crear el archivo PDF", Toast.LENGTH_LONG).show();
                return;
            }
            
            // Compartir el PDF
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");
            
            try {
                Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", pdfFile);
                
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Recibo Digital #" + numeroCorrelativoGuardado);
                shareIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto el recibo digital para el cliente: " + Objects.requireNonNull(txtCliente.getText()).toString());
                
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                shareIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                shareIntent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                
                // Usar setClipData para asegurar que los permisos se otorguen correctamente
                android.content.ClipData clipData = android.content.ClipData.newRawUri("PDF", uri);
                shareIntent.setClipData(clipData);
                
                // Mostrar el modal de compartir del sistema
                if (shareIntent.resolveActivity(getPackageManager()) != null) {
                    // Usar startActivityForResult para detectar cuando termina la acción de compartir
                    startActivityForResult(Intent.createChooser(shareIntent, "Compartir Recibo Digital"), REQUEST_CODE_SHARE);
                } else {
                    Toast.makeText(this, "No hay aplicaciones disponibles para compartir PDF", Toast.LENGTH_LONG).show();
                }
                
            } catch (IllegalArgumentException e) {
                android.util.Log.e("PDF_DEBUG", "Error al generar URI: " + e.getMessage());
                Toast.makeText(this, "Error al generar URI para compartir: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al generar PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
    

    
    private File generatePdf(String baseFileName, String numeroCorrelativo) throws IOException {
        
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
        String montoTexto = "Por S/ " + Objects.requireNonNull(txtMontoPagar.getText()).toString();
        canvas.drawText(montoTexto, 480, 110, paint);
        
        // === TÍTULO Y NÚMERO DE RECIBO ===
        paint.setTextSize(16);
        paint.setFakeBoldText(true);
        canvas.drawText("RECIBO DE COBRANZA", 220, 130, paint);
        
        paint.setTextSize(14);
        canvas.drawText("N°. " + numeroCorrelativo, 480, 130, paint);
        
        // === CAMPOS PRINCIPALES ===
        int y = 180;
        paint.setTextSize(11);
        paint.setFakeBoldText(false);
        
        // Recibí de:
        canvas.drawText("Recibí de:", 120, y, paint);
        canvas.drawText(Objects.requireNonNull(txtCliente.getText()).toString(), 220, y, paint);
        y += 25;
        
        // La cantidad de:
        double monto = Double.parseDouble(Objects.requireNonNull(txtMontoPagar.getText()).toString());
        String montoEnLetras = convertirNumeroALetras(monto);
        canvas.drawText("La cantidad de:", 120, y, paint);
        canvas.drawText(montoEnLetras, 220, y, paint); // Más pegado a la izquierda
        y += 25;
        
        // Por Concepto de:
        String concepto = rbAmortizacion.isChecked() ? "Amortización" : "Cancelación";
        canvas.drawText("Por Concepto de:", 120, y, paint);
        canvas.drawText(concepto, 250, y, paint);
        y += 25;
        
        // Tipo de Pago:
        String tipoPago = (String) spTipoPago.getSelectedItem();
        canvas.drawText("Tipo de Pago:", 120, y, paint);
        canvas.drawText(tipoPago, 250, y, paint);
        y += 25;
        
        // Número de Cheque (si aplica):
        if ("Cheque".equals(tipoPago)) {
            canvas.drawText("Número de Cheque:", 120, y, paint);
            canvas.drawText(Objects.requireNonNull(txtNumeroCheque.getText()).toString(), 250, y, paint);
            y += 25;
        }
        
        // Número de Cuenta (si aplica):
        if ("Depósito".equals(tipoPago)) {
            canvas.drawText("Número de Cuenta:", 120, y, paint);
            canvas.drawText(Objects.requireNonNull(txtNumeroCuenta.getText()).toString(), 250, y, paint);
            y += 25;
        }
        
        y += 20;
        
        // === INFORMACIÓN DE BOLETA/FACTURA/SALDO (SIN TABLA) ===
        paint.setTextSize(10);
        
        // Boleta
        canvas.drawText("N°. Boleta:", 120, y, paint);
        String numeroComprobante = Objects.requireNonNull(txtNumeroComprobante.getText()).toString();
        canvas.drawText(numeroComprobante, 200, y, paint);
        y += 20;
        
        // Factura (línea vacía como en el modelo)
        canvas.drawText("N°. Factura:", 120, y, paint);
        y += 20;
        
        // Saldo
        canvas.drawText("Saldo:", 120, y, paint);
        canvas.drawText(Objects.requireNonNull(txtSaldoTotal.getText()).toString(), 200, y, paint);
        y += 20;
        
        // Saldo Restante
        canvas.drawText("Saldo Restante:", 120, y, paint);
        canvas.drawText(Objects.requireNonNull(txtSaldoRestante.getText()).toString(), 200, y, paint);
        y += 40;
        
        // === INFORMACIÓN DEL GENERADOR ===
        paint.setTextSize(9);
        canvas.drawText("Generado por:", 120, y, paint);
        canvas.drawText(txtUsuarioNombre.getText().toString(), 200, y, paint);
        y += 15;
        
        String codigoCompleto = txtUsuarioCodigo.getText().toString();
        String codigoLimpio = codigoCompleto.replace("Código: ", "").split(" \\| ")[0];
        canvas.drawText("Código: " + codigoLimpio, 200, y, paint);
        y += 15;
        
        String dniCompleto = txtUsuarioCodigo.getText().toString();
        if (dniCompleto.contains("|")) {
            String dni = dniCompleto.split(" \\| ")[1].replace("DNI: ", "");
            canvas.drawText("DNI: " + dni, 200, y, paint);
        }
        y += 15;
        
        canvas.drawText("Fecha: " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()), 200, y, paint);
        
        y += 40;
        
        // === FIRMAS AL FINAL ===
        // Firma Vendedor
        // Dibujar firma del vendedor si existe
        if (!signaturePadVendedor.isEmpty()) {
            android.graphics.Bitmap originalBitmapVendedor = signaturePadVendedor.getSignatureBitmap();
            if (originalBitmapVendedor != null) {
                // Escalar bitmap a tamaño más grande para mejor visibilidad (400x200 píxeles)
                android.graphics.Bitmap scaledBitmapVendedor = android.graphics.Bitmap.createScaledBitmap(
                    originalBitmapVendedor, 400, 200, true);
                android.graphics.Rect srcRect = new android.graphics.Rect(0, 0, scaledBitmapVendedor.getWidth(), scaledBitmapVendedor.getHeight());
                // Área de dibujo más grande para la firma del vendedor
                android.graphics.Rect destRect = new android.graphics.Rect(80, y + 10, 280, y + 70);
                canvas.drawBitmap(scaledBitmapVendedor, srcRect, destRect, paint);
                
                // Liberar memoria del bitmap escalado
                if (scaledBitmapVendedor != originalBitmapVendedor) {
                    scaledBitmapVendedor.recycle();
                }
            } else {
                // Línea vacía si el bitmap es null
                canvas.drawLine(80, y + 70, 280, y + 70, linePaint);
            }
        } else {
            // Línea vacía si no hay firma
            canvas.drawLine(80, y + 70, 280, y + 70, linePaint);
        }
        
        // Etiqueta debajo de la firma del vendedor
        canvas.drawText("Firma del Vendedor", 150, y + 85, paint);
        
        // Firma Cliente
        // Dibujar firma del cliente si existe
        if (!signaturePadCliente.isEmpty()) {
            android.graphics.Bitmap originalBitmapCliente = signaturePadCliente.getSignatureBitmap();
            if (originalBitmapCliente != null) {
                // Escalar bitmap a tamaño más grande para mejor visibilidad (400x200 píxeles)
                android.graphics.Bitmap scaledBitmapCliente = android.graphics.Bitmap.createScaledBitmap(
                    originalBitmapCliente, 400, 200, true);
                android.graphics.Rect srcRect = new android.graphics.Rect(0, 0, scaledBitmapCliente.getWidth(), scaledBitmapCliente.getHeight());
                // Área de dibujo más grande para la firma del cliente
                android.graphics.Rect destRect = new android.graphics.Rect(320, y + 10, 520, y + 70);
                canvas.drawBitmap(scaledBitmapCliente, srcRect, destRect, paint);
                
                // Liberar memoria del bitmap escalado
                if (scaledBitmapCliente != originalBitmapCliente) {
                    scaledBitmapCliente.recycle();
                }
            } else {
                // Línea vacía si el bitmap es null
                canvas.drawLine(320, y + 70, 520, y + 70, linePaint);
            }
        } else {
            // Línea vacía si no hay firma
            canvas.drawLine(320, y + 70, 520, y + 70, linePaint);
        }
        
        // Etiqueta debajo de la firma del cliente
        canvas.drawText("Firma del Cliente", 390, y + 85, paint);
        
        document.finishPage(page);
        
        // Guardar el PDF
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String pdfName = baseFileName + "_" + timeStamp + ".pdf";
        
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
    
    // ELIMINAR COMPLETAMENTE EL MÉTODO printReceipt() y todas sus referencias
    private void printReceipt() {
        try {
            // Generar el PDF sin número correlativo (solo para impresión)
            File pdfFile = generatePdf("Recibo_" + comprobante.getNumCp(), "---");
            
            // Imprimir el PDF
            android.print.PrintManager printManager = (android.print.PrintManager) getSystemService(PRINT_SERVICE);
            String jobName = getString(R.string.app_name) + " Documento " + comprobante.getNumCp();
            
            android.print.PrintDocumentAdapter printAdapter = new android.print.PrintDocumentAdapter() {
                @Override
                public void onLayout(android.print.PrintAttributes oldAttributes, android.print.PrintAttributes newAttributes, android.os.CancellationSignal cancellationSignal, android.print.PrintDocumentAdapter.LayoutResultCallback callback, android.os.Bundle extras) {
                    if (cancellationSignal.isCanceled()) {
                        callback.onLayoutCancelled();
                        return;
                    }
                    
                    android.print.PrintDocumentInfo info = new android.print.PrintDocumentInfo.Builder(pdfFile.getName())
                            .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                            .setPageCount(1)
                            .build();
                    
                    callback.onLayoutFinished(info, true);
                }
                
                @Override
                public void onWrite(android.print.PageRange[] pages, android.os.ParcelFileDescriptor destination, android.os.CancellationSignal cancellationSignal, android.print.PrintDocumentAdapter.WriteResultCallback callback) {
                    try {
                        java.io.FileInputStream input = new java.io.FileInputStream(pdfFile);
                        java.io.FileOutputStream output = new java.io.FileOutputStream(destination.getFileDescriptor());
                        
                        byte[] buf = new byte[1024];
                        int bytesRead;
                        
                        while ((bytesRead = input.read(buf)) > 0) {
                            output.write(buf, 0, bytesRead);
                        }
                        
                        callback.onWriteFinished(new android.print.PageRange[]{android.print.PageRange.ALL_PAGES});
                        
                        input.close();
                        output.close();
                        
                    } catch (Exception e) {
                        callback.onWriteFailed(e.getMessage());
                    }
                }
            };
            
            printManager.print(jobName, printAdapter, null);
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al imprimir: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    
    /**
     * Interface para callback de generación de número correlativo
     */
    private interface CorrelativoCallback {
        void onCorrelativoObtenido(String numeroCorrelativo);
        void onError(String error);
    }
    
    /**
     * Genera número correlativo de forma asíncrona para evitar ANR
     */
    private void generateReceiptNumberAsync(CorrelativoCallback callback) {
        android.util.Log.d("CORRELATIVO_DEBUG", "Iniciando generación asíncrona de número correlativo...");
        
        // Intentar obtener número desde el servidor primero
        ApiService.obtenerProximoCorrelativo(new ApiService.ApiCallback<CorrelativoResponse>() {
            @Override
            public void onSuccess(CorrelativoResponse response) {
                runOnUiThread(() -> {
                    if (response.isHttpSuccess() && response.isSuccess() && response.getNumeroCorrelativo() != null) {
                        android.util.Log.d("CORRELATIVO_DEBUG", "Número obtenido del servidor: " + response.getNumeroCorrelativo());
                        callback.onCorrelativoObtenido(response.getNumeroCorrelativo());
                    } else {
                        android.util.Log.w("CORRELATIVO_DEBUG", "Respuesta del servidor no válida, usando fallback local");
                        String numeroLocal = generateLocalReceiptNumber();
                        callback.onCorrelativoObtenido(numeroLocal);
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    android.util.Log.w("CORRELATIVO_DEBUG", "Error al obtener correlativo del servidor: " + error + ", usando fallback local");
                    String numeroLocal = generateLocalReceiptNumber();
                    callback.onCorrelativoObtenido(numeroLocal);
                });
            }
        });
    }
    
    /**
     * Genera número correlativo local como fallback cuando el servidor no responde
     */
    private String generateLocalReceiptNumber() {
        // Usar SharedPreferences globales para toda la aplicación
        SharedPreferences globalPrefs = getSharedPreferences("GlobalReceiptCounter", MODE_PRIVATE);
        
        // Obtener el último número usado globalmente
        int lastNumber = globalPrefs.getInt("global_receipt_number", 0);
        
        // Incrementar para el nuevo recibo
        int newNumber = lastNumber + 1;
        
        // Guardar el nuevo número globalmente
        SharedPreferences.Editor editor = globalPrefs.edit();
        editor.putInt("global_receipt_number", newNumber);
        editor.apply();
        
        // Formatear con ceros a la izquierda (solo números, sin prefijo)
        String localNumber = String.format(Locale.getDefault(), "%03d", newNumber);
        android.util.Log.d("CORRELATIVO_DEBUG", "Número local generado: " + localNumber);
        
        return localNumber;
    }
    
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
            int c = numero / 100;
            if (numero == 100) {
                return "CIEN";
            } else {
                resultado.append(centenas[c]).append(" ");
            }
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
            int d = numero / 10;
            int u = numero % 10;
            if (u == 0) {
                return decenas[d];
            } else {
                return decenas[d] + " Y " + unidades[u];
            }
        } else {
            return unidades[numero];
        }
    }
    
    private void setupPaymentTypeSpinner() {
        String[] tiposPago = {"Seleccionar tipo de pago", "Efectivo", "Cheque", "Depósito"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tiposPago);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipoPago.setAdapter(adapter);
        
        // Listener para mostrar/ocultar campos según el tipo de pago seleccionado
        spTipoPago.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Ocultar todos los campos adicionales primero
                tilNumeroCheque.setVisibility(View.GONE);
                tilNumeroCuenta.setVisibility(View.GONE);
                
                // Limpiar campos
                txtNumeroCheque.setText("");
                txtNumeroCuenta.setText("");
                tilNumeroCheque.setError(null);
                tilNumeroCuenta.setError(null);
                
                String tipoPago = (String) parent.getItemAtPosition(position);
                
                switch (tipoPago) {
                    case "Cheque":
                        tilNumeroCheque.setVisibility(View.VISIBLE);
                        break;
                    case "Depósito":
                        tilNumeroCuenta.setVisibility(View.VISIBLE);
                        break;
                    case "Efectivo":
                        // No se necesitan campos adicionales
                        break;
                }
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No hacer nada
            }
        });
    }
    
    private void setupFormListeners() {
        // Listener para detectar automáticamente el tipo de documento por número de comprobante
        txtNumeroComprobante.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                String numeroComprobante = s.toString().trim();
                if (!numeroComprobante.isEmpty()) {
                    char primeraLetra = numeroComprobante.charAt(0);
                    
                    // Detectar tipo de documento por primera letra
                    if (primeraLetra == 'B' || primeraLetra == 'b') {
                        // Es Boleta
                        rbBoleta.setChecked(true);
                    } else if (primeraLetra == 'F' || primeraLetra == 'f') {
                        // Es Factura
                        rbFactura.setChecked(true);
                    }
                    // Si no es B ni F, no seleccionar nada automáticamente
                }
            }
        });
        
        // Listener para el concepto (Amortización/Cancelación)
        rgConcepto.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbCancelacion) {
                    // Si es cancelación, poner el saldo total y deshabilitar edición
                    txtMontoPagar.setText(Objects.requireNonNull(txtSaldoTotal.getText()).toString());
                    txtMontoPagar.setEnabled(false);
                    // Calcular saldo restante para cancelación (siempre 0.00)
                    calcularSaldoRestante();
                } else if (checkedId == R.id.rbAmortizacion) {
                    // Si es amortización, habilitar edición manual
                    txtMontoPagar.setText("");
                    txtMontoPagar.setEnabled(true);
                    // Calcular saldo restante para amortización
                    calcularSaldoRestante();
                }
            }
        });
        
        // Listener para validar el monto a pagar y calcular saldo restante
        txtMontoPagar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                validateMontoAPagar();
                calcularSaldoRestante();
            }
        });
    }
    
    // Constantes para request codes
    private static final int REQUEST_SIGNATURE_VENDEDOR = 1001;
    private static final int REQUEST_SIGNATURE_CLIENTE = 1002;
    
    private void setupSignatureButton() {
        // Configurar el botón principal de firmas
        btnFirmas.setOnClickListener(v -> {
            showSignatureSelectionDialog();
        });
    }
    
    private void showSignatureSelectionDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Seleccionar Tipo de Firma");
        builder.setMessage("¿Qué tipo de firma desea agregar?");
        
        // Botón para Firma del Vendedor
        builder.setPositiveButton("Firma del Vendedor", (dialog, which) -> {
            android.util.Log.d("SIGNATURE_DEBUG", "Seleccionada firma del vendedor");
            Intent intent = new Intent(this, SignatureActivity.class);
            intent.putExtra(SignatureActivity.EXTRA_SIGNATURE_TYPE, SignatureActivity.TYPE_VENDEDOR);
            startActivityForResult(intent, REQUEST_SIGNATURE_VENDEDOR);
        });
        
        // Botón para Firma del Cliente
        builder.setNeutralButton("Firma del Cliente", (dialog, which) -> {
            android.util.Log.d("SIGNATURE_DEBUG", "Seleccionada firma del cliente");
            Intent intent = new Intent(this, SignatureActivity.class);
            intent.putExtra(SignatureActivity.EXTRA_SIGNATURE_TYPE, SignatureActivity.TYPE_CLIENTE);
            startActivityForResult(intent, REQUEST_SIGNATURE_CLIENTE);
        });
        
        // Botón para cancelar
        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });
        
        builder.show();
    }
    
    private void validateMontoAPagar() {
        String montoStr = Objects.requireNonNull(txtMontoPagar.getText()).toString().trim();
        String saldoStr = Objects.requireNonNull(txtSaldoTotal.getText()).toString().trim();
        
        if (!montoStr.isEmpty() && !saldoStr.isEmpty()) {
            try {
                double monto = Double.parseDouble(montoStr);
                double saldo = Double.parseDouble(saldoStr);
                
                if (monto > saldo) {
                    tilMontoPagar.setError("El monto no puede ser mayor al saldo total");
                } else if (monto <= 0) {
                    tilMontoPagar.setError("El monto debe ser mayor a cero");
                } else {
                    tilMontoPagar.setError(null);
                }
            } catch (NumberFormatException e) {
                tilMontoPagar.setError("Ingrese un monto válido");
            }
        }
    }
    
    /**
     * Calcula y actualiza el saldo restante según el tipo de concepto
     */
    private void calcularSaldoRestante() {
        try {
            String saldoStr = Objects.requireNonNull(txtSaldoTotal.getText()).toString().trim();
            String montoStr = Objects.requireNonNull(txtMontoPagar.getText()).toString().trim();
            
            if (!saldoStr.isEmpty()) {
                double saldoTotal = Double.parseDouble(saldoStr);
                double saldoRestante = 0.0;
                
                if (rbCancelacion.isChecked()) {
                    // Si es cancelación, el saldo restante siempre es 0.00
                    saldoRestante = 0.0;
                } else if (rbAmortizacion.isChecked() && !montoStr.isEmpty()) {
                    // Si es amortización, calcular: Saldo Total - Monto a Pagar
                    double montoPagar = Double.parseDouble(montoStr);
                    saldoRestante = saldoTotal - montoPagar;
                    
                    // Asegurar que el saldo restante no sea negativo
                    if (saldoRestante < 0) {
                        saldoRestante = 0.0;
                    }
                } else {
                    // Si no hay monto o no se ha seleccionado concepto, mostrar el saldo total
                    saldoRestante = saldoTotal;
                }
                
                // Formatear y mostrar el saldo restante
                java.text.DecimalFormat df = new java.text.DecimalFormat("0.00");
                txtSaldoRestante.setText(df.format(saldoRestante));
                
            } else {
                // Si no hay saldo total, limpiar el campo
                txtSaldoRestante.setText("");
            }
            
        } catch (NumberFormatException e) {
            // En caso de error, mostrar 0.00
            txtSaldoRestante.setText("0.00");
        }
    }
    
    // Variable para el ProgressDialog global
    private android.app.ProgressDialog globalProgressDialog;
    
    /**
     * Recopila y estructura los datos del recibo digital
     * para ser enviados a la API de Node.js
     */
    private void guardarRecibo() {
        try {
            // Mostrar loading desde el inicio del proceso
            globalProgressDialog = new android.app.ProgressDialog(this);
            globalProgressDialog.setTitle("Guardando Recibo");
            globalProgressDialog.setMessage("Preparando datos del recibo...");
            globalProgressDialog.setCancelable(false);
            globalProgressDialog.show();
            
            // Actualizar mensaje del loading
            globalProgressDialog.setMessage("Generando número correlativo...");
            
            // Generar número correlativo de forma asíncrona
            generateReceiptNumberAsync(new CorrelativoCallback() {
                @Override
                public void onCorrelativoObtenido(String numeroCorrelativo) {
                    // Continuar con el proceso de guardado una vez obtenido el correlativo
                    continuarGuardadoConCorrelativo(numeroCorrelativo);
                }
                
                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                            globalProgressDialog.dismiss();
                        }
                        Toast.makeText(ReceiptActivity.this, "Error al generar número correlativo: " + error, Toast.LENGTH_LONG).show();
                        android.util.Log.e("RECIBO_DEBUG", "Error al generar correlativo: " + error);
                    });
                }
            });
            
        } catch (Exception e) {
            if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                globalProgressDialog.dismiss();
            }
            Toast.makeText(this, "Error inesperado al iniciar guardado: " + e.getMessage(), Toast.LENGTH_LONG).show();
            android.util.Log.e("RECIBO_DEBUG", "Error inesperado al iniciar: " + e.getMessage());
        }
    }
    
    /**
     * Continúa el proceso de guardado una vez obtenido el número correlativo
     */
    private void continuarGuardadoConCorrelativo(String numeroCorrelativo) {
        try {
            // Almacenar el número correlativo
            numeroCorrelativoGuardado = numeroCorrelativo;
            
            // Crear objeto ReciboDigital
            ReciboDigital reciboDigital = new ReciboDigital();
            reciboDigital.setNumeroRecibo(numeroCorrelativoGuardado);
            
            // Datos básicos del comprobante
            reciboDigital.setNumeroComprobante(Objects.requireNonNull(txtNumeroComprobante.getText()).toString());
            // Configurar fecha con zona horaria de Perú (UTC-5) usando Calendar
            java.util.Calendar calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("America/Lima"));
            java.util.Date fechaActual = calendar.getTime();
            
            // Formatear fecha para la base de datos (formato local de Perú sin 'Z')
            java.text.SimpleDateFormat sdfLocal = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", java.util.Locale.getDefault());
            sdfLocal.setTimeZone(java.util.TimeZone.getTimeZone("America/Lima"));
            String fechaGeneracion = sdfLocal.format(fechaActual);
            
            // Logs para debugging
            android.util.Log.d("FECHA_DEBUG", "Fecha actual del sistema: " + new java.util.Date().toString());
            android.util.Log.d("FECHA_DEBUG", "Fecha con Calendar Perú: " + fechaActual.toString());
            android.util.Log.d("FECHA_DEBUG", "Fecha formateada para DB (hora local Perú): " + fechaGeneracion);
            
            // Verificar hora actual en Perú
            java.text.SimpleDateFormat horaPeruFormat = new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault());
            horaPeruFormat.setTimeZone(java.util.TimeZone.getTimeZone("America/Lima"));
            android.util.Log.d("FECHA_DEBUG", "Hora actual en Perú: " + horaPeruFormat.format(fechaActual));
            
            reciboDigital.setFechaGeneracion(fechaGeneracion);
            
            // Datos del cliente
            reciboDigital.setClienteNombre(Objects.requireNonNull(txtCliente.getText()).toString());
            // Obtener documento del cliente desde el comprobante (nueva API)
            String documentoCliente = "";
            if (comprobante != null && comprobante.getDocumentoIdentidad() != null && !comprobante.getDocumentoIdentidad().trim().isEmpty()) {
                documentoCliente = comprobante.getDocumentoIdentidad();
                android.util.Log.d("RECIBO_DEBUG", "Documento del cliente obtenido desde API: " + documentoCliente);
            } else {
                android.util.Log.d("RECIBO_DEBUG", "Documento del cliente no disponible, enviando vacío");
            }
            reciboDigital.setClienteDocumento(documentoCliente);
            
            // Datos del vendedor/usuario desde Firebase (con fallback a SharedPreferences)
            String vendedorNombre = getUserNameFromDatabase();
            String vendedorCodigo = getUserCodigoFromDatabase();
            String vendedorDni = getUserDniFromDatabase();
            int idVendedor = getUserIdFromDatabase();
            
            reciboDigital.setVendedorNombre(vendedorNombre);
            reciboDigital.setVendedorCodigo(vendedorCodigo);
            reciboDigital.setVendedorDni(vendedorDni);
            reciboDigital.setIdVendedor(idVendedor);
            
            // Agregar nuevos campos del vendedor
            String numeroTelefono = getUserTelefonoFromDatabase();
            int idCanal = getUserIdCanalFromDatabase();
            String canal = getUserCanalFromDatabase();
            int idGrupoVentas = getUserIdGrupoVentasFromDatabase();
            String grupoVentas = getUserGrupoVentasFromDatabase();
            
            // Logging detallado de los 5 campos del vendedor
            android.util.Log.d("RECIBO_VALIDATION", "=== VALIDACIÓN CAMPOS VENDEDOR ===");
            android.util.Log.d("RECIBO_VALIDATION", "numeroTelefono: '" + numeroTelefono + "' (null: " + (numeroTelefono == null) + ", empty: " + (numeroTelefono != null && numeroTelefono.isEmpty()) + ") - OPCIONAL");
            android.util.Log.d("RECIBO_VALIDATION", "idCanal: " + idCanal + " (zero: " + (idCanal == 0) + ")");
            android.util.Log.d("RECIBO_VALIDATION", "canal: '" + canal + "' (null: " + (canal == null) + ", empty: " + (canal != null && canal.isEmpty()) + ")");
            android.util.Log.d("RECIBO_VALIDATION", "idGrupoVentas: " + idGrupoVentas + " (zero: " + (idGrupoVentas == 0) + ")");
            android.util.Log.d("RECIBO_VALIDATION", "grupoVentas: '" + grupoVentas + "' (null: " + (grupoVentas == null) + ", empty: " + (grupoVentas != null && grupoVentas.isEmpty()) + ")");
            
            // Validar campos requeridos (numeroTelefono puede ser null o vacío)
            java.util.List<String> camposFaltantes = new java.util.ArrayList<>();
            
            // NumeroTelefono puede ser null o vacío según la API, no es obligatorio
            // if (numeroTelefono == null || numeroTelefono.trim().isEmpty()) {
            //     camposFaltantes.add("Número de Teléfono");
            // }
            
            if (idCanal == 0) {
                camposFaltantes.add("ID Canal");
            }
            if (canal == null || canal.trim().isEmpty()) {
                camposFaltantes.add("Canal");
            }
            if (idGrupoVentas == 0) {
                camposFaltantes.add("ID Grupo de Ventas");
            }
            if (grupoVentas == null || grupoVentas.trim().isEmpty()) {
                camposFaltantes.add("Grupo de Ventas");
            }
            
            // Si hay campos faltantes, mostrar error y detener el proceso
            if (!camposFaltantes.isEmpty()) {
                if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                    globalProgressDialog.dismiss();
                }
                
                String mensaje = "Los datos del recibo no son válidos:\n" +
                    "Campos requeridos faltantes: " + String.join(", ", camposFaltantes) + "\n\n" +
                    "Estos datos se obtienen de la API 'Validar Persona' al iniciar sesión.\n\n" +
                    "Soluciones:\n" +
                    "• Cierre sesión y vuelva a iniciar sesión\n" +
                    "• Verifique su conexión a internet\n" +
                    "• Contacte al administrador si el problema persiste";
                
                mostrarErrorDialog("Error de Validación", mensaje);
                android.util.Log.e("RECIBO_VALIDATION", "Campos faltantes detectados: " + camposFaltantes.toString());
                return; // Detener el proceso de guardado
            }
            
            android.util.Log.d("RECIBO_VALIDATION", "✅ Todos los campos del vendedor son válidos");
            
            reciboDigital.setNumeroTelefono(numeroTelefono);
            reciboDigital.setIdCanal(idCanal);
            reciboDigital.setCanal(canal);
            reciboDigital.setIdGrupoVentas(idGrupoVentas);
            reciboDigital.setGrupoVentas(grupoVentas);
            
            android.util.Log.d("RECIBO_DEBUG", "Datos del vendedor - Nombre: " + vendedorNombre + ", Código: " + vendedorCodigo + ", DNI: " + vendedorDni + ", ID: " + idVendedor);
            
            // Datos financieros
            reciboDigital.setSaldoTotal(Double.parseDouble(Objects.requireNonNull(txtSaldoTotal.getText()).toString()));
            reciboDigital.setMontoPagado(Double.parseDouble(Objects.requireNonNull(txtMontoPagar.getText()).toString()));
            
            // Tipo de pago (amortización o cancelación)
            String tipoPago = rbAmortizacion.isChecked() ? "amortizacion" : "cancelacion";
            reciboDigital.setTipoPago(tipoPago);
            
            // Método de pago
            String metodoPago = (String) spTipoPago.getSelectedItem();
            reciboDigital.setMetodoPago(metodoPago);
            
            // Datos específicos según el método de pago
            if ("Cheque".equals(metodoPago)) {
                reciboDigital.setNumeroCheque(Objects.requireNonNull(txtNumeroCheque.getText()).toString());
            } else if ("Depósito".equals(metodoPago)) {
                reciboDigital.setNumeroCuenta(Objects.requireNonNull(txtNumeroCuenta.getText()).toString());
            }
            
            // Días de pago (desde el comprobante original)
            reciboDigital.setDiasPago(comprobante.getDias());
            
            // Tipo de documento
            String tipoDocumento = rbBoleta.isChecked() ? "Boleta" : "Factura";
            reciboDigital.setTipoDocumento(tipoDocumento);
            
            // Convertir firmas a Base64
            String firmaVendedorBase64 = null;
            String firmaClienteBase64 = null;
            
            // Procesar firma del vendedor
            if (savedVendedorBitmap != null && SignatureUtils.isValidSignatureBitmap(savedVendedorBitmap)) {
                firmaVendedorBase64 = SignatureUtils.bitmapToBase64(savedVendedorBitmap);
                android.util.Log.d("RECIBO_DEBUG", "Firma del vendedor convertida a Base64");
            } else if (signaturePadVendedor != null && !signaturePadVendedor.isEmpty()) {
                android.graphics.Bitmap vendedorBitmap = signaturePadVendedor.getSignatureBitmap();
                if (SignatureUtils.isValidSignatureBitmap(vendedorBitmap)) {
                    firmaVendedorBase64 = SignatureUtils.bitmapToBase64(vendedorBitmap);
                    android.util.Log.d("RECIBO_DEBUG", "Firma del vendedor obtenida del SignaturePad");
                }
            }
            
            // Procesar firma del cliente
            if (savedClienteBitmap != null && SignatureUtils.isValidSignatureBitmap(savedClienteBitmap)) {
                firmaClienteBase64 = SignatureUtils.bitmapToBase64(savedClienteBitmap);
                android.util.Log.d("RECIBO_DEBUG", "Firma del cliente convertida a Base64");
            } else if (signaturePadCliente != null && !signaturePadCliente.isEmpty()) {
                android.graphics.Bitmap clienteBitmap = signaturePadCliente.getSignatureBitmap();
                if (SignatureUtils.isValidSignatureBitmap(clienteBitmap)) {
                    firmaClienteBase64 = SignatureUtils.bitmapToBase64(clienteBitmap);
                    android.util.Log.d("RECIBO_DEBUG", "Firma del cliente obtenida del SignaturePad");
                }
            }
            
            reciboDigital.setFirmaVendedor(firmaVendedorBase64);
            reciboDigital.setFirmaCliente(firmaClienteBase64);
            
            android.util.Log.d("RECIBO_DEBUG", "Datos del recibo preparados: " + reciboDigital.toString());
            
            // Actualizar mensaje del loading
            if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                globalProgressDialog.setMessage("Enviando recibo al servidor...");
            }
            
            // Enviar recibo digital a la API
            enviarReciboAApi(reciboDigital, numeroCorrelativoGuardado);
            
        } catch (NumberFormatException e) {
            if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                globalProgressDialog.dismiss();
            }
            Toast.makeText(this, "Error en los datos numéricos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            android.util.Log.e("RECIBO_DEBUG", "Error de formato numérico: " + e.getMessage());
        } catch (Exception e) {
            if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                globalProgressDialog.dismiss();
            }
            Toast.makeText(this, "Error inesperado al preparar datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            android.util.Log.e("RECIBO_DEBUG", "Error inesperado: " + e.getMessage());
        }
    }

    
    /**
     * Envía el recibo digital a la API de Node.js
     */
    private void enviarReciboAApi(ReciboDigital reciboDigital, String numeroCorrelativo) {
        android.util.Log.d("RECIBO_DEBUG", "Enviando recibo digital al servidor...");
        
        // Llamar al ApiService (sin autenticación para uso interno)
        ApiService.enviarReciboDigital(reciboDigital, new ApiService.ApiCallback<ReciboDigitalResponse>() {
            @Override
            public void onSuccess(ReciboDigitalResponse response) {
                runOnUiThread(() -> {
                    // Cerrar el loading global
                    if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                        globalProgressDialog.dismiss();
                    }
                    
                    if (response.isHttpSuccess() && response.isSuccess()) {
                        // Éxito
                        mostrarExitoDialog("¡Recibo Generado!", 
                            "¡Perfecto! Su recibo digital #" + numeroCorrelativo + " ha sido creado exitosamente y está listo para compartir.");
                        android.util.Log.d("RECIBO_API", "Recibo guardado exitosamente: " + response.toString());
                    } else {
                        // Error en la respuesta de la API
                        manejarErrorApi(response);
                    }
                });
            }
            
            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    // Cerrar el loading global
                    if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                        globalProgressDialog.dismiss();
                    }
                    
                    // Verificar si es un error de payload demasiado grande
                    if (error != null && (error.contains("demasiado grande") || 
                        error.contains("PayloadTooLargeError") || 
                        error.contains("413"))) {
                        mostrarErrorDialog("Recibo Demasiado Grande", 
                            "El recibo es demasiado grande para enviar al servidor.\n\n" +
                            "Esto puede deberse a firmas de alta resolución.\n\n" +
                            "Sugerencias:\n" +
                            "• Cree firmas más pequeñas\n" +
                            "• Evite trazos muy detallados\n" +
                            "• Intente nuevamente");
                    } else {
                        mostrarErrorDialog("Error de Conexión", 
                            "No se pudo conectar con el servidor: " + error);
                    }
                    
                    android.util.Log.e("RECIBO_API", "Error al enviar recibo: " + error);
                });
            }
        });
    }
    
    /**
     * Maneja errores específicos de la API
     */
    private void manejarErrorApi(ReciboDigitalResponse response) {
        String titulo = "Error al Guardar Recibo";
        String mensaje;
        
        if (response.isDuplicateError()) {
            titulo = "Número Correlativo Duplicado";
            mensaje = "El número de recibo ya existe. Se generará un nuevo número automáticamente.";
            android.util.Log.w("CORRELATIVO_DEBUG", "Número duplicado detectado, reintentando con nuevo número...");
            
            // Actualizar mensaje del loading para el reintento
            if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                globalProgressDialog.setMessage("Generando nuevo número correlativo...");
            }
            
            // Reintento automático con nuevo número correlativo
            reintentarConNuevoCorrelativo();
            return; // No mostrar diálogo de error, el reintento es automático
            
        } else if (response.isValidationError()) {
            titulo = "Error de Validación";
            mensaje = "Los datos del recibo no son válidos: " + response.getMessage();
        } else if (response.isAuthError()) {
            titulo = "Error de Autenticación";
            mensaje = "Su sesión ha expirado. Por favor, inicie sesión nuevamente.";
        } else if (response.getHttpStatusCode() == 413) {
            titulo = "Recibo Demasiado Grande";
            mensaje = "El recibo es demasiado grande para enviar al servidor. Esto puede deberse a firmas de alta resolución.\n\nSugerencias:\n• Cree firmas más pequeñas\n• Evite trazos muy detallados\n• Intente nuevamente";
        } else {
            mensaje = "Error del servidor: " + response.getMessage();
        }
        
        // Cerrar el loading global antes de mostrar el diálogo de error
        if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
            globalProgressDialog.dismiss();
        }
        
        mostrarErrorDialog(titulo, mensaje);
        android.util.Log.e("RECIBO_API", "Error de API: " + response.toString());
    }
    
    /**
     * Reintenta guardar el recibo con un nuevo número correlativo
     */
    private void reintentarConNuevoCorrelativo() {
        android.util.Log.d("CORRELATIVO_DEBUG", "Iniciando reintento con nuevo número correlativo...");
        
        // Actualizar mensaje del loading
        if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
            globalProgressDialog.setMessage("Generando nuevo número correlativo...");
        }
        
        // Generar nuevo número correlativo de forma asíncrona
        generateReceiptNumberAsync(new CorrelativoCallback() {
            @Override
            public void onCorrelativoObtenido(String nuevoCorrelativo) {
                android.util.Log.d("CORRELATIVO_DEBUG", "Nuevo número generado para reintento: " + nuevoCorrelativo);
                
                // Crear nuevo objeto ReciboDigital con los mismos datos pero nuevo número
                ReciboDigital reciboDigital = crearReciboDigitalConDatos(nuevoCorrelativo);
                
                // Mostrar toast informativo
                Toast.makeText(ReceiptActivity.this, "Generando nuevo número correlativo: " + nuevoCorrelativo, Toast.LENGTH_SHORT).show();
                
                // Actualizar mensaje del loading
                if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                    globalProgressDialog.setMessage("Reenviando con nuevo número...");
                }
                
                // Reenviar con nuevo número
                enviarReciboAApi(reciboDigital, nuevoCorrelativo);
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("CORRELATIVO_DEBUG", "Error en reintento: " + error);
                
                // Cerrar el loading global en caso de error
                if (globalProgressDialog != null && globalProgressDialog.isShowing()) {
                    globalProgressDialog.dismiss();
                }
                
                mostrarErrorDialog("Error en Reintento", 
                    "No se pudo generar un nuevo número correlativo. Intente nuevamente.");
            }
        });
    }
    
    /**
     * Crea un objeto ReciboDigital con todos los datos del formulario
     */
    private ReciboDigital crearReciboDigitalConDatos(String numeroCorrelativo) {
        ReciboDigital reciboDigital = new ReciboDigital();
        
        // Asignar número correlativo
        reciboDigital.setNumeroRecibo(numeroCorrelativo);
        numeroCorrelativoGuardado = numeroCorrelativo; // Actualizar variable global
        
        // Datos básicos del comprobante
        reciboDigital.setNumeroComprobante(comprobante.getNumCp());
        reciboDigital.setFechaGeneracion(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        reciboDigital.setEstado("procesado");
        
        // Datos del cliente
        reciboDigital.setClienteNombre(comprobante.getNombreCliente());
        
        // LOGGING DETALLADO PARA DEBUG DEL DOCUMENTO DEL CLIENTE
        android.util.Log.d("RECEIPT_DEBUG", "=== ASIGNACIÓN DE DOCUMENTO DEL CLIENTE ===");
        android.util.Log.d("RECEIPT_DEBUG", "Valor de comprobante.getDocumentoIdentidad(): " + comprobante.getDocumentoIdentidad());
        reciboDigital.setClienteDocumento(comprobante.getDocumentoIdentidad());
        android.util.Log.d("RECEIPT_DEBUG", "Valor asignado a reciboDigital.getClienteDocumento(): " + reciboDigital.getClienteDocumento());
        android.util.Log.d("RECEIPT_DEBUG", "=== FIN ASIGNACIÓN DOCUMENTO ===");
        
        // Datos del vendedor/usuario desde SQLite
        reciboDigital.setVendedorNombre(getUserNameFromDatabase());
        reciboDigital.setVendedorCodigo(getUserCodigoFromDatabase());
        reciboDigital.setVendedorDni(getUserDniFromDatabase());
        
        // Datos financieros
        reciboDigital.setSaldoTotal(comprobante.getSaldo());
        double montoPagado = Double.parseDouble(Objects.requireNonNull(txtMontoPagar.getText()).toString());
        reciboDigital.setMontoPagado(montoPagado);
        
        // Tipo de pago y concepto
        String tipoPago = rbAmortizacion.isChecked() ? "Amortización" : "Cancelación";
        reciboDigital.setTipoPago(tipoPago);
        
        String metodoPago = (String) spTipoPago.getSelectedItem();
        reciboDigital.setMetodoPago(metodoPago);
        
        // Datos específicos según el método de pago
        if ("Cheque".equals(metodoPago)) {
            reciboDigital.setNumeroCheque(Objects.requireNonNull(txtNumeroCheque.getText()).toString());
        } else if ("Depósito".equals(metodoPago)) {
            reciboDigital.setNumeroCuenta(Objects.requireNonNull(txtNumeroCuenta.getText()).toString());
        }
        
        // Días de pago
        reciboDigital.setDiasPago(comprobante.getDias());
        
        // Tipo de documento
        String tipoDocumento = rbBoleta.isChecked() ? "Boleta" : "Factura";
        reciboDigital.setTipoDocumento(tipoDocumento);
        
        // Firmas digitales (reutilizar las ya capturadas)
        String firmaVendedorBase64 = null;
        String firmaClienteBase64 = null;
        
        if (savedVendedorBitmap != null && SignatureUtils.isValidSignatureBitmap(savedVendedorBitmap)) {
            firmaVendedorBase64 = SignatureUtils.bitmapToBase64(savedVendedorBitmap);
        } else if (signaturePadVendedor != null && !signaturePadVendedor.isEmpty()) {
            android.graphics.Bitmap vendedorBitmap = signaturePadVendedor.getSignatureBitmap();
            if (SignatureUtils.isValidSignatureBitmap(vendedorBitmap)) {
                firmaVendedorBase64 = SignatureUtils.bitmapToBase64(vendedorBitmap);
            }
        }
        
        if (savedClienteBitmap != null && SignatureUtils.isValidSignatureBitmap(savedClienteBitmap)) {
            firmaClienteBase64 = SignatureUtils.bitmapToBase64(savedClienteBitmap);
        } else if (signaturePadCliente != null && !signaturePadCliente.isEmpty()) {
            android.graphics.Bitmap clienteBitmap = signaturePadCliente.getSignatureBitmap();
            if (SignatureUtils.isValidSignatureBitmap(clienteBitmap)) {
                firmaClienteBase64 = SignatureUtils.bitmapToBase64(clienteBitmap);
            }
        }
        
        reciboDigital.setFirmaVendedor(firmaVendedorBase64);
        reciboDigital.setFirmaCliente(firmaClienteBase64);
        
        return reciboDigital;
    }
    
    /**
     * Muestra un diálogo de éxito con opciones de Compartir y Aceptar
     */
    private void mostrarExitoDialog(String titulo, String mensaje) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle(titulo);
        builder.setMessage(mensaje);
        builder.setIcon(android.R.drawable.ic_menu_send);
        
        // Botón Compartir
        builder.setNegativeButton("Compartir", (dialog, which) -> {
            dialog.dismiss();
            // Ejecutar la funcionalidad de compartir
            if (validateCompleteForm()) {
                generateAndSharePdfWithCallback();
            }
        });
        
        // Botón Aceptar
        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            dialog.dismiss();
            // Navegar a ReportsActivity y cerrar ReceiptActivity
            Intent intent = new Intent(ReceiptActivity.this, ReportsActivity.class);
            startActivity(intent);
            finish(); // Cerrar ReceiptActivity
        });
        
        builder.show();
    }
    
    /**
     * Muestra un diálogo de error con opciones adicionales para problemas de autenticación
     */
    private void mostrarErrorDialog(String titulo, String mensaje) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle(titulo);
        builder.setMessage(mensaje);
        builder.setIcon(android.R.drawable.ic_dialog_alert);
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
    
    private void displayData() {
        // Mostrar el número real del comprobante
        txtNumeroComprobante.setText(comprobante.getNumCp());
        
        // Mostrar placeholder para el número correlativo (se generará al compartir)
        txtNumeroRecibo.setText("Se generará al compartir");
        
        txtCliente.setText(comprobante.getNombreCliente());
        txtSaldoTotal.setText(String.valueOf(comprobante.getSaldo()));
        
        // Detectar automáticamente el tipo de documento y restringir edición
        String numeroComprobante = comprobante.getNumCp();
        if (numeroComprobante != null && !numeroComprobante.isEmpty()) {
            char firstChar = numeroComprobante.charAt(0);
            if (firstChar == 'B' || firstChar == 'b') {
                rbBoleta.setChecked(true);
                // Restringir edición cuando se detecta automáticamente
                rbBoleta.setEnabled(false);
                rbFactura.setEnabled(false);
            } else if (firstChar == 'F' || firstChar == 'f') {
                rbFactura.setChecked(true);
                // Restringir edición cuando se detecta automáticamente
                rbBoleta.setEnabled(false);
                rbFactura.setEnabled(false);
            } else {
                // Si no se puede detectar automáticamente, mantener editables
                rbBoleta.setEnabled(true);
                rbFactura.setEnabled(true);
            }
        } else {
            // Si no hay número de comprobante, mantener editables
            rbBoleta.setEnabled(true);
            rbFactura.setEnabled(true);
        }
        
        // Calcular saldo restante inicial
        calcularSaldoRestante();
        
        // AGREGAR ESTA LÍNEA para mostrar los datos del usuario
        displayUserInfo();
    }
    
    /**
     * Obtiene el nombre del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserNameFromDatabase() {
        if (currentUserData != null && currentUserData.nombre != null) {
            android.util.Log.d("ReceiptActivity", "Nombre obtenido desde Firebase: " + currentUserData.nombre);
            return currentUserData.nombre;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String userName = userPrefs.getString("userName", "Usuario");
            android.util.Log.d("ReceiptActivity", "Nombre obtenido desde SharedPreferences (fallback): " + userName);
            return userName;
        }
    }
    
    /**
     * Obtiene el código del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserCodigoFromDatabase() {
        if (currentUserData != null && currentUserData.codigo != null) {
            android.util.Log.d("ReceiptActivity", "Código obtenido desde Firebase: " + currentUserData.codigo);
            return currentUserData.codigo;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String userCodigo = userPrefs.getString("userCodigo", "000");
            android.util.Log.d("ReceiptActivity", "Código obtenido desde SharedPreferences (fallback): " + userCodigo);
            return userCodigo;
        }
    }
    
    /**
     * Obtiene el DNI del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserDniFromDatabase() {
        if (currentUserData != null && currentUserData.dni != null) {
            android.util.Log.d("ReceiptActivity", "DNI obtenido desde Firebase: " + currentUserData.dni);
            return currentUserData.dni;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String userDni = userPrefs.getString("userDni", "00000000");
            android.util.Log.d("ReceiptActivity", "DNI obtenido desde SharedPreferences (fallback): " + userDni);
            return userDni;
        }
    }
    
    private void displayUserInfo() {
        // Obtener datos desde Firebase o SharedPreferences como fallback
        String nombre = getUserNameFromDatabase();
        String codigo = getUserCodigoFromDatabase();
        String dni = getUserDniFromDatabase();
        
        android.util.Log.d("ReceiptActivity", "Mostrando info del usuario - Nombre: " + nombre + ", Código: " + codigo);
        
        // Mostrar en la UI
        txtUsuarioNombre.setText(nombre);
        txtUsuarioCodigo.setText("Código: " + codigo + " | DNI: " + dni);
        txtFechaGeneracion.setText("Fecha: " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
    }

    private boolean validateCompleteForm() {
        boolean isValid = true;
        
        // Validar tipo de documento seleccionado
        if (rgTipoDocumento.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Debe seleccionar el tipo de documento (Boleta o Factura)", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        // Validar concepto seleccionado
        if (rgConcepto.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Debe seleccionar el concepto (Amortización o Cancelación)", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        // Validar tipo de pago seleccionado
        if (spTipoPago.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Debe seleccionar el tipo de pago", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        // Validar monto a pagar
        String montoStr = Objects.requireNonNull(txtMontoPagar.getText()).toString().trim();
        if (montoStr.isEmpty()) {
            tilMontoPagar.setError("Debe ingresar el monto a pagar");
            isValid = false;
        } else {
            try {
                double monto = Double.parseDouble(montoStr);
                double saldo = Double.parseDouble(Objects.requireNonNull(txtSaldoTotal.getText()).toString());
                
                if (monto <= 0) {
                    tilMontoPagar.setError("El monto debe ser mayor a cero");
                    isValid = false;
                } else if (monto > saldo) {
                    tilMontoPagar.setError("El monto no puede ser mayor al saldo total");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilMontoPagar.setError("Ingrese un monto válido");
                isValid = false;
            }
        }
        
        // Validar campos específicos según el tipo de pago (CAMPOS NO OBLIGATORIOS)
        String tipoPagoSeleccionado = (String) spTipoPago.getSelectedItem();
        
        if ("Cheque".equals(tipoPagoSeleccionado)) {
            // Campo de número de cheque es opcional - limpiar cualquier error previo
            tilNumeroCheque.setError(null);
        }
        
        if ("Depósito".equals(tipoPagoSeleccionado)) {
            // Campo de número de cuenta es opcional - limpiar cualquier error previo
            tilNumeroCuenta.setError(null);
        }
        
        // Validar que las firmas estén presentes
        boolean hasVendedorSignature = false;
        boolean hasClienteSignature = false;
        
        // Verificar firma del vendedor
        if (savedVendedorBitmap != null && SignatureUtils.isValidSignatureBitmap(savedVendedorBitmap)) {
            hasVendedorSignature = true;
        } else if (signaturePadVendedor != null && !signaturePadVendedor.isEmpty()) {
            android.graphics.Bitmap vendedorBitmap = signaturePadVendedor.getSignatureBitmap();
            hasVendedorSignature = SignatureUtils.isValidSignatureBitmap(vendedorBitmap);
        }
        
        // Verificar firma del cliente
        if (savedClienteBitmap != null && SignatureUtils.isValidSignatureBitmap(savedClienteBitmap)) {
            hasClienteSignature = true;
        } else if (signaturePadCliente != null && !signaturePadCliente.isEmpty()) {
            android.graphics.Bitmap clienteBitmap = signaturePadCliente.getSignatureBitmap();
            hasClienteSignature = SignatureUtils.isValidSignatureBitmap(clienteBitmap);
        }
        
        if (!hasVendedorSignature) {
            Toast.makeText(this, "Debe agregar la firma del vendedor", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        if (!hasClienteSignature) {
            Toast.makeText(this, "Debe agregar la firma del cliente", Toast.LENGTH_SHORT).show();
            isValid = false;
        }
        
        return isValid;
    }

    // Método para convertir números a palabras en español
    private String numeroALetras(double numero) {
        if (numero == 0) return "cero";
        
        String[] unidades = {"", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve"};
        String[] decenas = {"", "", "veinte", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa"};
        String[] especiales = {"diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve"};
        String[] centenas = {"", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos", "setecientos", "ochocientos", "novecientos"};
        
        int parteEntera = (int) numero;
        int centavos = (int) Math.round((numero - parteEntera) * 100);
        
        String resultado = convertirEntero(parteEntera, unidades, decenas, especiales, centenas);
        
        if (centavos > 0) {
            resultado += " con " + centavos + "/100";
        } else {
            resultado += " con 00/100";
        }
        
        return resultado + " soles";
    }
    
    private String convertirEntero(int numero, String[] unidades, String[] decenas, String[] especiales, String[] centenas) {
        if (numero == 0) return "";
        if (numero < 10) return unidades[numero];
        if (numero < 20) return especiales[numero - 10];
        if (numero < 100) {
            int dec = numero / 10;
            int uni = numero % 10;
            if (dec == 2 && uni > 0) {
                return "veinti" + unidades[uni];
            }
            return decenas[dec] + (uni > 0 ? " y " + unidades[uni] : "");
        }
        if (numero < 1000) {
            int cen = numero / 100;
            int resto = numero % 100;
            String cenStr = (cen == 1 && resto > 0) ? "ciento" : centenas[cen];
            return cenStr + (resto > 0 ? " " + convertirEntero(resto, unidades, decenas, especiales, centenas) : "");
        }
        if (numero < 1000000) {
            int miles = numero / 1000;
            int resto = numero % 1000;
            String milesStr = (miles == 1) ? "mil" : convertirEntero(miles, unidades, decenas, especiales, centenas) + " mil";
            return milesStr + (resto > 0 ? " " + convertirEntero(resto, unidades, decenas, especiales, centenas) : "");
        }
        
        // Para números mayores a un millón
        int millones = numero / 1000000;
        int resto = numero % 1000000;
        String millonesStr = (millones == 1) ? "un millón" : convertirEntero(millones, unidades, decenas, especiales, centenas) + " millones";
        return millonesStr + (resto > 0 ? " " + convertirEntero(resto, unidades, decenas, especiales, centenas) : "");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        android.util.Log.d("ACTIVITY_RESULT_DEBUG", "onActivityResult - requestCode: " + requestCode + ", resultCode: " + resultCode);
        
        // Manejar REQUEST_CODE_SHARE (navegación después de compartir)
        if (requestCode == REQUEST_CODE_SHARE) {
            // El usuario terminó de compartir (independientemente del resultado)
            // Ahora navegar a ReportsActivity
            Intent intent = new Intent(ReceiptActivity.this, ReportsActivity.class);
            startActivity(intent);
            finish(); // Cerrar ReceiptActivity
            return;
        }
        
        // Manejar firmas digitales
        if (resultCode == RESULT_OK && data != null) {
            String signatureType = data.getStringExtra(SignatureActivity.EXTRA_SIGNATURE_TYPE);
            byte[] signatureBytes = data.getByteArrayExtra(SignatureActivity.EXTRA_SIGNATURE_BITMAP);
            
            android.util.Log.d("SIGNATURE_DEBUG", "Tipo de firma recibida: " + signatureType);
            
            if (signatureBytes != null) {
                try {
                    // Convertir byte array de vuelta a bitmap
                    android.graphics.Bitmap signatureBitmap = android.graphics.BitmapFactory.decodeByteArray(signatureBytes, 0, signatureBytes.length);
                    
                    if (requestCode == REQUEST_SIGNATURE_VENDEDOR && SignatureActivity.TYPE_VENDEDOR.equals(signatureType)) {
                        // Aplicar la firma al SignaturePad del vendedor
                        signaturePadVendedor.clear();
                        signaturePadVendedor.setSignatureBitmap(signatureBitmap);
                        // También guardar en memoria
                        savedVendedorBitmap = signatureBitmap;
                        android.util.Log.d("SIGNATURE_DEBUG", "Firma del vendedor aplicada y guardada en memoria");
                        Toast.makeText(this, "Firma del vendedor guardada", Toast.LENGTH_SHORT).show();
                        
                    } else if (requestCode == REQUEST_SIGNATURE_CLIENTE && SignatureActivity.TYPE_CLIENTE.equals(signatureType)) {
                        // Aplicar la firma al SignaturePad del cliente
                        signaturePadCliente.clear();
                        signaturePadCliente.setSignatureBitmap(signatureBitmap);
                        // También guardar en memoria
                        savedClienteBitmap = signatureBitmap;
                        android.util.Log.d("SIGNATURE_DEBUG", "Firma del cliente aplicada y guardada en memoria");
                        Toast.makeText(this, "Firma del cliente guardada", Toast.LENGTH_SHORT).show();
                    }
                    
                    // Verificar estado después de aplicar
                    boolean vendedorEmpty = signaturePadVendedor.isEmpty();
                    boolean clienteEmpty = signaturePadCliente.isEmpty();
                    android.util.Log.d("SIGNATURE_DEBUG", "Estado después de aplicar: vendedor vacío=" + vendedorEmpty + ", cliente vacío=" + clienteEmpty);
                    
                } catch (Exception e) {
                    android.util.Log.e("SIGNATURE_DEBUG", "Error al procesar firma: " + e.getMessage());
                    Toast.makeText(this, "Error al procesar la firma: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        } else if (resultCode == RESULT_CANCELED) {
            // El usuario canceló la firma
            Toast.makeText(this, "Firma cancelada", Toast.LENGTH_SHORT).show();
        }
    }
    
    // Flag para rastrear si las firmas fueron limpiadas durante el guardado de estado
    private boolean signaturesWereCleared = false;

    // Variables para preservar las firmas durante cambios de estado
    private android.graphics.Bitmap savedVendedorBitmap = null;
    private android.graphics.Bitmap savedClienteBitmap = null;
    
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        // SOLUCIÓN SIMPLIFICADA: Solo preservar las firmas sin limpiar los SignaturePad
        
        android.util.Log.d("SIGNATURE_DEBUG", "onSaveInstanceState - preservando firmas");
        
        // Guardar las firmas como bitmaps sin limpiar los SignaturePad
        if (signaturePadVendedor != null && !signaturePadVendedor.isEmpty()) {
            savedVendedorBitmap = signaturePadVendedor.getSignatureBitmap();
            android.util.Log.d("SIGNATURE_DEBUG", "Firma del vendedor preservada");
        }
        if (signaturePadCliente != null && !signaturePadCliente.isEmpty()) {
            savedClienteBitmap = signaturePadCliente.getSignatureBitmap();
            android.util.Log.d("SIGNATURE_DEBUG", "Firma del cliente preservada");
        }
        
        // Crear Bundle mínimo solo con flags
        outState.putBoolean("hasVendedorSignature", savedVendedorBitmap != null);
        outState.putBoolean("hasClienteSignature", savedClienteBitmap != null);
        
        // NO limpiar los SignaturePad para evitar pérdida de firmas
        android.util.Log.d("SIGNATURE_DEBUG", "SignaturePad mantenidos intactos");
        
        super.onSaveInstanceState(outState);
    }
    
    // Método auxiliar para calcular el tamaño del Bundle
    private int getBundleSize(Bundle bundle) {
        android.os.Parcel parcel = android.os.Parcel.obtain();
        try {
            parcel.writeBundle(bundle);
            return parcel.dataSize();
        } finally {
            parcel.recycle();
        }
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        
        android.util.Log.d("SIGNATURE_DEBUG", "onRestoreInstanceState - iniciando restauración");
        
        boolean hasVendedorSignature = savedInstanceState.getBoolean("hasVendedorSignature", false);
        boolean hasClienteSignature = savedInstanceState.getBoolean("hasClienteSignature", false);
        
        android.util.Log.d("SIGNATURE_DEBUG", "Flags: vendedor=" + hasVendedorSignature + ", cliente=" + hasClienteSignature);
        
        // Restaurar las firmas si existen en memoria
        new android.os.Handler().post(new Runnable() {
            @Override
            public void run() {
                if (savedVendedorBitmap != null && signaturePadVendedor != null) {
                    signaturePadVendedor.setSignatureBitmap(savedVendedorBitmap);
                    android.util.Log.d("SIGNATURE_DEBUG", "Firma del vendedor restaurada desde memoria");
                }
                if (savedClienteBitmap != null && signaturePadCliente != null) {
                    signaturePadCliente.setSignatureBitmap(savedClienteBitmap);
                    android.util.Log.d("SIGNATURE_DEBUG", "Firma del cliente restaurada desde memoria");
                }
                
                // Verificar estado final
                boolean vendedorEmpty = signaturePadVendedor == null || signaturePadVendedor.isEmpty();
                boolean clienteEmpty = signaturePadCliente == null || signaturePadCliente.isEmpty();
                android.util.Log.d("SIGNATURE_DEBUG", "Estado final: vendedor vacío=" + vendedorEmpty + ", cliente vacío=" + clienteEmpty);
            }
        });
    }
    
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        
        android.util.Log.d("MEMORY_DEBUG", "onLowMemory() called - clearing signature resources");
        
        // Limpiar las firmas para liberar memoria
        if (signaturePadVendedor != null) {
            signaturePadVendedor.clear();
            android.util.Log.d("MEMORY_DEBUG", "Cleared signaturePadVendedor");
        }
        if (signaturePadCliente != null) {
            signaturePadCliente.clear();
            android.util.Log.d("MEMORY_DEBUG", "Cleared signaturePadCliente");
        }
        
        // Forzar garbage collection
        System.gc();
        
        Toast.makeText(this, "Memoria liberada. Las firmas han sido borradas.", Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Carga los datos del usuario desde Firebase usando el código almacenado en SharedPreferences
     */
    private void loadUserDataFromFirebase() {
        SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String userCodigo = userPrefs.getString("userCodigo", null);
        String userDni = userPrefs.getString("userDni", null);
        
        if (userCodigo != null && userDni != null) {
            android.util.Log.d("ReceiptActivity", "Cargando datos desde Firebase para código: " + userCodigo);
            
            firebaseManager.checkUserExists(userDni, userCodigo, new FirebaseManager.OnUserCheckListener() {
                @Override
                public void onUserExists(FirebaseManager.UserData userData) {
                    runOnUiThread(() -> {
                        currentUserData = userData;
                        android.util.Log.d("ReceiptActivity", "Datos del usuario cargados desde Firebase: " + userData.nombre + ", ID: " + userData.userId);
                        // Actualizar la UI con los datos de Firebase
                        updateUserInfoFromFirebase();
                    });
                }
                
                @Override
                public void onUserNotExists() {
                    android.util.Log.w("ReceiptActivity", "Usuario no encontrado en Firebase, usando datos de SharedPreferences como fallback");
                    // Fallback a SharedPreferences si no se encuentra en Firebase
                    currentUserData = null;
                }
                
                @Override
                public void onError(String error) {
                    android.util.Log.e("ReceiptActivity", "Error al cargar datos desde Firebase: " + error);
                    // Fallback a SharedPreferences en caso de error
                    currentUserData = null;
                }
            });
        } else {
            android.util.Log.w("ReceiptActivity", "No hay código de usuario en SharedPreferences");
            currentUserData = null;
        }
    }
    
    /**
     * Actualiza la información del usuario en la UI usando datos de Firebase
     */
    private void updateUserInfoFromFirebase() {
        if (currentUserData != null) {
            txtUsuarioNombre.setText(currentUserData.nombre);
            txtUsuarioCodigo.setText("Código: " + currentUserData.codigo + " | DNI: " + currentUserData.dni);
            txtFechaGeneracion.setText("Fecha: " + new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
            android.util.Log.d("ReceiptActivity", "UI actualizada con datos de Firebase");
        }
    }
    
    /**
     * Obtiene el ID del usuario desde Firebase o SharedPreferences como fallback
     */
    private int getUserIdFromDatabase() {
        if (currentUserData != null) {
            int userId = currentUserData.userId;
            android.util.Log.d("ReceiptActivity", "UserId obtenido desde Firebase: " + userId + " (IdPersona)");
            return userId;
        }
        
        // Fallback a SharedPreferences - buscar firebaseUserId primero
        SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        int firebaseUserId = userPrefs.getInt("firebaseUserId", -1);
        
        if (firebaseUserId != -1) {
            android.util.Log.d("ReceiptActivity", "UserId obtenido desde SharedPreferences (firebaseUserId): " + firebaseUserId);
            return firebaseUserId;
        }
        
        // Último fallback - buscar userId tradicional
        int userId = userPrefs.getInt("userId", -1);
        android.util.Log.d("ReceiptActivity", "UserId obtenido desde SharedPreferences (fallback tradicional): " + userId);
        return userId;
    }
    
    /**
     * Obtiene el número de teléfono del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserTelefonoFromDatabase() {
        if (currentUserData != null && currentUserData.numeroTelefono != null) {
            android.util.Log.d("ReceiptActivity", "Teléfono obtenido desde Firebase: " + currentUserData.numeroTelefono);
            return currentUserData.numeroTelefono;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String telefono = userPrefs.getString("userTelefono", "");
            android.util.Log.d("ReceiptActivity", "Teléfono obtenido desde SharedPreferences (fallback): " + telefono);
            return telefono;
        }
    }
    
    /**
     * Obtiene el ID del canal del usuario desde Firebase o SharedPreferences como fallback
     */
    private int getUserIdCanalFromDatabase() {
        if (currentUserData != null) {
            android.util.Log.d("ReceiptActivity", "ID Canal obtenido desde Firebase: " + currentUserData.idCanal);
            return currentUserData.idCanal;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            int idCanal = userPrefs.getInt("userIdCanal", 0);
            android.util.Log.d("ReceiptActivity", "ID Canal obtenido desde SharedPreferences (fallback): " + idCanal);
            return idCanal;
        } 
    }
    
    /**
     * Obtiene el canal del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserCanalFromDatabase() {
        if (currentUserData != null && currentUserData.canal != null) {
            android.util.Log.d("ReceiptActivity", "Canal obtenido desde Firebase: " + currentUserData.canal);
            return currentUserData.canal;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String canal = userPrefs.getString("userCanal", "");
            android.util.Log.d("ReceiptActivity", "Canal obtenido desde SharedPreferences (fallback): " + canal);
            return canal;
        }
    }
    
    /**
     * Obtiene el ID del grupo de ventas del usuario desde Firebase o SharedPreferences como fallback
     */
    private int getUserIdGrupoVentasFromDatabase() {
        if (currentUserData != null) {
            android.util.Log.d("ReceiptActivity", "ID Grupo Ventas obtenido desde Firebase: " + currentUserData.idGrupoVentas);
            return currentUserData.idGrupoVentas;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            int idGrupoVentas = userPrefs.getInt("userIdGrupoVentas", 0);
            android.util.Log.d("ReceiptActivity", "ID Grupo Ventas obtenido desde SharedPreferences (fallback): " + idGrupoVentas);
            return idGrupoVentas;
        }
    }
    
    /**
     * Obtiene el grupo de ventas del usuario desde Firebase o SharedPreferences como fallback
     */
    private String getUserGrupoVentasFromDatabase() {
        if (currentUserData != null && currentUserData.grupoVentas != null) {
            android.util.Log.d("ReceiptActivity", "Grupo Ventas obtenido desde Firebase: " + currentUserData.grupoVentas);
            return currentUserData.grupoVentas;
        } else {
            // Fallback a SharedPreferences
            SharedPreferences userPrefs = getSharedPreferences("UserSession", MODE_PRIVATE);
            String grupoVentas = userPrefs.getString("userGrupoVentas", "");
            android.util.Log.d("ReceiptActivity", "Grupo Ventas obtenido desde SharedPreferences (fallback): " + grupoVentas);
            return grupoVentas;
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Ya no necesitamos cerrar DatabaseHelper
    }
    
    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        
        android.util.Log.d("MEMORY_DEBUG", "onTrimMemory() called with level: " + level);
        
        // Limpiar recursos según el nivel de memoria
        switch (level) {
            case TRIM_MEMORY_RUNNING_MODERATE:
            case TRIM_MEMORY_RUNNING_LOW:
            case TRIM_MEMORY_RUNNING_CRITICAL:
                // Limpiar las firmas cuando la memoria está baja
                if (signaturePadVendedor != null && !signaturePadVendedor.isEmpty()) {
                    signaturePadVendedor.clear();
                    android.util.Log.d("MEMORY_DEBUG", "Trimmed signaturePadVendedor due to memory pressure");
                }
                if (signaturePadCliente != null && !signaturePadCliente.isEmpty()) {
                    signaturePadCliente.clear();
                    android.util.Log.d("MEMORY_DEBUG", "Trimmed signaturePadCliente due to memory pressure");
                }
                break;
        }
    }

}
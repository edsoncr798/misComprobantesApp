package com.sales.miscomprobantes;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class ReciboDetalleActivity extends AppCompatActivity {
    
    public static final String EXTRA_RECIBO = "extra_recibo";
    
    private TextView txtNumeroRecibo, txtNumeroComprobante, txtFechaGeneracion, txtTipoPago;
    private TextView txtClienteNombre, txtClienteDocumento;
    private TextView txtSaldoTotal, txtMontoPagado, txtSaldoPendiente, txtMetodoPago, txtInfoAdicional;
    private TextView txtVendedorNombre, txtVendedorCodigo, txtVendedorDni;
    private MaterialButton btnCompartirRecibo;
    
    private ReciboDigitalItem recibo;
    private SimpleDateFormat inputFormat;
    private SimpleDateFormat outputFormat;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recibo_detalle);
        
        // Configurar ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Detalles del Recibo");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        // Inicializar formatos de fecha
        inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
        inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        outputFormat.setTimeZone(TimeZone.getTimeZone("America/Lima"));
        
        // Inicializar vistas
        initializeViews();
        
        // Obtener datos del recibo del intent
        recibo = (ReciboDigitalItem) getIntent().getSerializableExtra(EXTRA_RECIBO);
        
        if (recibo != null) {
            populateViews();
        } else {
            finish(); // Cerrar actividad si no hay datos
        }
        
        // Configurar botón compartir
        btnCompartirRecibo.setOnClickListener(v -> compartirRecibo());
    }
    
    private void initializeViews() {
        // Información general
        txtNumeroRecibo = findViewById(R.id.txtNumeroRecibo);
        txtNumeroComprobante = findViewById(R.id.txtNumeroComprobante);
        txtFechaGeneracion = findViewById(R.id.txtFechaGeneracion);
        txtTipoPago = findViewById(R.id.txtTipoPago);
        
        // Información del cliente
        txtClienteNombre = findViewById(R.id.txtClienteNombre);
        txtClienteDocumento = findViewById(R.id.txtClienteDocumento);
        
        // Información financiera
        txtSaldoTotal = findViewById(R.id.txtSaldoTotal);
        txtMontoPagado = findViewById(R.id.txtMontoPagado);
        txtSaldoPendiente = findViewById(R.id.txtSaldoPendiente);
        txtMetodoPago = findViewById(R.id.txtMetodoPago);
        txtInfoAdicional = findViewById(R.id.txtInfoAdicional);
        
        // Información del vendedor
        txtVendedorNombre = findViewById(R.id.txtVendedorNombre);
        txtVendedorCodigo = findViewById(R.id.txtVendedorCodigo);
        txtVendedorDni = findViewById(R.id.txtVendedorDni);
        
        // Botón
        btnCompartirRecibo = findViewById(R.id.btnCompartirRecibo);
    }
    
    private void populateViews() {
        // Información general
        txtNumeroRecibo.setText("Recibo #: " + recibo.getNumeroRecibo());
        txtNumeroComprobante.setText("Comprobante: " + recibo.getNumeroComprobante());
        
        // Fecha formateada
        String fechaFormateada = formatearFecha(recibo.getFechaGeneracion());
        txtFechaGeneracion.setText("Fecha: " + fechaFormateada);
        
        // Tipo de pago
        String tipoPago = recibo.getTipoPago();
        if ("amortizacion".equals(tipoPago)) {
            txtTipoPago.setText("Amortización");
            txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_parcial);
        } else if ("cancelacion".equals(tipoPago)) {
            txtTipoPago.setText("Cancelación");
            txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_cancelacion);
        } else {
            txtTipoPago.setText(tipoPago);
            txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_default);
        }
        
        // Información del cliente
        txtClienteNombre.setText("Cliente: " + recibo.getClienteNombre());
        txtClienteDocumento.setText("Documento: " + recibo.getClienteDocumento());
        
        // Información financiera
        txtSaldoTotal.setText(String.format(Locale.getDefault(), "Saldo Total: S/ %.2f", recibo.getSaldoTotal()));
        txtMontoPagado.setText(String.format(Locale.getDefault(), "Monto Pagado: S/ %.2f", recibo.getMontoPagado()));
        txtSaldoPendiente.setText(String.format(Locale.getDefault(), "Saldo Pendiente: S/ %.2f", recibo.getSaldoPendiente()));
        txtMetodoPago.setText("Método de Pago: " + recibo.getMetodoPago());
        
        // Información adicional
        if (recibo.getNumeroCheque() != null && !recibo.getNumeroCheque().isEmpty()) {
            txtInfoAdicional.setText("Número de Cheque: " + recibo.getNumeroCheque());
            txtInfoAdicional.setVisibility(View.VISIBLE);
        } else if (recibo.getNumeroCuenta() != null && !recibo.getNumeroCuenta().isEmpty()) {
            txtInfoAdicional.setText("Número de Cuenta: " + recibo.getNumeroCuenta());
            txtInfoAdicional.setVisibility(View.VISIBLE);
        } else {
            txtInfoAdicional.setVisibility(View.GONE);
        }
        
        // Información del vendedor
        txtVendedorNombre.setText("Vendedor: " + recibo.getVendedorNombre());
        txtVendedorCodigo.setText("Código: " + recibo.getVendedorCodigo());
        txtVendedorDni.setText("DNI: " + recibo.getVendedorDni());
    }
    
    private String formatearFecha(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "Fecha no disponible";
        }
        
        try {
            Date fecha = inputFormat.parse(fechaOriginal);
            return outputFormat.format(fecha);
        } catch (Exception e) {
            // Intentar con formato alternativo
            try {
                SimpleDateFormat formatoAlternativo = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
                formatoAlternativo.setTimeZone(TimeZone.getTimeZone("UTC"));
                Date fecha = formatoAlternativo.parse(fechaOriginal);
                return outputFormat.format(fecha);
            } catch (Exception e2) {
                return fechaOriginal; // Devolver fecha original si no se puede parsear
            }
        }
    }
    
    private void compartirRecibo() {
        String textoCompartir = generarTextoRecibo();
        
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, textoCompartir);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Recibo Digital #" + recibo.getNumeroRecibo());
        
        startActivity(Intent.createChooser(shareIntent, "Compartir recibo"));
    }
    
    private String generarTextoRecibo() {
        StringBuilder sb = new StringBuilder();
        sb.append("📄 RECIBO DIGITAL\n");
        sb.append("═══════════════════\n\n");
        
        sb.append("📋 INFORMACIÓN GENERAL\n");
        sb.append("• Recibo #: ").append(recibo.getNumeroRecibo()).append("\n");
        sb.append("• Comprobante: ").append(recibo.getNumeroComprobante()).append("\n");
        sb.append("• Fecha: ").append(formatearFecha(recibo.getFechaGeneracion())).append("\n");
        
        String tipoPago = recibo.getTipoPago();
        if ("amortizacion".equals(tipoPago)) {
            sb.append("• Tipo: Amortización\n");
        } else if ("cancelacion".equals(tipoPago)) {
            sb.append("• Tipo: Cancelación\n");
        } else {
            sb.append("• Tipo: ").append(tipoPago).append("\n");
        }
        
        sb.append("\n👤 CLIENTE\n");
        sb.append("• Nombre: ").append(recibo.getClienteNombre()).append("\n");
        sb.append("• Documento: ").append(recibo.getClienteDocumento()).append("\n");
        
        sb.append("\n💰 INFORMACIÓN FINANCIERA\n");
        sb.append(String.format(Locale.getDefault(), "• Saldo Total: S/ %.2f\n", recibo.getSaldoTotal()));
        sb.append(String.format(Locale.getDefault(), "• Monto Pagado: S/ %.2f\n", recibo.getMontoPagado()));
        sb.append(String.format(Locale.getDefault(), "• Saldo Pendiente: S/ %.2f\n", recibo.getSaldoPendiente()));
        sb.append("• Método de Pago: ").append(recibo.getMetodoPago()).append("\n");
        
        if (recibo.getNumeroCheque() != null && !recibo.getNumeroCheque().isEmpty()) {
            sb.append("• Número de Cheque: ").append(recibo.getNumeroCheque()).append("\n");
        } else if (recibo.getNumeroCuenta() != null && !recibo.getNumeroCuenta().isEmpty()) {
            sb.append("• Número de Cuenta: ").append(recibo.getNumeroCuenta()).append("\n");
        }
        
        sb.append("\n👨‍💼 VENDEDOR\n");
        sb.append("• Nombre: ").append(recibo.getVendedorNombre()).append("\n");
        sb.append("• Código: ").append(recibo.getVendedorCodigo()).append("\n");
        sb.append("• DNI: ").append(recibo.getVendedorDni()).append("\n");
        
        sb.append("\n═══════════════════\n");
        sb.append("Generado por Mis Comprobantes");
        
        return sb.toString();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
package com.sales.miscomprobantes;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.gcacace.signaturepad.views.SignaturePad;

import java.io.ByteArrayOutputStream;

public class SignatureActivity extends AppCompatActivity {
    
    private SignaturePad signaturePad;
    private Button btnSave, btnClear, btnCancel;
    private TextView tvTitle;
    private String signatureType;
    
    public static final String EXTRA_SIGNATURE_TYPE = "signature_type";
    public static final String EXTRA_SIGNATURE_BITMAP = "signature_bitmap";
    public static final String TYPE_VENDEDOR = "vendedor";
    public static final String TYPE_CLIENTE = "cliente";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signature);
        
        // Inicializar vistas
        signaturePad = findViewById(R.id.signature_pad);
        btnSave = findViewById(R.id.btn_save_signature);
        btnClear = findViewById(R.id.btn_clear_signature);
        btnCancel = findViewById(R.id.btn_cancel_signature);
        tvTitle = findViewById(R.id.tv_signature_title);
        
        // Obtener el tipo de firma del intent
        signatureType = getIntent().getStringExtra(EXTRA_SIGNATURE_TYPE);
        
        // Configurar título según el tipo de firma
        if (TYPE_VENDEDOR.equals(signatureType)) {
            tvTitle.setText("Firma del Vendedor");
        } else if (TYPE_CLIENTE.equals(signatureType)) {
            tvTitle.setText("Firma del Cliente");
        } else {
            tvTitle.setText("Firma");
        }
        
        // Configurar listeners
        setupListeners();
        
        // Configurar SignaturePad
        signaturePad.setOnSignedListener(new SignaturePad.OnSignedListener() {
            @Override
            public void onStartSigning() {
                // Habilitar botón de guardar cuando se empiece a firmar
                btnSave.setEnabled(true);
            }
            
            @Override
            public void onSigned() {
                // Mantener habilitado el botón de guardar
                btnSave.setEnabled(true);
            }
            
            @Override
            public void onClear() {
                // Deshabilitar botón de guardar cuando se limpie
                btnSave.setEnabled(false);
            }
        });
        
        // Inicialmente deshabilitar el botón de guardar
        btnSave.setEnabled(false);
    }
    
    private void setupListeners() {
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveSignature();
            }
        });
        
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signaturePad.clear();
            }
        });
        
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelSignature();
            }
        });
    }
    
    private void saveSignature() {
        if (signaturePad.isEmpty()) {
            Toast.makeText(this, "Por favor, agregue una firma antes de guardar", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            // Obtener el bitmap de la firma
            Bitmap signatureBitmap = signaturePad.getSignatureBitmap();
            
            // Convertir bitmap a byte array para pasarlo de vuelta
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            signatureBitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            byte[] byteArray = stream.toByteArray();
            
            // Crear intent de resultado
            Intent resultIntent = new Intent();
            resultIntent.putExtra(EXTRA_SIGNATURE_TYPE, signatureType);
            resultIntent.putExtra(EXTRA_SIGNATURE_BITMAP, byteArray);
            
            // Establecer resultado y finalizar
            setResult(Activity.RESULT_OK, resultIntent);
            finish();
            
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar la firma: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    
    private void cancelSignature() {
        setResult(Activity.RESULT_CANCELED);
        finish();
    }
    
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        cancelSignature();
    }
}
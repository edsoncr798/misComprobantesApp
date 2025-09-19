package com.sales.miscomprobantes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class RecibosAdapter extends RecyclerView.Adapter<RecibosAdapter.ReciboViewHolder> {
    
    private List<ReciboDigitalItem> listaRecibos;
    private Context context;
    private SimpleDateFormat inputFormat;
    private SimpleDateFormat outputFormat;
    private OnCompartirClickListener compartirClickListener;
    
    // Interfaz para manejar el click del botón compartir
    public interface OnCompartirClickListener {
        void onCompartirClick(ReciboDigitalItem recibo);
    }
    
    public RecibosAdapter(List<ReciboDigitalItem> listaRecibos, Context context) {
        this.listaRecibos = listaRecibos;
        this.context = context;
        // Formato ISO que devuelve la API: 2025-08-23T18:59:34.000Z (UTC)
        this.inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault());
        this.inputFormat.setTimeZone(TimeZone.getTimeZone("UTC")); // Las fechas vienen en UTC
        
        // Formato de salida con fecha y hora
        this.outputFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        this.outputFormat.setTimeZone(TimeZone.getTimeZone("America/Lima")); // Mostrar en hora de Perú
    }
    
    // Método para establecer el listener del botón compartir
    public void setOnCompartirClickListener(OnCompartirClickListener listener) {
        this.compartirClickListener = listener;
    }
    
    @NonNull
    @Override
    public ReciboViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recibo_reporte, parent, false);
        return new ReciboViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ReciboViewHolder holder, int position) {
        android.util.Log.d("ADAPTER_DEBUG", "onBindViewHolder - Posición: " + position + ", Total items: " + listaRecibos.size());
        
        ReciboDigitalItem recibo = listaRecibos.get(position);
        android.util.Log.d("ADAPTER_DEBUG", "Binding recibo en posición " + position + ": " + recibo.toString());
        
        // Información básica según el nuevo diseño
        // Número de comprobante con formato: N°: [numeroRecibo] / [numeroComprobante]
        String numeroCompletoFormateado = "N°: " + recibo.getNumeroRecibo() + " / " + recibo.getNumeroComprobante();
        holder.txtNumeroComprobante.setText(numeroCompletoFormateado);
        
        // Nombre del cliente
        holder.txtClienteNombre.setText(recibo.getClienteNombre());
        
        // Fecha formateada (con fecha y hora)
        String fechaFormateada = formatearFechaConHora(recibo.getFechaGeneracion());
        holder.txtFecha.setText(fechaFormateada);
        
        // Los campos ocultos se mantienen para compatibilidad pero no se usan
        holder.txtNumeroRecibo.setText("Recibo #" + recibo.getNumeroRecibo());
        holder.txtMonto.setText(String.format(Locale.getDefault(), "S/ %.2f", recibo.getMontoPagado()));
        
        // Tipo de pago
        String tipoPago = recibo.getTipoPago();
        if ("amortizacion".equals(tipoPago)) {
            holder.txtTipoPago.setText("Amortización");
            holder.txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_parcial);
        } else if ("cancelacion".equals(tipoPago)) {
            holder.txtTipoPago.setText("Cancelación");
            holder.txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_cancelacion);
        } else {
            holder.txtTipoPago.setText(tipoPago);
            holder.txtTipoPago.setBackgroundResource(R.drawable.bg_tipo_pago_default);
        }
        
        // Campos de método de pago y estado removidos para optimizar espacio
        
        // Información adicional (cheque/cuenta) removida de los cards
        // Esta información solo se muestra en la vista de detalles
        holder.txtInfoAdicional.setVisibility(View.GONE);
        
        // Click listener para el botón compartir
        holder.btnCompartirRecibo.setOnClickListener(v -> {
            if (compartirClickListener != null) {
                compartirClickListener.onCompartirClick(recibo);
            }
        });
        
        // Click listener para ver detalles completos
        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, ReciboDetalleActivity.class);
            intent.putExtra(ReciboDetalleActivity.EXTRA_RECIBO, recibo);
            context.startActivity(intent);
        });
    }
    
    @Override
    public int getItemCount() {
        int count = listaRecibos.size();
        android.util.Log.d("ADAPTER_DEBUG", "getItemCount: " + count);
        return count;
    }
    
    private String formatearFecha(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "Fecha no disponible";
        }
        
        try {
            // Intentar parsear con formato ISO (2025-08-23T18:59:34.000Z)
            Date fecha = inputFormat.parse(fechaOriginal);
            return outputFormat.format(fecha);
        } catch (ParseException e) {
            android.util.Log.w("RecibosAdapter", "Error parseando fecha ISO: " + fechaOriginal + ", error: " + e.getMessage());
            
            // Intentar con formato alternativo sin milisegundos
            try {
                SimpleDateFormat formatoAlternativo = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
                formatoAlternativo.setTimeZone(TimeZone.getTimeZone("UTC")); // UTC para entrada
                Date fecha = formatoAlternativo.parse(fechaOriginal);
                return outputFormat.format(fecha);
            } catch (ParseException e2) {
                android.util.Log.w("RecibosAdapter", "Error parseando fecha alternativa: " + fechaOriginal + ", error: " + e2.getMessage());
                
                // Intentar con formato simple yyyy-MM-dd HH:mm:ss (asumiendo que ya está en hora de Perú)
                try {
                    SimpleDateFormat formatoSimple = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    formatoSimple.setTimeZone(TimeZone.getTimeZone("America/Lima")); // Ya en hora de Perú
                    Date fecha = formatoSimple.parse(fechaOriginal);
                    return outputFormat.format(fecha);
                } catch (ParseException e3) {
                    android.util.Log.e("RecibosAdapter", "No se pudo parsear la fecha: " + fechaOriginal);
                    // Si no se puede parsear con ningún formato, devolver la fecha original
                    return fechaOriginal;
                }
            }
        }
    }
    
    private String formatearFechaConHora(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "Fecha no disponible";
        }
        
        try {
            // Intentar parsear con formato ISO (2025-08-23T18:59:34.000Z)
            Date fecha = inputFormat.parse(fechaOriginal);
            return outputFormat.format(fecha);
        } catch (ParseException e) {
            android.util.Log.w("RecibosAdapter", "Error parseando fecha ISO: " + fechaOriginal + ", error: " + e.getMessage());
            
            // Intentar con formato alternativo sin milisegundos
            try {
                SimpleDateFormat formatoAlternativo = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
                formatoAlternativo.setTimeZone(TimeZone.getTimeZone("UTC")); // UTC para entrada
                Date fecha = formatoAlternativo.parse(fechaOriginal);
                return outputFormat.format(fecha);
            } catch (ParseException e2) {
                android.util.Log.w("RecibosAdapter", "Error parseando fecha alternativa: " + fechaOriginal + ", error: " + e2.getMessage());
                
                // Intentar con formato simple yyyy-MM-dd HH:mm:ss (asumiendo que ya está en hora de Perú)
                try {
                    SimpleDateFormat formatoSimple = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    formatoSimple.setTimeZone(TimeZone.getTimeZone("America/Lima")); // Ya en hora de Perú
                    Date fecha = formatoSimple.parse(fechaOriginal);
                    return outputFormat.format(fecha);
                } catch (ParseException e3) {
                    android.util.Log.e("RecibosAdapter", "No se pudo parsear la fecha: " + fechaOriginal);
                    // Si no se puede parsear con ningún formato, devolver la fecha original
                    return fechaOriginal;
                }
            }
        }
    }
    
    private String formatearFechaSoloFecha(String fechaOriginal) {
        if (fechaOriginal == null || fechaOriginal.isEmpty()) {
            return "Fecha no disponible";
        }
        
        // Crear formato solo para fecha (sin hora) para compatibilidad
        SimpleDateFormat formatoSoloFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        formatoSoloFecha.setTimeZone(TimeZone.getTimeZone("America/Lima"));
        
        try {
            // Intentar parsear con formato ISO (2025-08-23T18:59:34.000Z)
            Date fecha = inputFormat.parse(fechaOriginal);
            return formatoSoloFecha.format(fecha);
        } catch (ParseException e) {
            android.util.Log.w("RecibosAdapter", "Error parseando fecha ISO: " + fechaOriginal + ", error: " + e.getMessage());
            
            // Intentar con formato alternativo sin milisegundos
            try {
                SimpleDateFormat formatoAlternativo = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
                formatoAlternativo.setTimeZone(TimeZone.getTimeZone("UTC")); // UTC para entrada
                Date fecha = formatoAlternativo.parse(fechaOriginal);
                return formatoSoloFecha.format(fecha);
            } catch (ParseException e2) {
                android.util.Log.w("RecibosAdapter", "Error parseando fecha alternativa: " + fechaOriginal + ", error: " + e2.getMessage());
                
                // Intentar con formato simple yyyy-MM-dd HH:mm:ss (asumiendo que ya está en hora de Perú)
                try {
                    SimpleDateFormat formatoSimple = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    formatoSimple.setTimeZone(TimeZone.getTimeZone("America/Lima")); // Ya en hora de Perú
                    Date fecha = formatoSimple.parse(fechaOriginal);
                    return formatoSoloFecha.format(fecha);
                } catch (ParseException e3) {
                    android.util.Log.e("RecibosAdapter", "No se pudo parsear la fecha: " + fechaOriginal);
                    // Si no se puede parsear con ningún formato, devolver solo la parte de fecha
                    if (fechaOriginal.length() >= 10) {
                        return fechaOriginal.substring(0, 10).replace("-", "/");
                    }
                    return fechaOriginal;
                }
            }
        }
    }
    
    public static class ReciboViewHolder extends RecyclerView.ViewHolder {
        TextView txtNumeroRecibo, txtNumeroComprobante, txtClienteNombre, txtFecha;
        TextView txtMonto, txtTipoPago, txtInfoAdicional;
        MaterialButton btnCompartirRecibo;
        
        public ReciboViewHolder(@NonNull View itemView) {
            super(itemView);
            
            txtNumeroRecibo = itemView.findViewById(R.id.txtNumeroRecibo);
            txtNumeroComprobante = itemView.findViewById(R.id.txtNumeroComprobante);
            txtClienteNombre = itemView.findViewById(R.id.txtClienteNombre);
            txtFecha = itemView.findViewById(R.id.txtFecha);
            txtMonto = itemView.findViewById(R.id.txtMonto);
            txtTipoPago = itemView.findViewById(R.id.txtTipoPago);
            txtInfoAdicional = itemView.findViewById(R.id.txtInfoAdicional);
            btnCompartirRecibo = itemView.findViewById(R.id.btnCompartirRecibo);
        }
    }
}
package com.sales.miscomprobantes;

import java.util.Date;

public class ReciboDigital {
    // Datos del recibo
    private String numeroRecibo;
    private String numeroComprobante;
    private String fechaGeneracion;
    private String estado; // "procesado" por defecto
    
    // Datos del cliente
    private String clienteNombre;
    private String clienteDocumento;
    
    // Datos del vendedor/usuario
    private Integer idVendedor;
    private String vendedorNombre;
    private String vendedorCodigo;
    private String vendedorDni;
    
    // Nuevos campos del vendedor del stored procedure
    private String numeroTelefono;
    private Integer idCanal;
    private String canal;
    private Integer idGrupoVentas;
    private String grupoVentas;
    
    // Datos financieros
    private Double saldoTotal;
    private Double montoPagado;
    private String tipoPago; // "cancelacion" o "amortizacion"
    private String metodoPago; // "Efectivo", "Cheque", "Depósito", etc.
    private String numeroCheque;
    private String numeroCuenta;
    private Integer diasPago;
    
    // Datos del documento
    private String tipoDocumento; // "Boleta" o "Factura"
    
    // Firmas (como base64)
    private String firmaVendedor;
    private String firmaCliente;
    
    // Constructor vacío
    public ReciboDigital() {
        this.estado = "procesado"; // Estado por defecto
    }
    
    // Constructor completo
    public ReciboDigital(String numeroRecibo, String numeroComprobante, String fechaGeneracion,
                        String clienteNombre, String vendedorNombre, String vendedorCodigo, 
                        String vendedorDni, Double saldoTotal, Double montoPagado, 
                        String tipoPago, String metodoPago, Integer diasPago, 
                        String tipoDocumento) {
        this.numeroRecibo = numeroRecibo;
        this.numeroComprobante = numeroComprobante;
        this.fechaGeneracion = fechaGeneracion;
        this.clienteNombre = clienteNombre;
        this.vendedorNombre = vendedorNombre;
        this.vendedorCodigo = vendedorCodigo;
        this.vendedorDni = vendedorDni;
        this.saldoTotal = saldoTotal;
        this.montoPagado = montoPagado;
        this.tipoPago = tipoPago;
        this.metodoPago = metodoPago;
        this.diasPago = diasPago;
        this.tipoDocumento = tipoDocumento;
        this.estado = "procesado";
    }
    
    // Getters
    public String getNumeroRecibo() {
        return numeroRecibo;
    }
    
    public String getNumeroComprobante() {
        return numeroComprobante;
    }
    
    public String getFechaGeneracion() {
        return fechaGeneracion;
    }
    
    public String getEstado() {
        return estado;
    }
    
    public String getClienteNombre() {
        return clienteNombre;
    }
    
    public String getClienteDocumento() {
        return clienteDocumento;
    }
    
    public Integer getIdVendedor() {
        return idVendedor;
    }
    
    public String getVendedorNombre() {
        return vendedorNombre;
    }
    
    public String getVendedorCodigo() {
        return vendedorCodigo;
    }
    
    public String getVendedorDni() {
        return vendedorDni;
    }
    
    public String getNumeroTelefono() {
        return numeroTelefono;
    }
    
    public Integer getIdCanal() {
        return idCanal;
    }
    
    public String getCanal() {
        return canal;
    }
    
    public Integer getIdGrupoVentas() {
        return idGrupoVentas;
    }
    
    public String getGrupoVentas() {
        return grupoVentas;
    }
    
    public Double getSaldoTotal() {
        return saldoTotal;
    }
    
    public Double getMontoPagado() {
        return montoPagado;
    }
    
    public String getTipoPago() {
        return tipoPago;
    }
    
    public String getMetodoPago() {
        return metodoPago;
    }
    
    public String getNumeroCheque() {
        return numeroCheque;
    }
    
    public String getNumeroCuenta() {
        return numeroCuenta;
    }
    
    public Integer getDiasPago() {
        return diasPago;
    }
    
    public String getTipoDocumento() {
        return tipoDocumento;
    }
    
    public String getFirmaVendedor() {
        return firmaVendedor;
    }
    
    public String getFirmaCliente() {
        return firmaCliente;
    }
    
    // Setters
    public void setNumeroRecibo(String numeroRecibo) {
        this.numeroRecibo = numeroRecibo;
    }
    
    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }
    
    public void setFechaGeneracion(String fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }
    
    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }
    
    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }
    
    public void setIdVendedor(Integer idVendedor) {
        this.idVendedor = idVendedor;
    }
    
    public void setVendedorNombre(String vendedorNombre) {
        this.vendedorNombre = vendedorNombre;
    }
    
    public void setVendedorCodigo(String vendedorCodigo) {
        this.vendedorCodigo = vendedorCodigo;
    }
    
    public void setVendedorDni(String vendedorDni) {
        this.vendedorDni = vendedorDni;
    }
    
    public void setNumeroTelefono(String numeroTelefono) {
        this.numeroTelefono = numeroTelefono;
    }
    
    public void setIdCanal(Integer idCanal) {
        this.idCanal = idCanal;
    }
    
    public void setCanal(String canal) {
        this.canal = canal;
    }
    
    public void setIdGrupoVentas(Integer idGrupoVentas) {
        this.idGrupoVentas = idGrupoVentas;
    }
    
    public void setGrupoVentas(String grupoVentas) {
        this.grupoVentas = grupoVentas;
    }
    
    public void setSaldoTotal(Double saldoTotal) {
        this.saldoTotal = saldoTotal;
    }
    
    public void setMontoPagado(Double montoPagado) {
        this.montoPagado = montoPagado;
    }
    
    public void setTipoPago(String tipoPago) {
        this.tipoPago = tipoPago;
    }
    
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    
    public void setNumeroCheque(String numeroCheque) {
        this.numeroCheque = numeroCheque;
    }
    
    public void setNumeroCuenta(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }
    
    public void setDiasPago(Integer diasPago) {
        this.diasPago = diasPago;
    }
    
    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }
    
    public void setFirmaVendedor(String firmaVendedor) {
        this.firmaVendedor = firmaVendedor;
    }
    
    public void setFirmaCliente(String firmaCliente) {
        this.firmaCliente = firmaCliente;
    }
    
    @Override
    public String toString() {
        return "ReciboDigital{" +
                "numeroRecibo='" + numeroRecibo + '\'' +
                ", numeroComprobante='" + numeroComprobante + '\'' +
                ", clienteNombre='" + clienteNombre + '\'' +
                ", clienteDocumento='" + clienteDocumento + '\'' +
                ", vendedorNombre='" + vendedorNombre + '\'' +
                ", vendedorTelef='" + numeroTelefono + '\'' +
                ", idCanal=" + idCanal +
                ", canal='" + canal + '\'' +
                ", idGrupoVentas=" + idGrupoVentas +
                ", grupoVentas='" + grupoVentas + '\'' +
                ", montoPagado=" + montoPagado +
                ", tipoPago='" + tipoPago + '\'' +
                ", estado='" + estado + '\'' +
                '}';
    }
    
    /**
     * Convierte el modelo ReciboDigital a formato JSON
     * para ser enviado a la API de Node.js
     * @return String JSON con todos los datos del recibo
     */
    public String toJSON() {
        try {
            org.json.JSONObject json = new org.json.JSONObject();
            
            // Datos del recibo
            json.put("numeroRecibo", numeroRecibo);
            json.put("numeroComprobante", numeroComprobante);
            json.put("fechaGeneracion", fechaGeneracion);
            json.put("estado", estado);
            
            // Datos del cliente
            json.put("clienteNombre", clienteNombre);
            json.put("clienteDocumento", clienteDocumento);
            
            // Datos del vendedor/usuario
            json.put("idVendedor", idVendedor);
            json.put("vendedorNombre", vendedorNombre);
            json.put("vendedorCodigo", vendedorCodigo);
            json.put("vendedorDni", vendedorDni);
            
            // Nuevos campos del vendedor (requeridos por la API actualizada)
            json.put("vendedorTelef", numeroTelefono);
            json.put("idCanal", idCanal);
            json.put("canal", canal);
            json.put("idGrupoVentas", idGrupoVentas);
            json.put("grupoVentas", grupoVentas);
            
            // Datos financieros
            json.put("saldoTotal", saldoTotal);
            json.put("montoPagado", montoPagado);
            json.put("tipoPago", tipoPago);
            json.put("metodoPago", metodoPago);
            json.put("numeroCheque", numeroCheque);
            json.put("numeroCuenta", numeroCuenta);
            json.put("diasPago", diasPago);
            
            // Datos del documento
            json.put("tipoDocumento", tipoDocumento);
            
            // Firmas comprimidas para reducir tamaño del payload
            json.put("firmaVendedor", comprimirFirma(firmaVendedor));
            json.put("firmaCliente", comprimirFirma(firmaCliente));
            
            return json.toString();
            
        } catch (Exception e) {
            android.util.Log.e("ReciboDigital", "Error al convertir a JSON: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Comprime una firma base64 para reducir el tamaño del payload
     * Redimensiona y comprime la imagen para evitar PayloadTooLargeError
     */
    private String comprimirFirma(String firmaBase64) {
        if (firmaBase64 == null || firmaBase64.isEmpty()) {
            return firmaBase64;
        }
        
        try {
            // Decodificar base64 a bitmap
            byte[] decodedBytes = android.util.Base64.decode(firmaBase64, android.util.Base64.DEFAULT);
            android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            
            if (bitmap == null) {
                android.util.Log.w("ReciboDigital", "No se pudo decodificar la firma, usando original");
                return firmaBase64; // Retornar original si falla
            }
            
            // Redimensionar si es muy grande (máximo 400x200 para optimizar)
            int maxWidth = 400;
            int maxHeight = 200;
            
            if (bitmap.getWidth() > maxWidth || bitmap.getHeight() > maxHeight) {
                float scaleWidth = (float) maxWidth / bitmap.getWidth();
                float scaleHeight = (float) maxHeight / bitmap.getHeight();
                float scale = Math.min(scaleWidth, scaleHeight);
                
                int newWidth = Math.round(bitmap.getWidth() * scale);
                int newHeight = Math.round(bitmap.getHeight() * scale);
                
                bitmap = android.graphics.Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
            }
            
            // Comprimir a JPEG con calidad 70% para reducir tamaño
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, outputStream);
            byte[] compressedBytes = outputStream.toByteArray();
            
            // Convertir de vuelta a base64
            String compressedBase64 = android.util.Base64.encodeToString(compressedBytes, android.util.Base64.DEFAULT);
            
            android.util.Log.d("ReciboDigital", "Firma comprimida: " + firmaBase64.length() + " -> " + compressedBase64.length() + " bytes (" + 
                Math.round(((float)(firmaBase64.length() - compressedBase64.length()) / firmaBase64.length()) * 100) + "% reducción)");
            
            return compressedBase64;
            
        } catch (Exception e) {
            android.util.Log.e("ReciboDigital", "Error comprimiendo firma: " + e.getMessage());
            return firmaBase64; // Retornar original si falla
        }
    }
    
    /**
     * Valida que el tamaño del JSON no exceda el límite para evitar PayloadTooLargeError
     * @return true si el payload es aceptable, false si es demasiado grande
     */
    public boolean validarTamanoPayload() {
        String json = toJSON();
        if (json == null) {
            android.util.Log.e("ReciboDigital", "No se pudo generar JSON para validación");
            return false;
        }
        
        int tamanoBytes = json.getBytes().length;
        int limiteBytes = 4 * 1024 * 1024; // 4MB límite seguro
        
        android.util.Log.d("ReciboDigital", "Tamaño del payload: " + tamanoBytes + " bytes (" + 
            Math.round(tamanoBytes / 1024.0) + " KB)");
        
        if (tamanoBytes > limiteBytes) {
            android.util.Log.w("ReciboDigital", "Payload demasiado grande: " + tamanoBytes + " > " + limiteBytes + " bytes");
            return false;
        }
        
        return true;
    }
}
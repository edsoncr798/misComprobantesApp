package com.sales.miscomprobantes;

import com.google.gson.annotations.SerializedName;

public class ComprobanteResponse {
    private Integer IdCp;
    private String NumCp;
    private Double Total;
    private Integer IdTipoCp;
    private Double Saldo;
    private String NombreCliente;
    @SerializedName("DocCliente")
    private String DocumentoIdentidad;
    private String NombreResponsable;

    private String Fecha;
    private String FechaVencimiento;
    private Integer DiasPagoDesdeEntrega;

    // Constructor vacío
    public ComprobanteResponse() {
    }

    // Constructor con todos los parámetros
    public ComprobanteResponse(Integer idCp, String numCp, Double total, Integer idTipoCp, 
                              Double saldo, String nombreCliente, String documentoIdentidad, 
                              String nombreResponsable, String fecha, String fechaVencimiento, 
                              Integer diasPagoDesdeEntrega) {
        this.IdCp = idCp;
        this.NumCp = numCp;
        this.Total = total;
        this.IdTipoCp = idTipoCp;
        this.Saldo = saldo;
        this.NombreCliente = nombreCliente;
        this.DocumentoIdentidad = documentoIdentidad;
        this.NombreResponsable = nombreResponsable;
        this.Fecha = fecha;
        this.FechaVencimiento = fechaVencimiento;
        this.DiasPagoDesdeEntrega = diasPagoDesdeEntrega;
    }

    // Getters
    public Integer getIdCp() {
        return IdCp;
    }

    public String getNumCp() {
        return NumCp;
    }

    public Double getTotal() {
        return Total;
    }

    public Integer getIdTipoCp() {
        return IdTipoCp;
    }

    public Double getSaldo() {
        return Saldo;
    }

    public String getNombreCliente() {
        return NombreCliente;
    }

    public String getDocumentoIdentidad() {
        return DocumentoIdentidad;
    }

    public String getNombreResponsable() {
        return NombreResponsable;
    }



    public String getFecha() {
        return Fecha;
    }

    public String getFechaVencimiento() {
        return FechaVencimiento;
    }

    public Integer getDiasPagoDesdeEntrega() {
        return DiasPagoDesdeEntrega;
    }

    // Setters
    public void setIdCp(Integer idCp) {
        this.IdCp = idCp;
    }

    public void setNumCp(String numCp) {
        this.NumCp = numCp;
    }

    public void setTotal(Double total) {
        this.Total = total;
    }

    public void setIdTipoCp(Integer idTipoCp) {
        this.IdTipoCp = idTipoCp;
    }

    public void setSaldo(Double saldo) {
        this.Saldo = saldo;
    }

    public void setNombreCliente(String nombreCliente) {
        this.NombreCliente = nombreCliente;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        this.DocumentoIdentidad = documentoIdentidad;
    }

    public void setNombreResponsable(String nombreResponsable) {
        this.NombreResponsable = nombreResponsable;
    }



    public void setFecha(String fecha) {
        this.Fecha = fecha;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.FechaVencimiento = fechaVencimiento;
    }

    public void setDiasPagoDesdeEntrega(Integer diasPagoDesdeEntrega) {
        this.DiasPagoDesdeEntrega = diasPagoDesdeEntrega;
    }

    // Método para convertir a cabeceraComprobante (compatibilidad)
    public cabeceraComprobante toCabeceraComprobante() {
        android.util.Log.d("DOCUMENTO_DEBUG", "=== INICIO CONVERSIÓN toCabeceraComprobante() ===");
        android.util.Log.d("DOCUMENTO_DEBUG", "ComprobanteResponse.DocumentoIdentidad: '" + this.DocumentoIdentidad + "'");
        android.util.Log.d("DOCUMENTO_DEBUG", "ComprobanteResponse.NombreCliente: '" + this.NombreCliente + "'");
        
        cabeceraComprobante cabecera = new cabeceraComprobante();
        cabecera.setNumCp(this.NumCp);
        cabecera.setTotal(this.Total);
        cabecera.setSaldo(this.Saldo);
        cabecera.setNombreCliente(this.NombreCliente);
        cabecera.setDocumentoIdentidad(this.DocumentoIdentidad);
        cabecera.setNombreResponsable(this.NombreResponsable);
        cabecera.setFecha(this.Fecha);
        cabecera.setFechaVencimiento(this.FechaVencimiento);
        cabecera.setDias(this.DiasPagoDesdeEntrega);
        
        android.util.Log.d("DOCUMENTO_DEBUG", "CabeceraComprobante.getDocumentoIdentidad(): '" + cabecera.getDocumentoIdentidad() + "'");
        android.util.Log.d("DOCUMENTO_DEBUG", "CabeceraComprobante.getNombreCliente(): '" + cabecera.getNombreCliente() + "'");
        android.util.Log.d("DOCUMENTO_DEBUG", "=== FIN CONVERSIÓN toCabeceraComprobante() ===");
        
        return cabecera;
    }
}
package com.sales.miscomprobantes;

public class cabeceraComprobante {
    private String NumCp;
    private Double Total;
    private Double Saldo;
    private String NombreCliente;
    private String DocumentoIdentidad;
    private String NombreResponsable;
    private String Fecha;
    private String FechaVencimiento;
    private Integer Dias;
    private String VendedorOrigen;

    // Métodos getter existentes
    public String getNumCp() {
        return NumCp;
    }

    public Double getTotal() {
        return Total;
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

    public Integer getDias() {
        return Dias;
    }

    public String getVendedorOrigen() {
        return VendedorOrigen;
    }

    public Double getSaldo() {
        return Saldo;
    }

    // Métodos setter que necesitas agregar
    public void setNumCp(String numCp) {
        NumCp = numCp;
    }

    public void setTotal(Double total) {
        Total = total;
    }

    public void setSaldo(Double saldo) {
        Saldo = saldo;
    }

    public void setNombreCliente(String nombreCliente) {
        NombreCliente = nombreCliente;
    }

    public void setDocumentoIdentidad(String documentoIdentidad) {
        DocumentoIdentidad = documentoIdentidad;
    }

    public void setNombreResponsable(String nombreResponsable) {
        NombreResponsable = nombreResponsable;
    }

    public void setFecha(String fecha) {
        Fecha = fecha;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        FechaVencimiento = fechaVencimiento;
    }

    public void setDias(Integer dias) {
        Dias = dias;
    }

    public void setVendedorOrigen(String vendedorOrigen) {
        VendedorOrigen = vendedorOrigen;
    }
}

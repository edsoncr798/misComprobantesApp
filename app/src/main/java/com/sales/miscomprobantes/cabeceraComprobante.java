package com.sales.miscomprobantes;

public class cabeceraComprobante {
    private String NumCp;
    private Double Total;
    private Double Saldo;
    private String NombreCliente;
    private String NombreResponsable;
    private String Fecha;
    private String FechaVencimiento;
    private Integer Dias;
    private String VendedorOrigen;

    public String getNumCp() {
        return NumCp;
    }

    public Double getTotal() {
        return Total;
    }

    public String getNombreCliente() {
        return NombreCliente;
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
}

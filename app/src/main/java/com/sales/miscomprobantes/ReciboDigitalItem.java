package com.sales.miscomprobantes;

import java.io.Serializable;

public class ReciboDigitalItem implements Serializable {
    // Información básica del recibo (nombres según la API)
    private int ReciboId;
    private String NumeroRecibo;
    private String NumeroComprobante;
    private String FechaGeneracion;
    private String Estado;
    
    // Información del cliente
    private String ClienteNombre;
    private String ClienteDocumento;
    
    // Información del vendedor
    private String VendedorNombre;
    private String VendedorCodigo;
    private int IdVendedor;
    private String VendedorDni;
    
    // Información adicional del vendedor (nuevos campos)
    private String NumeroTelefono;
    private int IdCanal;
    private String Canal;
    private int IdGrupoVentas;
    private String GrupoVentas;
    
    // Información financiera
    private double SaldoTotal;
    private double MontoPagado;
    private String TipoPago;
    private String MetodoPago;
    private String NumeroCheque;
    private String NumeroCuenta;
    
    // Información del documento
    private String TipoDocumento;
    private int DiasPago;
    
    // Campos calculados (opcionales)
    private String TipoPagoDescripcion;
    private double SaldoPendiente;
    private String EstadoPago;
    
    // Firmas digitales (Base64)
    private String FirmaVendedor;
    private String FirmaCliente;

    // Constructor vacío
    public ReciboDigitalItem() {
    }

    // Getters
    public int getId() {
        return ReciboId;
    }

    public String getNumeroRecibo() {
        return NumeroRecibo;
    }

    public String getNumeroComprobante() {
        return NumeroComprobante;
    }

    public String getFechaGeneracion() {
        return FechaGeneracion;
    }

    public String getEstado() {
        return Estado;
    }

    public String getClienteNombre() {
        return ClienteNombre;
    }

    public String getClienteDocumento() {
        return ClienteDocumento;
    }

    public String getVendedorNombre() {
        return VendedorNombre;
    }

    public String getVendedorCodigo() {
        return VendedorCodigo;
    }

    public int getIdVendedor() {
        return IdVendedor;
    }

    public String getVendedorDni() {
        return VendedorDni;
    }
    
    public String getNumeroTelefono() {
        return NumeroTelefono;
    }
    
    public int getIdCanal() {
        return IdCanal;
    }
    
    public String getCanal() {
        return Canal;
    }
    
    public int getIdGrupoVentas() {
        return IdGrupoVentas;
    }
    
    public String getGrupoVentas() {
        return GrupoVentas;
    }

    public double getSaldoTotal() {
        return SaldoTotal;
    }

    public double getMontoPagado() {
        return MontoPagado;
    }

    public String getTipoPago() {
        return TipoPago;
    }

    public String getMetodoPago() {
        return MetodoPago;
    }

    public String getNumeroCheque() {
        return NumeroCheque;
    }

    public String getNumeroCuenta() {
        return NumeroCuenta;
    }

    public String getTipoDocumento() {
        return TipoDocumento;
    }

    public int getDiasPago() {
        return DiasPago;
    }

    public String getTipoPagoDescripcion() {
        return TipoPagoDescripcion;
    }

    public double getSaldoPendiente() {
        return SaldoPendiente;
    }

    public String getEstadoPago() {
        return EstadoPago;
    }
    
    public String getFirmaVendedor() {
        return FirmaVendedor;
    }
    
    public String getFirmaCliente() {
        return FirmaCliente;
    }

    // Setters
    public void setId(int id) {
        this.ReciboId = id;
    }

    public void setNumeroRecibo(String numeroRecibo) {
        this.NumeroRecibo = numeroRecibo;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.NumeroComprobante = numeroComprobante;
    }

    public void setFechaGeneracion(String fechaGeneracion) {
        this.FechaGeneracion = fechaGeneracion;
    }

    public void setEstado(String estado) {
        this.Estado = estado;
    }

    public void setClienteNombre(String clienteNombre) {
        this.ClienteNombre = clienteNombre;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.ClienteDocumento = clienteDocumento;
    }

    public void setVendedorNombre(String vendedorNombre) {
        this.VendedorNombre = vendedorNombre;
    }

    public void setVendedorCodigo(String vendedorCodigo) {
        this.VendedorCodigo = vendedorCodigo;
    }

    public void setIdVendedor(int idVendedor) {
        this.IdVendedor = idVendedor;
    }

    public void setVendedorDni(String vendedorDni) {
        this.VendedorDni = vendedorDni;
    }
    
    public void setNumeroTelefono(String numeroTelefono) {
        this.NumeroTelefono = numeroTelefono;
    }
    
    public void setIdCanal(int idCanal) {
        this.IdCanal = idCanal;
    }
    
    public void setCanal(String canal) {
        this.Canal = canal;
    }
    
    public void setIdGrupoVentas(int idGrupoVentas) {
        this.IdGrupoVentas = idGrupoVentas;
    }
    
    public void setGrupoVentas(String grupoVentas) {
        this.GrupoVentas = grupoVentas;
    }

    public void setSaldoTotal(double saldoTotal) {
        this.SaldoTotal = saldoTotal;
    }

    public void setMontoPagado(double montoPagado) {
        this.MontoPagado = montoPagado;
    }

    public void setTipoPago(String tipoPago) {
        this.TipoPago = tipoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.MetodoPago = metodoPago;
    }

    public void setNumeroCheque(String numeroCheque) {
        this.NumeroCheque = numeroCheque;
    }

    public void setNumeroCuenta(String numeroCuenta) {
        this.NumeroCuenta = numeroCuenta;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.TipoDocumento = tipoDocumento;
    }

    public void setDiasPago(int diasPago) {
        this.DiasPago = diasPago;
    }

    public void setTipoPagoDescripcion(String tipoPagoDescripcion) {
        this.TipoPagoDescripcion = tipoPagoDescripcion;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        this.SaldoPendiente = saldoPendiente;
    }

    public void setEstadoPago(String estadoPago) {
        this.EstadoPago = estadoPago;
    }
    
    public void setFirmaVendedor(String firmaVendedor) {
        this.FirmaVendedor = firmaVendedor;
    }
    
    public void setFirmaCliente(String firmaCliente) {
        this.FirmaCliente = firmaCliente;
    }

    @Override
    public String toString() {
        return "ReciboDigitalItem{" +
                "ReciboId=" + ReciboId +
                ", NumeroRecibo='" + NumeroRecibo + '\'' +
                ", ClienteNombre='" + ClienteNombre + '\'' +
                ", MontoPagado=" + MontoPagado +
                ", FechaGeneracion='" + FechaGeneracion + '\'' +
                '}';
    }
}
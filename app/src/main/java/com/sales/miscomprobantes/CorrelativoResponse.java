package com.sales.miscomprobantes;

public class CorrelativoResponse {
    private boolean success;
    private String message;
    private String numeroCorrelativo;
    private int httpStatusCode;
    
    // Constructor vacío
    public CorrelativoResponse() {
    }
    
    // Constructor completo
    public CorrelativoResponse(boolean success, String message, String numeroCorrelativo) {
        this.success = success;
        this.message = message;
        this.numeroCorrelativo = numeroCorrelativo;
    }
    
    // Getters
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public String getNumeroCorrelativo() {
        return numeroCorrelativo;
    }
    
    public int getHttpStatusCode() {
        return httpStatusCode;
    }
    
    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public void setNumeroCorrelativo(String numeroCorrelativo) {
        this.numeroCorrelativo = numeroCorrelativo;
    }
    
    public void setHttpStatusCode(int httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }
    
    // Métodos de utilidad
    public boolean isHttpSuccess() {
        return httpStatusCode >= 200 && httpStatusCode < 300;
    }
    
    public boolean isServerError() {
        return httpStatusCode >= 500;
    }
    
    public boolean isClientError() {
        return httpStatusCode >= 400 && httpStatusCode < 500;
    }
    
    @Override
    public String toString() {
        return "CorrelativoResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", numeroCorrelativo='" + numeroCorrelativo + '\'' +
                ", httpStatusCode=" + httpStatusCode +
                '}';
    }
}
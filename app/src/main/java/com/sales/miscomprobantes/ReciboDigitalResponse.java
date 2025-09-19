package com.sales.miscomprobantes;

public class ReciboDigitalResponse {
    private boolean success;
    private String message;
    private Object data;
    private int httpStatusCode;
    
    // Constructor vacío
    public ReciboDigitalResponse() {}
    
    // Constructor con parámetros
    public ReciboDigitalResponse(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    // Getters
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Object getData() {
        return data;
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
    
    public void setData(Object data) {
        this.data = data;
    }
    
    public void setHttpStatusCode(int httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }
    
    // Métodos de utilidad
    public boolean isHttpSuccess() {
        return httpStatusCode >= 200 && httpStatusCode < 300;
    }
    
    public boolean isDuplicateError() {
        return httpStatusCode == 409;
    }
    
    public boolean isValidationError() {
        return httpStatusCode == 400;
    }
    
    public boolean isAuthError() {
        return httpStatusCode == 401 || httpStatusCode == 403;
    }
    
    @Override
    public String toString() {
        return "ReciboDigitalResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", httpStatusCode=" + httpStatusCode +
                '}';
    }
}
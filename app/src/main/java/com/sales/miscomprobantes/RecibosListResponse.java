package com.sales.miscomprobantes;

import java.util.List;

public class RecibosListResponse {
    private boolean success;
    private String message;
    private List<ReciboDigitalItem> data;
    private int httpStatusCode;

    // Constructor
    public RecibosListResponse() {
    }

    // Getters
    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public List<ReciboDigitalItem> getData() {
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

    public void setData(List<ReciboDigitalItem> data) {
        this.data = data;
    }

    public void setHttpStatusCode(int httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    // Métodos de utilidad
    public boolean isHttpSuccess() {
        return httpStatusCode >= 200 && httpStatusCode < 300;
    }

    @Override
    public String toString() {
        return "RecibosListResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", data=" + (data != null ? data.size() + " items" : "null") +
                ", httpStatusCode=" + httpStatusCode +
                '}';
    }
}
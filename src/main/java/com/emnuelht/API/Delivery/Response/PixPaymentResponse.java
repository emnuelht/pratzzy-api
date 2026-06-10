package com.emnuelht.API.Delivery.Response;

public class PixPaymentResponse {
    private Boolean success;
    private Long id;
    private String status;
    private String qr_code;
    private String qr_code_base64;

    public PixPaymentResponse(Boolean success, Long id, String status, String qr_code, String qr_code_base64) {
        this.success = success;
        this.id = id;
        this.status = status;
        this.qr_code = qr_code;
        this.qr_code_base64 = qr_code_base64;
    }

    // Getters and Setters
    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getQr_code() {
        return qr_code;
    }

    public void setQr_code(String qr_code) {
        this.qr_code = qr_code;
    }

    public String getQr_code_base64() {
        return qr_code_base64;
    }

    public void setQr_code_base64(String qr_code_base64) {
        this.qr_code_base64 = qr_code_base64;
    }
}

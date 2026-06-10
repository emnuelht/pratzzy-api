package com.emnuelht.API.Delivery.Response;

public class ErrorResponse {
    private boolean success = false;
    private String message;
    private String code;
    private String path;
    private long timestamp;
    private Object errors;

    public ErrorResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public ErrorResponse(String message, String code, String path, Object errors) {
        this.message = message;
        this.code = code;
        this.path = path;
        this.errors = errors;
        this.timestamp = System.currentTimeMillis();
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public Object getErrors() { return errors; }
    public void setErrors(Object errors) { this.errors = errors; }
}

package com.emnuelht.API.Delivery.Response;

import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse<T> {
    private boolean success;
    private T data;
    private Map<String, Object> meta;

    public HttpResponse(boolean success) {
        this.success = success;
    }

    public HttpResponse(boolean success, T data) {
        this.success = success;
        this.data = data;
    }

    public static <T> HttpResponse<T> success() {
        return new HttpResponse<>(true);
    }

    public static <T> HttpResponse<T> success(T data) {
        return new HttpResponse<>(true, data);
    }

    public static <T> HttpResponse<T> error() {
        return new HttpResponse<>(false);
    }

    public static <T> HttpResponse<T> error(T data) {
        return new HttpResponse<>(false, data);
    }

    public HttpResponse<T> addMeta(String key, Object value) {
        if (meta == null) {
            meta = new LinkedHashMap<>();
        }
        meta.put(key, value);
        return this;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }
}

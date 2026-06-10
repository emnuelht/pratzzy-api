package com.emnuelht.API.Delivery.Request.Store.Products;

import jakarta.validation.constraints.NotBlank;

public class UploadImageProductRequest {
    @NotBlank(message = "ID é Obrigatório!")
    private String id;
    private String base64Image;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBase64Image() {
        return base64Image;
    }

    public void setBase64Image(String base64Image) {
        this.base64Image = base64Image;
    }
}

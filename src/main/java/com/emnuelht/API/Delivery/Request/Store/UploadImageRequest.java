package com.emnuelht.API.Delivery.Request.Store;

/**
 * Request para upload de logo em base64
 */
public class UploadImageRequest {
    private String base64Image;

    public String getBase64Image() {
        return base64Image;
    }

    public void setBase64Image(String base64Image) {
        this.base64Image = base64Image;
    }
}

package com.emnuelht.API.Delivery.Request.Store;

import java.math.BigDecimal;

public class SettingsDeliveryRequest {
    private BigDecimal deliveryFee;
    private BigDecimal freeDeliveryThreshold;
    private Integer deliveryTimeMin;
    private Integer deliveryTimeMax;

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getFreeDeliveryThreshold() {
        return freeDeliveryThreshold;
    }

    public void setFreeDeliveryThreshold(BigDecimal freeDeliveryThreshold) {
        this.freeDeliveryThreshold = freeDeliveryThreshold;
    }

    public Integer getDeliveryTimeMin() {
        return deliveryTimeMin;
    }

    public void setDeliveryTimeMin(Integer deliveryTimeMin) {
        this.deliveryTimeMin = deliveryTimeMin;
    }

    public Integer getDeliveryTimeMax() {
        return deliveryTimeMax;
    }

    public void setDeliveryTimeMax(Integer deliveryTimeMax) {
        this.deliveryTimeMax = deliveryTimeMax;
    }
}

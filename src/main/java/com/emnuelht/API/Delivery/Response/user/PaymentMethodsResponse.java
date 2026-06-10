package com.emnuelht.API.Delivery.Response.user;

public class PaymentMethodsResponse {
    private Integer pix;
    private Integer creditCard;
    private Integer debitCard;
    private Integer cash;

    public PaymentMethodsResponse() {
    }

    public PaymentMethodsResponse(Integer pix, Integer creditCard, Integer debitCard, Integer cash) {
        this.pix = pix;
        this.creditCard = creditCard;
        this.debitCard = debitCard;
        this.cash = cash;
    }

    public Integer getPix() {
        return pix;
    }

    public void setPix(Integer pix) {
        this.pix = pix;
    }

    public Integer getCreditCard() {
        return creditCard;
    }

    public void setCreditCard(Integer creditCard) {
        this.creditCard = creditCard;
    }

    public Integer getDebitCard() {
        return debitCard;
    }

    public void setDebitCard(Integer debitCard) {
        this.debitCard = debitCard;
    }

    public Integer getCash() {
        return cash;
    }

    public void setCash(Integer cash) {
        this.cash = cash;
    }
}

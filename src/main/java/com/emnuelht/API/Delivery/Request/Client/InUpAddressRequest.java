package com.emnuelht.API.Delivery.Request.Client;

import jakarta.validation.constraints.NotBlank;

public class InUpAddressRequest {
    private String id;

    @NotBlank(message = "Rua é Obrigatório!")
    private String street;

    @NotBlank(message = "Número é Obrigatório!")
    private String number;

    private String complement;
    private String neighborhood;

    @NotBlank(message = "Cidade é Obrigatório!")
    private String city;

    @NotBlank(message = "Estado é Obrigatório!")
    private String state;

    @NotBlank(message = "CEP é Obrigatório!")
    private String zipCode;

    @NotBlank(message = "Identificação é Obrigatório!")
    private String label;

    private Boolean isDefault;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getComplement() {
        return complement;
    }

    public void setComplement(String complement) {
        this.complement = complement;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public void setNeighborhood(String neighborhood) {
        this.neighborhood = neighborhood;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean aDefault) {
        isDefault = aDefault;
    }
}

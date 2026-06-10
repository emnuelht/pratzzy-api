package com.emnuelht.API.Delivery.Request.Store;

import jakarta.validation.constraints.NotBlank;

public class SettingsRequest {
    @NotBlank(message = "Domínio é obrigatório!")
    private String domain;

    @NotBlank(message = "Nome é obrigatório!")
    private String name;

    private MessageRequest message;
    private String email;
    private String whatsapp;
    private String instagram;

    @NotBlank(message = "Endereço é Obrigatório")
    private String address;

    private String complement;

    @NotBlank(message = "Horário de Funcionamento é Obrigatório")
    private String hoursOperation;

    private String urlLogo;
    private String urlBanner;
    private String colorPrimary;
    private String colorSecondary;
    private Boolean active;

    // Getters e Setters
    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public MessageRequest getMessage() {
        return message;
    }

    public void setMessage(MessageRequest message) {
        this.message = message;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getInstagram() {
        return instagram;
    }

    public void setInstagram(String instagram) {
        this.instagram = instagram;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getComplement() {
        return complement;
    }

    public void setComplement(String complement) {
        this.complement = complement;
    }

    public String getHoursOperation() {
        return hoursOperation;
    }

    public void setHoursOperation(String hoursOperation) {
        this.hoursOperation = hoursOperation;
    }

    public String getUrlLogo() {
        return urlLogo;
    }

    public void setUrlLogo(String urlLogo) {
        this.urlLogo = urlLogo;
    }

    public String getUrlBanner() {
        return urlBanner;
    }

    public void setUrlBanner(String urlBanner) {
        this.urlBanner = urlBanner;
    }

    public String getColorPrimary() {
        return colorPrimary;
    }

    public void setColorPrimary(String colorPrimary) {
        this.colorPrimary = colorPrimary;
    }

    public String getColorSecondary() {
        return colorSecondary;
    }

    public void setColorSecondary(String colorSecondary) {
        this.colorSecondary = colorSecondary;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    // class MessageRequest
    public static class MessageRequest {
        private String messageFooter;
        private String messageBannerTextInitial;
        private String messageBannerTextMarker;
        private String messageBannerTextDescription;

        // getters e setters
        public String getMessageFooter() {
            return messageFooter;
        }

        public void setMessageFooter(String messageFooter) {
            this.messageFooter = messageFooter;
        }

        public String getMessageBannerTextInitial() {
            return messageBannerTextInitial;
        }

        public void setMessageBannerTextInitial(String messageBannerTextInitial) {
            this.messageBannerTextInitial = messageBannerTextInitial;
        }

        public String getMessageBannerTextMarker() {
            return messageBannerTextMarker;
        }

        public void setMessageBannerTextMarker(String messageBannerTextMarker) {
            this.messageBannerTextMarker = messageBannerTextMarker;
        }

        public String getMessageBannerTextDescription() {
            return messageBannerTextDescription;
        }

        public void setMessageBannerTextDescription(String messageBannerTextDescription) {
            this.messageBannerTextDescription = messageBannerTextDescription;
        }
    }
}

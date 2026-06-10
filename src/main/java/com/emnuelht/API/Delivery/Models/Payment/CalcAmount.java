package com.emnuelht.API.Delivery.Models.Payment;

import java.math.BigDecimal;

public record CalcAmount(BigDecimal total, BigDecimal subTotal, BigDecimal deliveryFee, Boolean qualifiesForFreeDelivery) {}

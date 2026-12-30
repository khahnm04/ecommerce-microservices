package com.ecommerce_microservices.payment_service.enums;

public enum Currency {

    VND,
    USD,
    ;

    public String toStripeCode() {
        return name().toLowerCase();
    }

    public boolean isZeroDecimal() {
        return this == VND;
    }

}

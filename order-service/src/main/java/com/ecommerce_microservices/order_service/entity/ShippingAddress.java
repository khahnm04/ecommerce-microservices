package com.ecommerce_microservices.order_service.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddress {

    @Column(name = "shipping_recipient_name", nullable = false)
    private String recipientName;

    @Column(name = "shipping_recipient_phone", nullable = false, length = 20)
    private String recipientPhone;

    @Column(name = "shipping_province", nullable = false)
    private String province;

    @Column(name = "shipping_ward", nullable = false)
    private String ward;

    @Column(name = "shipping_detail_address", length = 500)
    private String detailAddress;

    @Column(name = "shipping_latitude", precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(name = "shipping_longitude", precision = 11, scale = 8)
    private BigDecimal longitude;

}

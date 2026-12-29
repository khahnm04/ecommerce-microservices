package com.ecommerce_microservices.product_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;

public record UpdateAttributeRequest(

    @NotBlank(message = "Code is required")
    String code,

    @NotBlank(message = "Name is required")
    String name,

    @NotBlank(message = "Description is required")
    String description,

    @NotEmpty(message = "Attribute values are required")
    List<@Valid AttributeValueItem> attributeValues

) {

    public record AttributeValueItem(
        UUID id,

        @NotBlank(message = "Label is required")
        String label,

        @NotBlank(message = "Value is required")
        String value
    ) {}

}

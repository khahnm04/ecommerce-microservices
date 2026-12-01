package com.ecommerce_microservices.media_service.dto.response;

import lombok.Builder;

@Builder
public record PreSignedResponse(

    String url,
    String key

) {}

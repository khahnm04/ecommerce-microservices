package com.ecommerce_microservices.event;

import lombok.Builder;

@Builder
public record ProductDeletedEvent(

    String id

) {}

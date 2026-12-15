package com.ecommerce_microservices.event;

import lombok.Builder;
import java.util.UUID;

@Builder
public record AccountCreatedEvent(

    UUID accountId,
    String email

) {}

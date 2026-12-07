package com.ecommerce_microservices.event;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDeletedEvent {

    private String id;

}

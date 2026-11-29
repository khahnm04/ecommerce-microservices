package com.ecommerce_microservices.search_service.dto.response;

import lombok.Builder;
import java.math.BigDecimal;

@Builder
public record PriceStats(

    BigDecimal min,
    BigDecimal max,
    BigDecimal avg,
    long count

) {}

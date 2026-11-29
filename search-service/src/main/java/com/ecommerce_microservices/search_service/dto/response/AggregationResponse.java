package com.ecommerce_microservices.search_service.dto.response;

import lombok.Builder;
import java.util.List;

@Builder
public record AggregationResponse(

    List<CategoryCount> categories,
    PriceStats priceStats,
    List<PriceRangeBucket> priceRanges

) {}

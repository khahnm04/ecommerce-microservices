package com.ecommerce_microservices.notification_service.dto.response;

import lombok.Builder;
import java.util.List;

@Builder
public record SliceResponse<T>(

    int currentPage,
    int pageSize,
    boolean hasNext,
    boolean isLast,
    List<T> content

) {
    public SliceResponse {
        content = content == null ? List.of() : content;
    }
}

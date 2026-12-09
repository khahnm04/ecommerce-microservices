package com.ecommerce_microservices.identity_service.dto.response;

import org.springframework.data.domain.Page;
import java.util.List;

public record PageResponse<T>(

    List<T> content,
    int page,
    int size,
    long totalElements,
    int totalPages,
    boolean first,
    boolean last,
    boolean hasNext,
    boolean hasPrevious

) {

    public static <T> PageResponse<T> fromPage(Page<?> page, List<T> content) {
        return new PageResponse<>(
            content,
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isFirst(),
            page.isLast(),
            page.hasNext(),
            page.hasPrevious()
        );
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return fromPage(page, page.getContent());
    }

}

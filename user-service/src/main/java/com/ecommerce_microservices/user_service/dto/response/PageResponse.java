package com.ecommerce_microservices.user_service.dto.response;

import lombok.Builder;
import org.springframework.data.domain.Page;
import java.util.List;

@Builder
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
        return PageResponse.<T>builder()
            .content(content)
            .page(page.getNumber())
            .size(page.getSize())
            .totalElements(page.getTotalElements())
            .totalPages(page.getTotalPages())
            .first(page.isFirst())
            .last(page.isLast())
            .hasNext(page.hasNext())
            .hasPrevious(page.hasPrevious())
            .build();
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return fromPage(page, page.getContent());
    }

}

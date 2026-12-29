package com.ecommerce_microservices.user_service.util;

public final class PageResponseUtils {

    private PageResponseUtils() {
    }

    public static int normalizePage(int page) {
        return Math.max(1, page);
    }

    public static int normalizeSize(int size) {
        return Math.clamp(size, 1, 100);
    }

}

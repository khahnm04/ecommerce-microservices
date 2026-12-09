package com.ecommerce_microservices.identity_service.util;

public final class PageResponseUtil {

    private PageResponseUtil() {
    }

    public static int normalizePage(int page) {
        return Math.max(1, page);
    }

    public static int normalizeSize(int size) {
        return Math.clamp(size, 1, 100);
    }

}

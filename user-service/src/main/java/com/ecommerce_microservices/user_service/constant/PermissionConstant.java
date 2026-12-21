package com.ecommerce_microservices.user_service.constant;

public final class PermissionConstant {

    // Role
    public static final String ROLE_VIEW = "ROLE:VIEW";
    public static final String ROLE_CREATE = "ROLE:CREATE";
    public static final String ROLE_UPDATE = "ROLE:UPDATE";
    public static final String ROLE_TRASH = "ROLE:TRASH";
    public static final String ROLE_DELETE = "ROLE:DELETE";

    // Admin
    public static final String ADMIN_VIEW = "ADMIN:VIEW";
    public static final String ADMIN_CREATE = "ADMIN:CREATE";
    public static final String ADMIN_UPDATE = "ADMIN:UPDATE";
    public static final String ADMIN_TRASH = "ADMIN:TRASH";
    public static final String ADMIN_DELETE = "ADMIN:DELETE";

    // Customer
    public static final String CUSTOMER_VIEW = "CUSTOMER:VIEW";
    public static final String CUSTOMER_CREATE = "CUSTOMER:CREATE";
    public static final String CUSTOMER_UPDATE = "CUSTOMER:UPDATE";
    public static final String CUSTOMER_TRASH = "CUSTOMER:TRASH";
    public static final String CUSTOMER_DELETE = "CUSTOMER:DELETE";

    private PermissionConstant() {
    }

}

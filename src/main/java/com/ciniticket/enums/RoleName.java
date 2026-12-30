package com.ciniticket.enums;

public enum RoleName {
    ROLE_USER,
    ROLE_VENDOR,
    ROLE_ADMIN;

    public String getCleanName() {
        return name().replace("ROLE_", "");
    }
}

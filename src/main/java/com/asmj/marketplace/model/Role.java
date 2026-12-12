package com.asmj.marketplace.model;

public enum Role {
    ROLE_ADMIN,
    ROLE_VENDOR,
    ROLE_CUSTOMER,
    ROLE_DRIVER,
    // Education roles are additive; legacy CUSTOMER accounts remain valid parent accounts.
    ROLE_SUPER_ADMIN,
    ROLE_TEACHER,
    ROLE_PARENT,
    ROLE_STUDENT
}

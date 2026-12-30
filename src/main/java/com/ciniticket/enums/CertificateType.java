package com.ciniticket.enums;

public enum CertificateType {
    U("U - Universal"),
    UA("UA - Parental Guidance"),
    A("A - Adults Only"),
    S("S - Specialised Audience");

    private final String description;

    CertificateType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

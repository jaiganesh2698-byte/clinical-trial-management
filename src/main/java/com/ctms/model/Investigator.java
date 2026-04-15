package com.ctms.model;

public record Investigator(
        Long id,
        Long siteId,
        String fullName,
        String email
) {
}

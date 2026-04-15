package com.ctms.model;

public record Site(
        Long id,
        Long trialId,
        String name,
        String country
) {
}

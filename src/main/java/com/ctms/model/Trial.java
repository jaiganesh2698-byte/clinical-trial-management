package com.ctms.model;

import java.time.LocalDate;

public record Trial(
        Long id,
        String protocolNumber,
        String title,
        String phase,
        String status,
        LocalDate startDate,
        LocalDate endDate
) {
}

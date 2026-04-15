package com.ctms.model;

import java.time.LocalDate;

public record Participant(
        Long id,
        Long trialId,
        Long siteId,
        String subjectCode,
        LocalDate enrollmentDate,
        String status
) {
}

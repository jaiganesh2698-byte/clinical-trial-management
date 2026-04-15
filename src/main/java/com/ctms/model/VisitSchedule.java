package com.ctms.model;

import java.time.LocalDate;

public record VisitSchedule(
        Long id,
        Long participantId,
        String visitLabel,
        LocalDate scheduledDate,
        LocalDate completedDate,
        String notes
) {
}

package vn.ninhkieupharma.pharmacy.domain.hr;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailabilitySlot(
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        String note) {
}

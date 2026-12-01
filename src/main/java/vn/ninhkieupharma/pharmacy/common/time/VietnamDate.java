package vn.ninhkieupharma.pharmacy.common.time;

import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class VietnamDate {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private VietnamDate() {
    }

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public static LocalDate latestSchedulingDate() {
        return today().plusYears(1);
    }

    public static boolean isSchedulingDateAllowed(LocalDate date) {
        LocalDate today = today();
        return date != null && !date.isBefore(today) && !date.isAfter(today.plusYears(1));
    }

    public static void requireSchedulingDate(LocalDate date, String field) {
        LocalDate today = today();
        LocalDate latestDate = today.plusYears(1);
        if (date == null || date.isBefore(today) || date.isAfter(latestDate)) {
            throw new IllegalArgumentException(Localization.text("%s phải từ %s đến %s.")
                    .formatted(Localization.text(field), today.format(DISPLAY_FORMAT), latestDate.format(DISPLAY_FORMAT)));
        }
    }
}

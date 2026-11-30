package vn.ninhkieupharma.pharmacy.domain.hr;

import java.time.LocalTime;
import java.util.List;

public enum StoreShift {
    MORNING("Ca sáng", LocalTime.of(7, 0), LocalTime.of(12, 0)),
    AFTERNOON("Ca chiều", LocalTime.of(12, 0), LocalTime.of(17, 0)),
    EVENING("Ca tối", LocalTime.of(17, 0), LocalTime.of(22, 0));

    private static final List<StoreShift> STANDARD_SHIFTS =
            List.of(MORNING, AFTERNOON, EVENING);

    private final String label;
    private final LocalTime startTime;
    private final LocalTime endTime;

    StoreShift(String label, LocalTime startTime, LocalTime endTime) {
        this.label = label;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String label() {
        return label;
    }

    public LocalTime startTime() {
        return startTime;
    }

    public LocalTime endTime() {
        return endTime;
    }

    public static List<StoreShift> standardShifts() {
        return STANDARD_SHIFTS;
    }
}

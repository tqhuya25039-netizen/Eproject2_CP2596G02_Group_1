package vn.ninhkieupharma.pharmacy.domain.hr;

import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.common.service.SingleModuleService;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public final class AvailabilityService extends SingleModuleService {
    private final FeatureModuleDAO repository;

    public AvailabilityService(FeatureModuleDAO repository) {
        super(repository, "UC-02");
        this.repository = repository;
    }

    public List<String> findActiveEmployeeNames() {
        return repository.findActiveEmployeeNames();
    }

    public String findCurrentEmployeeName() {
        return repository.findCurrentEmployeeName();
    }

    public int createWeeklyAvailability(LocalDate dateInWeek, List<AvailabilitySlot> slots) {
        LocalDate weekStart = validateWeek(dateInWeek, slots);
        return repository.createWeeklyAvailability(weekStart, List.copyOf(slots));
    }

    public int updateWeeklyAvailability(LocalDate dateInWeek, List<AvailabilitySlot> slots) {
        LocalDate weekStart = validateWeek(dateInWeek, slots);
        return repository.updateWeeklyAvailability(weekStart, List.copyOf(slots));
    }

    public void deleteWeeklyAvailability(LocalDate dateInWeek) {
        repository.deleteWeeklyAvailability(weekStart(dateInWeek));
    }

    private LocalDate validateWeek(LocalDate dateInWeek, List<AvailabilitySlot> slots) {
        LocalDate weekStart = weekStart(dateInWeek);
        VietnamDate.requireSchedulingDate(dateInWeek, "Ngày đại diện");
        if (slots == null || slots.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn ít nhất một ca khả dụng.");
        }
        for (AvailabilitySlot slot : slots) {
            if (slot == null) {
                throw new IllegalArgumentException("Ca khả dụng không hợp lệ.");
            }
            VietnamDate.requireSchedulingDate(slot.date(), "Ngày khả dụng");
            if (slot.date().isBefore(weekStart) || slot.date().isAfter(weekStart.plusDays(6))) {
                throw new IllegalArgumentException("Các ca phải nằm trong tuần đã chọn.");
            }
        }
        return weekStart;
    }

    private LocalDate weekStart(LocalDate dateInWeek) {
        if (dateInWeek == null) {
            throw new IllegalArgumentException("Vui lòng chọn một ngày bất kỳ trong tuần.");
        }
        return dateInWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}

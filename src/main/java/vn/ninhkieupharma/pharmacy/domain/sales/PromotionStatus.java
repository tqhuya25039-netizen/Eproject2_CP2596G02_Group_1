package vn.ninhkieupharma.pharmacy.domain.sales;

import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;

import java.time.LocalDate;
import java.util.Locale;

public enum PromotionStatus {
    PENDING("Chờ xác nhận"),
    CONFIRMED("Đã xác nhận"),
    ACTIVE("Đang hoạt động"),
    EXPIRED("Đã hết hạn"),
    DISABLED("Đã vô hiệu hóa");

    private final String label;

    PromotionStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static boolean reservesDatesIn(ModuleRow row, LocalDate start, LocalDate end, LocalDate today) {
        PromotionStatus status = at(row, today);
        if (status == EXPIRED || status == DISABLED) {
            return false;
        }
        LocalDate existingStart = LocalDate.parse(row.values().get(3));
        LocalDate existingEnd = LocalDate.parse(row.values().get(6));
        return !existingStart.isAfter(end) && !existingEnd.isBefore(start);
    }

    public static PromotionStatus stored(String value) {
        return switch (value.trim().toUpperCase(Locale.ROOT)) {
            case "PENDING" -> PENDING;
            case "CONFIRMED", "ACTIVE" -> CONFIRMED;
            case "DISABLED", "INACTIVE" -> DISABLED;
            default -> throw new IllegalArgumentException("Trạng thái chương trình không hợp lệ.");
        };
    }

    public static PromotionStatus at(ModuleRow row, LocalDate today) {
        PromotionStatus status = stored(row.values().get(9));
        if (status != CONFIRMED) {
            return status;
        }
        if (today.isBefore(LocalDate.parse(row.values().get(3)))) {
            return CONFIRMED;
        }
        return today.isAfter(LocalDate.parse(row.values().get(6))) ? EXPIRED : ACTIVE;
    }
}

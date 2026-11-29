package vn.ninhkieupharma.pharmacy.domain.catalog;

import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO.SupplierCoveragePeriod;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.AbstractFeatureModuleService;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class SuppliersService extends AbstractFeatureModuleService {
    private static final int PRODUCT_STATUS_COLUMN = 7;
    private static final int PRODUCT_SUPPLIER_COLUMN = 8;

    private final FeatureModuleDAO repository;

    public SuppliersService(FeatureModuleDAO repository) {
        super(repository, Set.of("UC-09", "UC-10", "UC-11"));
        this.repository = repository;
    }

    @Override
    public List<ModuleRow> findAll(ModuleDefinition module) {
        if (module.id().equals("UC-10")) {
            LocalDate today = LocalDate.now();
            return findCategoryTrend(
                    module, today.withDayOfYear(1), today, SupplierCoveragePeriod.QUARTER);
        }
        if (module.id().equals("UC-11")) {
            LocalDate today = LocalDate.now();
            return findCoverage(module, today.withDayOfYear(1), today, SupplierCoveragePeriod.MONTH);
        }
        if (repository.supportsNativeReports() || !module.id().equals("UC-09")) {
            return super.findAll(module);
        }
        return suppliersWithProductCounts(module);
    }

    public List<ModuleRow> findCategoryTrend(
            ModuleDefinition module,
            LocalDate fromInclusive,
            LocalDate toInclusive,
            SupplierCoveragePeriod period) {
        if (!module.id().equals("UC-10")) {
            throw new IllegalArgumentException("Category trends are only available for UC-10.");
        }
        if (fromInclusive == null || toInclusive == null || period == null) {
            throw new IllegalArgumentException("Choose a period and both date bounds.");
        }
        if (toInclusive.isBefore(fromInclusive)) {
            throw new IllegalArgumentException("The end date must be on or after the start date.");
        }
        if (repository.supportsNativeReports()) {
            return repository.findCategoryTrendReport(
                    fromInclusive, toInclusive.plusDays(1), period);
        }

        List<ModuleRow> categories = repository.findAll("UC-10");
        List<ModuleRow> rows = new ArrayList<>();
        for (LocalDate start = periodStart(fromInclusive, period);
                !start.isAfter(toInclusive);
                start = nextPeriod(start, period)) {
            String periodLabel = periodLabel(start, period);
            for (ModuleRow category : categories) {
                List<String> values = new ArrayList<>(category.values());
                values.set(0, periodLabel);
                rows.add(new ModuleRow(UUID.randomUUID(), values));
            }
        }
        return List.copyOf(rows);
    }

    public List<ModuleRow> findCoverage(
            ModuleDefinition module,
            LocalDate fromInclusive,
            LocalDate toInclusive,
            SupplierCoveragePeriod period) {
        if (!module.id().equals("UC-11")) {
            throw new IllegalArgumentException("Supplier coverage is only available for UC-11.");
        }
        if (fromInclusive == null || toInclusive == null || period == null) {
            throw new IllegalArgumentException("Choose a period and both date bounds.");
        }
        if (toInclusive.isBefore(fromInclusive)) {
            throw new IllegalArgumentException("The end date must be on or after the start date.");
        }
        LocalDate toExclusive = toInclusive.plusDays(1);
        if (repository.supportsNativeReports()) {
            return repository.findSupplierCoverageReport(fromInclusive, toExclusive, period);
        }
        return inMemoryCoverage(fromInclusive, toInclusive, period);
    }

    private List<ModuleRow> inMemoryCoverage(
            LocalDate fromInclusive, LocalDate toInclusive, SupplierCoveragePeriod period) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (ModuleRow product : repository.findAll("UC-08")) {
            List<String> values = product.values();
            if (values.size() <= PRODUCT_SUPPLIER_COLUMN || !isActive(values.get(PRODUCT_STATUS_COLUMN))) {
                continue;
            }
            for (String supplier : values.get(PRODUCT_SUPPLIER_COLUMN).split(",")) {
                if (!supplier.isBlank()) {
                    counts.merge(supplier.trim(), 1, Integer::sum);
                }
            }
        }

        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        NumberFormat percentage = NumberFormat.getPercentInstance(Locale.forLanguageTag("vi-VN"));
        percentage.setMaximumFractionDigits(1);
        List<ModuleRow> rows = new ArrayList<>();
        for (LocalDate start = periodStart(fromInclusive, period);
                !start.isAfter(toInclusive);
                start = nextPeriod(start, period)) {
            String periodLabel = periodLabel(start, period);
            for (Map.Entry<String, Integer> entry : counts.entrySet()) {
                double share = total == 0 ? 0 : (double) entry.getValue() / total;
                String dependency = share >= 0.5 ? "Cao" : share >= 0.25 ? "Trung bình" : "Thấp";
                rows.add(new ModuleRow(UUID.randomUUID(), List.of(
                        periodLabel,
                        entry.getKey(),
                        Integer.toString(entry.getValue()),
                        percentage.format(share),
                        dependency)));
            }
        }
        return List.copyOf(rows);
    }

    private List<ModuleRow> suppliersWithProductCounts(ModuleDefinition module) {
        Map<String, Integer> counts = new HashMap<>();
        for (ModuleRow product : repository.findAll("UC-08")) {
            List<String> values = product.values();
            if (values.size() <= PRODUCT_SUPPLIER_COLUMN) {
                continue;
            }
            for (String supplier : values.get(PRODUCT_SUPPLIER_COLUMN).split(",")) {
                if (!supplier.isBlank()) {
                    counts.merge(supplier.trim(), 1, Integer::sum);
                }
            }
        }
        return super.findAll(module).stream()
                .map(supplier -> {
                    List<String> values = new ArrayList<>(supplier.values());
                    values.add(Integer.toString(counts.getOrDefault(values.get(1), 0)));
                    return new ModuleRow(supplier.id(), values);
                })
                .toList();
    }

    private LocalDate periodStart(LocalDate date, SupplierCoveragePeriod period) {
        return switch (period) {
            case MONTH -> date.withDayOfMonth(1);
            case QUARTER -> LocalDate.of(date.getYear(), ((date.getMonthValue() - 1) / 3) * 3 + 1, 1);
            case YEAR -> LocalDate.of(date.getYear(), 1, 1);
        };
    }

    private LocalDate nextPeriod(LocalDate date, SupplierCoveragePeriod period) {
        return switch (period) {
            case MONTH -> date.plusMonths(1);
            case QUARTER -> date.plusMonths(3);
            case YEAR -> date.plusYears(1);
        };
    }

    private String periodLabel(LocalDate date, SupplierCoveragePeriod period) {
        return switch (period) {
            case MONTH -> YearMonth.from(date).toString();
            case QUARTER -> date.getYear() + "-Q" + ((date.getMonthValue() - 1) / 3 + 1);
            case YEAR -> Integer.toString(date.getYear());
        };
    }

    private boolean isActive(String status) {
        return "ACTIVE".equalsIgnoreCase(status) || "Đang bán".equalsIgnoreCase(status);
    }
}

package vn.ninhkieupharma.pharmacy.domain.sales;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.ninhkieupharma.pharmacy.common.dao.FeatureModuleDAO;
import vn.ninhkieupharma.pharmacy.common.model.ModuleDefinition;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromotionsLoyaltyServiceTest {
    private final ModuleDefinition module = ModuleCatalog.MODULES.stream()
            .filter(candidate -> candidate.id().equals("UC-18"))
            .findFirst()
            .orElseThrow();
    private InMemoryPromotionDao dao;
    private PromotionsLoyaltyService service;

    @BeforeEach
    void setUp() {
        dao = new InMemoryPromotionDao();
        service = new PromotionsLoyaltyService(dao);
    }

    @Test
    void validatesOrderedDatesAndPositivePointRates() {
        List<String> values = validValues();
        service.validateConfiguration(module, values, true, null);

        List<String> invalidDateOrder = new ArrayList<>(values);
        invalidDateOrder.set(4, VietnamDate.today().minusDays(1).toString());
        assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, invalidDateOrder, true, null));

        List<String> pastStart = new ArrayList<>(values);
        pastStart.set(3, VietnamDate.today().minusDays(1).toString());
        assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, pastStart, true, null));

        List<String> invalidTierRate = new ArrayList<>(values);
        invalidTierRate.set(8, "0:0");
        assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, invalidTierRate, true, null));

        List<String> invalidRedemptionValue = new ArrayList<>(values);
        invalidRedemptionValue.set(7, "0");
        assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, invalidRedemptionValue, true, null));

        List<String> unsupportedThreshold = new ArrayList<>(values);
        unsupportedThreshold.set(8, "0:1;0.001:2");
        assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, unsupportedThreshold, true, null));
    }

    @Test
    void updateRejectsIncorrectFieldCountBeforeReadingStartDate() {
        ModuleRow created = service.create(module, validValues());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.update(module, created.id(), List.of("short")));

        assertTrue(error.getMessage().contains("10"));
    }

    @Test
    void newProgramsAwaitConfirmationAndCanBeEditedAndDeleted() {
        LocalDate today = VietnamDate.today();
        ModuleRow created = service.create(module, validValues());
        ModuleRow next = service.create(module, program("PROMO-NEXT", today.plusDays(4), today.plusDays(6)));
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(created, today));
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(next, today));

        List<String> replacement = new ArrayList<>(validValues());
        replacement.set(1, "Edited draft");
        ModuleRow updated = service.update(module, created.id(), replacement);
        assertEquals("Edited draft", updated.values().get(1));
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(updated, today));

        service.delete(module, created.id());
        assertEquals(List.of(next), service.findAll(module));
    }

    @Test
    void confirmedProgramsUseInclusiveDatesAndCanBeDisabledWithoutChangingTheirSchedule() {
        LocalDate today = VietnamDate.today();
        LocalDate start = today.plusDays(1);
        LocalDate end = today.plusDays(4);
        List<String> values = List.of("PROMO-END", "End now", "0",
                start.toString(), start.toString(), end.toString(), end.toString(),
                "1000", "0:1", "ACTIVE");
        ModuleRow created = service.create(module, values);

        service.confirm(module, created.id());

        ModuleRow confirmed = service.findAll(module).getFirst();
        assertEquals(PromotionStatus.CONFIRMED, PromotionStatus.at(confirmed, start.minusDays(1)));
        List<String> overlapping = program("PROMO-OVERLAP", end, end.plusDays(2));
        assertThrows(IllegalArgumentException.class, () -> service.create(module, overlapping));
        assertEquals(PromotionStatus.ACTIVE, PromotionStatus.at(confirmed, start));
        assertEquals(PromotionStatus.ACTIVE, PromotionStatus.at(confirmed, end));
        assertEquals(PromotionStatus.EXPIRED, PromotionStatus.at(confirmed, end.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> service.delete(module, created.id()));
        assertThrows(IllegalArgumentException.class, () -> service.update(module, created.id(), values));
        assertThrows(IllegalArgumentException.class, () -> service.confirm(module, created.id()));

        service.disable(module, created.id());

        ModuleRow disabled = service.findAll(module).getFirst();
        assertEquals(PromotionStatus.DISABLED, PromotionStatus.at(disabled, today));
        assertEquals(values.subList(0, 9), disabled.values().subList(0, 9));
        assertThrows(IllegalArgumentException.class, () -> service.delete(module, created.id()));
        assertThrows(IllegalArgumentException.class, () -> service.confirm(module, created.id()));
        ModuleRow next = service.create(module, overlapping);
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(next, today));
    }

    @Test
    void programEndingTodayBlocksTheSameDayButAllowsTomorrow() {
        LocalDate today = VietnamDate.today();
        List<String> values = List.of("PROMO-LAST-DAY", "Last day", "0",
                today.minusDays(2).toString(), today.minusDays(1).toString(),
                today.toString(), today.toString(), "1000", "0:1", "ACTIVE");
        ModuleRow active = dao.create("UC-18", values);

        assertEquals(PromotionStatus.ACTIVE, PromotionStatus.at(active, today));
        IllegalArgumentException overlap = assertThrows(IllegalArgumentException.class,
                () -> service.create(module, program("PROMO-SAME-DAY", today, today.plusDays(2))));
        assertTrue(overlap.getMessage().contains("PROMO-LAST-DAY"));
        ModuleRow next = service.create(module, program("PROMO-TOMORROW", today.plusDays(1), today.plusDays(3)));
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(next, today));
    }

    @Test
    void formValidationAndUpdateRejectAnOverlapWithAnotherProgramsAccrualStart() {
        LocalDate today = VietnamDate.today();
        ModuleRow first = service.create(module, validValues());
        ModuleRow later = service.create(module, program("PROMO-LATER", today.plusDays(4), today.plusDays(6)));
        List<String> overlapping = new ArrayList<>(first.values());
        overlapping.set(6, today.plusDays(4).toString());

        IllegalArgumentException formError = assertThrows(IllegalArgumentException.class,
                () -> service.validateConfiguration(module, overlapping, false, first));
        assertTrue(formError.getMessage().contains("PROMO-LATER"));
        assertThrows(IllegalArgumentException.class, () -> service.update(module, first.id(), overlapping));
        assertEquals(List.of(first, later), service.findAll(module));
    }

    @Test
    void cannotConfirmAnOverlappingDraftUntilTheOtherProgramIsDisabled() {
        LocalDate today = VietnamDate.today();
        ModuleRow existing = dao.create("UC-18", validValues());
        ModuleRow draft = dao.create("UC-18", program("PROMO-DRAFT", today.plusDays(3), today.plusDays(5)));

        assertThrows(IllegalArgumentException.class, () -> service.confirm(module, draft.id()));

        service.disable(module, existing.id());
        service.confirm(module, draft.id());
        assertEquals(PromotionStatus.CONFIRMED,
                PromotionStatus.at(service.findAll(module).getLast(), today));
    }

    @Test
    void canConfirmDisjointPrograms() {
        LocalDate today = VietnamDate.today();
        ModuleRow current = service.create(module, validValues());
        ModuleRow future = service.create(module, nextProgram());

        service.confirm(module, current.id());
        service.confirm(module, future.id());

        assertEquals(List.of(PromotionStatus.ACTIVE, PromotionStatus.CONFIRMED),
                service.findAll(module).stream().map(row -> PromotionStatus.at(row, today)).toList());
    }

    @Test
    void expiredProgramsCanOnlyBeViewedAndPastDraftsCanStillBeDeleted() {
        LocalDate today = VietnamDate.today();
        List<String> values = List.of(
                "PROMO-EXPIRED", "Expired program", "0",
                today.minusDays(5).toString(), today.minusDays(4).toString(),
                today.minusDays(3).toString(), today.minusDays(2).toString(),
                "1000", "0:1;100000:1.5", "ACTIVE");
        ModuleRow created = dao.create("UC-18", values);

        assertEquals(PromotionStatus.EXPIRED, PromotionStatus.at(created, today));
        assertThrows(IllegalArgumentException.class, () -> service.confirm(module, created.id()));
        assertThrows(IllegalArgumentException.class, () -> service.disable(module, created.id()));
        assertThrows(IllegalArgumentException.class, () -> service.update(module, created.id(), values));
        assertThrows(IllegalArgumentException.class, () -> service.delete(module, created.id()));

        List<String> draftValues = new ArrayList<>(values);
        draftValues.set(0, "PROMO-PAST-DRAFT");
        draftValues.set(9, "PENDING");
        ModuleRow draft = dao.create("UC-18", draftValues);
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(draft, today));
        assertEquals(draft, service.update(module, draft.id(), draftValues));
        assertThrows(IllegalArgumentException.class, () -> service.confirm(module, draft.id()));
        ModuleRow next = service.create(module, nextProgram());
        assertEquals(PromotionStatus.PENDING, PromotionStatus.at(next, today));
        service.delete(module, draft.id());
        assertEquals(List.of(created, next), service.findAll(module));
    }

    private List<String> nextProgram() {
        LocalDate start = VietnamDate.today().plusDays(10);
        return program("PROMO-NEXT", start, start.plusDays(2));
    }

    private List<String> program(String code, LocalDate start, LocalDate end) {
        return List.of(code, "Scheduled program", "0", start.toString(), start.toString(),
                end.toString(), end.toString(), "1000", "0:1", "PENDING");
    }

    private List<String> validValues() {
        LocalDate today = VietnamDate.today();
        return List.of(
                "PROMO-TEST", "Test program", "0",
                today.toString(),
                today.plusDays(1).toString(),
                today.plusDays(2).toString(),
                today.plusDays(3).toString(),
                "1000",
                "0:1;100000:1.5",
                "ACTIVE");
    }

    private static final class InMemoryPromotionDao implements FeatureModuleDAO {
        private final Map<UUID, ModuleRow> rows = new LinkedHashMap<>();

        @Override
        public List<ModuleRow> findAll(String moduleId) {
            return List.copyOf(rows.values());
        }

        @Override
        public void replaceAll(String moduleId, List<List<String>> values) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ModuleRow create(String moduleId, List<String> values) {
            ModuleRow row = new ModuleRow(UUID.randomUUID(), values);
            rows.put(row.id(), row);
            return row;
        }

        @Override
        public ModuleRow update(String moduleId, UUID rowId, List<String> values) {
            ModuleRow row = new ModuleRow(rowId, values);
            rows.put(rowId, row);
            return row;
        }

        @Override
        public void delete(String moduleId, UUID rowId) {
            rows.remove(rowId);
        }
    }
}

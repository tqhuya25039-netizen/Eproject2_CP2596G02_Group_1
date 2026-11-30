package vn.ninhkieupharma.pharmacy.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Window;
import vn.ninhkieupharma.pharmacy.common.auth.UserRole;
import vn.ninhkieupharma.pharmacy.common.model.ModuleRow;
import vn.ninhkieupharma.pharmacy.common.repository.InMemoryModuleRepository;
import vn.ninhkieupharma.pharmacy.common.service.ExchangeRateService;
import vn.ninhkieupharma.pharmacy.common.service.FeatureServices;
import vn.ninhkieupharma.pharmacy.common.service.Localization;
import vn.ninhkieupharma.pharmacy.common.service.ModuleCatalog;
import vn.ninhkieupharma.pharmacy.common.time.VietnamDate;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class PromotionUiSmoke {
    private PromotionUiSmoke() {
    }

    static void exercisePromotionForm() throws Exception {
        boolean restoreEnglish = Localization.isEnglish();
        if (restoreEnglish) {
            Localization.toggleLanguage();
        }
        Stage stage = new Stage();
        try {
            InMemoryModuleRepository repository = new InMemoryModuleRepository();
            LocalDate today = VietnamDate.today();
            repository.replaceAll("UC-18", List.of(
                    promotion("DRAFT", today.plusDays(3), today.plusDays(4), "PENDING"),
                    promotion("DELETE", today.plusDays(5), today.plusDays(6), "PENDING"),
                    promotion("FUTURE", today.plusDays(1), today.plusDays(2), "CONFIRMED"),
                    promotion("CURRENT", today.minusDays(1), today, "CONFIRMED"),
                    promotion("EXPIRED", today.minusDays(4), today.minusDays(3), "CONFIRMED"),
                    promotion("PAST_DRAFT", today.minusDays(2), today.minusDays(2), "PENDING"),
                    promotion("DISABLED", today.plusDays(3), today.plusDays(4), "DISABLED")));
            PageRenderer renderer = new PageRenderer(
                    new FeatureServices(repository), new ExchangeRateService(), 1, UserRole.ADMIN);
            var promotions = ModuleCatalog.MODULES.stream()
                    .filter(module -> module.id().equals("UC-18")).findFirst().orElseThrow();
            Parent page = (Parent) renderer.render(Localization.localize(promotions));
            stage.setScene(new Scene(page, 760, 780));
            stage.show();
            Button openForm = findButton(page, promotions.actionLabel());
            assertFalse(openForm.isDisabled());

            FutureTask<Void> inspectForm = new FutureTask<>(() -> {
                DialogPane dialog = shownDialog();
                try {
                    dialog.applyCss();
                    ScrollPane scroll = (ScrollPane) dialog.lookup(".scroll-pane");
                    assertEquals(Insets.EMPTY, scroll.getInsets());
                    assertEquals(1, scroll.getBackground().getFills().size());
                    assertEquals(dialog.getBackground().getFills().getFirst().getFill(),
                            scroll.getBackground().getFills().getFirst().getFill());
                    assertRequiredMarkers(dialog, 11);

                    TextField name = dialog.lookupAll(".text-field").stream()
                            .filter(TextField.class::isInstance)
                            .map(TextField.class::cast)
                            .filter(field -> "Tên chương trình".equals(field.getPromptText()))
                            .findFirst().orElseThrow();
                    name.setText("Overlapping program");
                    ((Button) dialog.lookupButton(ButtonType.OK)).fire();
                    assertTrue(dialog.getScene().getWindow().isShowing());
                    Label validation = (Label) dialog.lookup(".form-error");
                    assertTrue(validation.isVisible());
                    assertTrue(validation.getText().contains("Khoảng ngày trùng với chương trình CURRENT"));

                    findButton(dialog, "Thêm bậc").fire();
                    assertRequiredMarkers(dialog, 13);
                } finally {
                    ((Button) dialog.lookupButton(ButtonType.CANCEL)).fire();
                }
                return null;
            });
            Platform.runLater(inspectForm);
            openForm.fire();
            inspectForm.get(5, TimeUnit.SECONDS);
            exerciseLifecycle(page, openForm);
        } finally {
            stage.close();
            if (restoreEnglish) {
                Localization.toggleLanguage();
            }
        }
    }

    private static List<String> promotion(String code, LocalDate start, LocalDate end, String status) {
        return List.of(code, code, "2", start.toString(), start.toString(), end.toString(),
                end.toString(), "1000", "0:1", status);
    }

    private static void exerciseLifecycle(Parent page, Button add) throws Exception {
        TableView<?> table = (TableView<?>) page.lookup(".data-table");
        Button view = findButton(page, "Xem chi tiết");
        Button edit = findButton(page, "Chỉnh sửa");
        Button confirm = findButton(page, "Xác nhận chương trình");
        Button delete = findButton(page, "Xóa chương trình");
        Button disable = findButton(page, "Vô hiệu hóa ngay");
        ComboBox<?> filter = page.lookupAll(".combo-box").stream()
                .filter(ComboBox.class::isInstance)
                .map(node -> (ComboBox<?>) node)
                .filter(combo -> combo.getItems().contains("Đã hết hạn"))
                .findFirst().orElseThrow();
        Button applyFilter = findButton(page, "Áp dụng bộ lọc");
        assertTrue(view.isDisabled());
        assertFalse(add.isDisabled());

        filter.getSelectionModel().select(filter.getItems().indexOf("Đã hết hạn"));
        applyFilter.fire();
        assertEquals(1, table.getItems().size());
        assertState(table, "EXPIRED", "Đã hết hạn");
        assertFalse(add.isDisabled());
        assertFalse(view.isDisabled());
        assertTrue(List.of(edit, confirm, delete, disable).stream().allMatch(Button::isDisabled));
        FutureTask<Void> checkDetails = new FutureTask<>(() -> {
            DialogPane dialog = shownDialog();
            try {
                assertEquals(List.of(ButtonType.CLOSE), dialog.getButtonTypes());
                assertTrue(dialog.getHeaderText().contains("EXPIRED"));
            } finally {
                ((Button) dialog.lookupButton(ButtonType.CLOSE)).fire();
            }
            return null;
        });
        Platform.runLater(checkDetails);
        view.fire();
        checkDetails.get(5, TimeUnit.SECONDS);
        filter.getSelectionModel().selectFirst();
        applyFilter.fire();

        assertState(table, "PAST_DRAFT", "Chờ xác nhận");
        assertTrue(confirm.isDisabled());
        assertState(table, "DRAFT", "Chờ xác nhận");
        assertFalse(edit.isDisabled());
        assertFalse(confirm.isDisabled());
        assertFalse(delete.isDisabled());
        assertTrue(disable.isDisabled());
        approve(confirm);
        assertState(table, "DRAFT", "Đã xác nhận");
        assertFalse(add.isDisabled());
        assertTrue(delete.isDisabled());
        assertFalse(disable.isDisabled());

        assertState(table, "FUTURE", "Đã xác nhận");
        assertFalse(disable.isDisabled());
        approve(disable);
        assertState(table, "CURRENT", "Đang hoạt động");
        assertFalse(disable.isDisabled());
        approve(disable);

        assertState(table, "DELETE", "Chờ xác nhận");
        approve(delete);
        assertTrue(table.getItems().stream().map(ModuleRow.class::cast)
                .noneMatch(row -> "DELETE".equals(row.values().get(0))));
        assertState(table, "DRAFT", "Đã xác nhận");
        approve(disable);
        assertState(table, "DRAFT", "Đã vô hiệu hóa");
        assertFalse(add.isDisabled());
        assertTrue(delete.isDisabled());
        assertTrue(disable.isDisabled());
    }

    private static void assertState(TableView<?> table, String code, String state) {
        var items = table.getItems().stream().map(ModuleRow.class::cast).toList();
        ModuleRow row = items.stream().filter(item -> code.equals(item.values().get(0))).findFirst().orElseThrow();
        int index = items.indexOf(row);
        table.getSelectionModel().select(index);
        assertEquals(state, table.getColumns().getLast().getCellData(index));
    }

    private static void approve(Button action) throws Exception {
        FutureTask<Void> approveDialog = new FutureTask<>(() -> {
            ((Button) shownDialog().lookupButton(ButtonType.OK)).fire();
            return null;
        });
        Platform.runLater(approveDialog);
        action.fire();
        approveDialog.get(5, TimeUnit.SECONDS);
    }

    private static DialogPane shownDialog() {
        return Window.getWindows().stream()
                .filter(Window::isShowing)
                .map(window -> window.getScene().getRoot())
                .filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast)
                .findFirst().orElseThrow();
    }

    private static Button findButton(Parent parent, String text) {
        return parent.lookupAll(".button").stream()
                .filter(Button.class::isInstance)
                .map(Button.class::cast)
                .filter(button -> text.equals(button.getText()))
                .findFirst().orElseThrow();
    }

    private static void assertRequiredMarkers(DialogPane dialog, int expectedCount) {
        dialog.applyCss();
        List<Label> markers = dialog.lookupAll(".required-marker").stream()
                .filter(Label.class::isInstance)
                .map(Label.class::cast)
                .filter(Label::isVisible)
                .toList();
        assertEquals(expectedCount, markers.size());
        for (Label marker : markers) {
            assertEquals("*", marker.getText());
            assertEquals(Color.web("#B91C1C"), marker.getTextFill());
        }
    }
}

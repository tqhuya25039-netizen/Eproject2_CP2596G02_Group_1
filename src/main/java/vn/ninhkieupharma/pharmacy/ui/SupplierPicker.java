package vn.ninhkieupharma.pharmacy.ui;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.util.List;

final class SupplierPicker extends VBox {
    private final List<String> selectedSuppliers;
    private final SearchableSuggestions<String> suggestions;
    private final Label selectedSummary = new Label();

    SupplierPicker(List<String> supplierNames, List<String> selectedSuppliers) {
        super(6);
        this.selectedSuppliers = selectedSuppliers;

        suggestions = new SearchableSuggestions<>(
                supplierNames,
                "Tìm nhà cung cấp...",
                Localization::productText,
                supplierName -> {
                    CheckBox option = new CheckBox(Localization.productText(supplierName));
                    option.setSelected(this.selectedSuppliers.contains(supplierName));
                    option.setMouseTransparent(true);
                    return option;
                },
                this::toggleSupplier,
                false);
        selectedSummary.setWrapText(true);
        selectedSummary.getStyleClass().add("helper-text");
        updateSelectedSummary();

        getChildren().addAll(suggestions, selectedSummary);
    }

    List<String> selectedSuppliers() {
        return List.copyOf(selectedSuppliers);
    }

    private void toggleSupplier(String supplierName) {
        if (selectedSuppliers.contains(supplierName)) {
            selectedSuppliers.remove(supplierName);
        } else {
            selectedSuppliers.add(supplierName);
        }
        suggestions.refreshSuggestions();
        updateSelectedSummary();
    }

    private void updateSelectedSummary() {
        selectedSummary.setText(selectedSuppliers.isEmpty()
                ? Localization.text("Chưa chọn nhà cung cấp")
                : Localization.text("Đã chọn: ")
                        + selectedSuppliers.stream()
                                .map(Localization::productText)
                                .collect(java.util.stream.Collectors.joining(", ")));
    }
}

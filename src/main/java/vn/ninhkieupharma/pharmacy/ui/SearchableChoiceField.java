package vn.ninhkieupharma.pharmacy.ui;

import javafx.scene.layout.VBox;
import javafx.beans.property.StringProperty;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.util.List;

final class SearchableChoiceField extends VBox {
    private List<String> options;
    private final boolean allowCustomValues;
    private final SearchableSuggestions<String> suggestions;
    private String value;

    SearchableChoiceField(List<String> options, String initialValue, String prompt, boolean allowCustomValues) {
        this.options = List.copyOf(options);
        this.allowCustomValues = allowCustomValues;
        value = resolveValue(this.options, initialValue, allowCustomValues);

        suggestions = new SearchableSuggestions<>(
                this.options, prompt, Localization::productText, null, this::selectOption, true);
        suggestions.textProperty().addListener((observable, oldValue, newValue) ->
                updateValueFromInput(newValue));
        suggestions.setText(value == null ? "" : Localization.productText(value));
        getChildren().add(suggestions);
    }

    String value() {
        return value == null ? "" : value;
    }

    StringProperty textProperty() {
        return suggestions.textProperty();
    }

    void setOptions(List<String> options) {
        this.options = List.copyOf(options);
        suggestions.setItems(this.options);
        updateValueFromInput(suggestions.textProperty().get());
    }

    private void selectOption(String option) {
        value = option;
        suggestions.setText(Localization.productText(option));
    }

    private void updateValueFromInput(String input) {
        value = resolveValue(options, input, allowCustomValues);
    }

    static String resolveValue(List<String> options, String candidate, boolean allowCustomValues) {
        if (candidate == null || candidate.isBlank()) {
            return null;
        }
        String normalizedCandidate = PageRenderer.normalizeProductSearch(candidate);
        String matchingOption = options.stream()
                .filter(option -> normalizedCandidate.equals(PageRenderer.normalizeProductSearch(option))
                        || normalizedCandidate.equals(
                                PageRenderer.normalizeProductSearch(Localization.productText(option))))
                .findFirst()
                .orElse(null);
        return matchingOption == null
                ? allowCustomValues ? candidate.trim() : null
                : matchingOption;
    }
}

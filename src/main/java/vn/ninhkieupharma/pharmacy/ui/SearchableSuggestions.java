package vn.ninhkieupharma.pharmacy.ui;

import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import vn.ninhkieupharma.pharmacy.common.service.Localization;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

final class SearchableSuggestions<T> extends VBox {
    private final TextField search = new TextField();
    private final javafx.collections.ObservableList<T> items;
    private final FilteredList<T> filteredItems;
    private final ListView<T> suggestions;
    private final Popup popup = new Popup();
    private final Function<T, String> displayText;
    private final Function<T, Node> graphicFactory;
    private final Consumer<T> onSelected;
    private final boolean closeOnSelection;

    SearchableSuggestions(
            List<T> items,
            String prompt,
            Function<T, String> displayText,
            Function<T, Node> graphicFactory,
            Consumer<T> onSelected,
            boolean closeOnSelection) {
        this.displayText = displayText;
        this.graphicFactory = graphicFactory;
        this.onSelected = onSelected;
        this.closeOnSelection = closeOnSelection;
        this.items = FXCollections.observableArrayList(items);
        filteredItems = new FilteredList<>(this.items, item -> true);

        search.setPromptText(Localization.text(prompt));
        search.setAccessibleText(Localization.text(prompt));
        search.getStyleClass().add("search-input");
        search.setMaxWidth(Double.MAX_VALUE);

        suggestions = new ListView<>(filteredItems);
        suggestions.setFixedCellSize(36);
        suggestions.getStyleClass().add("customer-suggestions");
        suggestions.setPlaceholder(new Label(Localization.text("Không tìm thấy mục phù hợp.")));
        suggestions.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else if (SearchableSuggestions.this.graphicFactory == null) {
                    setText(SearchableSuggestions.this.displayText.apply(item));
                    setGraphic(null);
                } else {
                    setText(null);
                    setGraphic(SearchableSuggestions.this.graphicFactory.apply(item));
                }
            }
        });
        popup.getContent().add(suggestions);
        popup.setAutoFix(true);
        popup.setAutoHide(true);
        popup.setHideOnEscape(true);

        search.textProperty().addListener((observable, oldValue, query) -> {
            String normalizedQuery = PageRenderer.normalizeProductSearch(query);
            filteredItems.setPredicate(item -> normalizedQuery.isBlank()
                    || PageRenderer.normalizeProductSearch(
                            String.valueOf(item) + " " + displayText.apply(item)).contains(normalizedQuery));
            suggestions.getSelectionModel().clearSelection();
            showSuggestions();
        });
        search.focusedProperty().addListener((observable, wasFocused, focused) -> {
            if (focused) {
                showSuggestions();
            }
        });
        search.setOnMouseClicked(event -> showSuggestions());
        suggestions.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                T selected = suggestions.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    select(selected);
                }
            }
        });
        search.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DOWN || event.getCode() == KeyCode.UP) {
                if (!filteredItems.isEmpty()) {
                    int selectedIndex = suggestions.getSelectionModel().getSelectedIndex();
                    int step = event.getCode() == KeyCode.DOWN ? 1 : -1;
                    int nextIndex = selectedIndex < 0
                            ? (step > 0 ? 0 : filteredItems.size() - 1)
                            : Math.clamp(selectedIndex + step, 0, filteredItems.size() - 1);
                    suggestions.getSelectionModel().select(nextIndex);
                    suggestions.scrollTo(nextIndex);
                }
                event.consume();
            } else if (event.getCode() == KeyCode.ENTER) {
                T selected = suggestions.getSelectionModel().getSelectedItem();
                if (selected == null && filteredItems.size() == 1) {
                    selected = filteredItems.getFirst();
                }
                if (selected != null) {
                    select(selected);
                } else if (closeOnSelection) {
                    popup.hide();
                }
                event.consume();
            } else if (event.getCode() == KeyCode.ESCAPE && popup.isShowing()) {
                popup.hide();
                event.consume();
            }
        });
        getChildren().add(search);
    }

    StringProperty textProperty() {
        return search.textProperty();
    }

    void setText(String text) {
        search.setText(text == null ? "" : text);
    }

    void refreshSuggestions() {
        suggestions.refresh();
    }

    void setItems(List<T> items) {
        this.items.setAll(items);
        suggestions.refresh();
    }

    private void select(T item) {
        onSelected.accept(item);
        if (closeOnSelection) {
            popup.hide();
        }
    }

    private void showSuggestions() {
        if (!search.isFocused() || search.getScene() == null) {
            popup.hide();
            return;
        }
        Bounds bounds = search.localToScreen(search.getBoundsInLocal());
        if (bounds == null) {
            return;
        }
        suggestions.setPrefWidth(search.getWidth());
        suggestions.setPrefHeight(Math.min(190, Math.max(40, filteredItems.size() * 36.0)));
        if (popup.isShowing()) {
            popup.hide();
        }
        popup.show(search, bounds.getMinX(), bounds.getMaxY());
    }
}

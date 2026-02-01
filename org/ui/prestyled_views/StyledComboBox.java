package org.ui.prestyled_views;

import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.text.Font;
import javafx.util.Callback;

/**
 * A prestyled {@link ComboBox} for drop-down selection lists with a custom
 * font, colors, and hover effects.
 * <p>
 * This class applies a "Counter-Strike" font, dark background, and light text
 * by default. It also customizes the selected item cell and the dropdown
 * list cells to maintain consistent styling, including a hover effect that
 * highlights the hovered item in a gold background.
 * <p>
 * Generic type {@code T} is the type of objects contained in the ComboBox.
 *
 * <p><b>Features:</b></p>
 * <ul>
 *     <li>Custom font loaded from {@code /org/cs_regular.ttf} or fallback to "Counter-Strike".</li>
 *     <li>Dark background and light text for all items and the selected value.</li>
 *     <li>Hover effect for dropdown items: yellow background with black text.</li>
 *     <li>Fixed height (36px) and width (120px) with visible row count of 5.</li>
 *     <li>Keyboard input disabled to prevent editing; focus traversal disabled.</li>
 * </ul>
 *
 * @param <T> the type of elements contained in the ComboBox
 */
public class StyledComboBox<T> extends ComboBox<T> {

    /** Path to the custom font resource */
    private static final String FONT_PATH = "/org/cs_regular.ttf";

    /** Font family fallback name */
    private static final String FONT_FAMILY = "Counter-Strike";

    /** Font size in pixels */
    private static final double FONT_SIZE = 16;

    /**
     * Constructs a new {@code StyledComboBox} with default styling.
     * <p>
     * The ComboBox is styled with a dark theme, custom font, fixed size,
     * and hover effects on the dropdown items. The selected value cell is
     * also styled consistently.
     */
    public StyledComboBox() {
        // Load font
        Font font = Font.loadFont(getClass().getResourceAsStream(FONT_PATH), FONT_SIZE);
        String fontFamily = (font != null) ? font.getFamily() : FONT_FAMILY;

        // Set ComboBox style
        setStyle(
                "-fx-font-family: '" + fontFamily + "';" +
                        "-fx-font-size: " + FONT_SIZE + "px;" +
                        "-fx-background-color: #2b2b2b;" +
                        "-fx-border-color: #555;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-padding: 0;" +
                        "-fx-text-fill: #f5f5f5;"
        );

        // Button cell: selected value
        this.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: #f5f5f5; -fx-background-color: #2b2b2b;");
                }
            }
        });

        // Drop-down cells with hover effect
        this.setCellFactory(new Callback<>() {
            @Override
            public ListCell<T> call(ListView<T> param) {
                ListCell<T> cell = new ListCell<>() {
                    @Override
                    protected void updateItem(T item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                            setStyle("-fx-background-color: #555;");
                        } else {
                            setText(item.toString());
                            setStyle("-fx-text-fill: #f5f5f5; -fx-background-color: #2b2b2b;");
                        }
                    }
                };

                // Hover effect: yellow background on hover
                cell.hoverProperty().addListener((obs, wasHovered, isNowHovered) -> {
                    if (isNowHovered && !cell.isEmpty()) {
                        cell.setStyle("-fx-text-fill: black; -fx-background-color: #d8daaa;");
                    } else if (!cell.isEmpty()) {
                        cell.setStyle("-fx-text-fill: #f5f5f5; -fx-background-color: #2b2b2b;");
                    }
                });

                return cell;
            }
        });

        // Dimensions and dropdown rows
        setMinHeight(36);
        setMaxHeight(36);
        setMinWidth(120);
        setMaxWidth(120);
        setVisibleRowCount(5);

        setFocusTraversable(false);
        addEventFilter(javafx.scene.input.KeyEvent.ANY, event -> event.consume());
    }
}

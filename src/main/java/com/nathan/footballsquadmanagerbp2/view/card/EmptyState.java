package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Player;
import com.nathan.footballsquadmanagerbp2.model.Position;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// State of a card without a player: it only shows the position abbreviation.
public class EmptyState implements CardState {
    private final Position position;

    public EmptyState(Position position) {
        this.position = position;
    }

    @Override
    public void apply(VBox card) {
        Label placeholder = new Label(position.getPositionAbreviation());
        placeholder.setId("placeholder");
        card.getChildren().setAll(placeholder);

        card.setId(null);
        // Removing these classes falls back to .opacity-button, so it looks like an empty slot.
        card.getStyleClass().removeAll("filled", "captain");
    }

    @Override
    public Player getPlayer() {
        return null;
    }
}

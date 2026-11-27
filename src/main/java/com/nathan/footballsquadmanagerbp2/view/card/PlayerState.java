package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Player;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.List;

// State of a card with a normal player on it.
public class PlayerState implements CardState {
    private final Player player;
    // The rows with player information, built by the PlayerCardFactory.
    private final List<Node> content;

    public PlayerState(Player player, List<Node> content) {
        this.player = player;
        this.content = content;
    }

    @Override
    public void apply(VBox card) {
        card.getChildren().setAll(content);

        card.setId("player-card");
        // Remove old state classes first, so a captain card that gets a normal player loses its colour.
        card.getStyleClass().removeAll("filled", "captain");
        // The "filled" style class makes the card fully visible.
        card.getStyleClass().add("filled");
    }

    @Override
    public Player getPlayer() {
        return player;
    }
}

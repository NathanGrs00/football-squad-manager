package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Player;
import com.nathan.footballsquadmanagerbp2.model.Position;
import javafx.scene.layout.VBox;

// One card on the pitch for one position (the "context" in the State pattern).
// It keeps its current state and lets that state decide how the card looks.
public class PlayerCard {
    private final Position position;
    private final VBox node;
    private CardState state;

    public PlayerCard(Position position, CardState initialState) {
        this.position = position;
        this.node = new VBox();
        // Base class for every card on the pitch.
        this.node.getStyleClass().add("opacity-button");
        setState(initialState);
    }

    // Switches the card to a new state and updates how it looks.
    public void setState(CardState newState) {
        this.state = newState;
        newState.apply(node);
    }

    // The JavaFX node to put in the layout.
    public VBox getNode() {
        return node;
    }

    public Position getPosition() {
        return position;
    }

    // The player on this card, or null when it is empty.
    public Player getPlayer() {
        return state.getPlayer();
    }
}

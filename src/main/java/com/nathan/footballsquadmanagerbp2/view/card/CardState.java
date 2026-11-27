package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Player;
import javafx.scene.layout.VBox;

// State of a card on the pitch (State pattern).
// Every state knows how a card looks in that state, so the view doesn't need if-statements for it.
public interface CardState {
    // Applies this state's content and styling to the card's VBox.
    void apply(VBox card);

    // The player on the card, or null when the card is empty.
    Player getPlayer();
}

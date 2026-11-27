package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Player;
import javafx.scene.Node;
import javafx.scene.layout.VBox;

import java.util.List;

// State of a card with the captain on it: looks like a player card, with a different background.
public class CaptainState extends PlayerState {

    public CaptainState(Player player, List<Node> content) {
        super(player, content);
    }

    @Override
    public void apply(VBox card) {
        super.apply(card);
        card.getStyleClass().add("captain");
    }
}

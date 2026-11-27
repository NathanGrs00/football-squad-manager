package com.nathan.footballsquadmanagerbp2.view;

import com.nathan.footballsquadmanagerbp2.controller.PlayerDetailsController;
import com.nathan.footballsquadmanagerbp2.model.Captain;
import com.nathan.footballsquadmanagerbp2.model.Player;
import com.nathan.footballsquadmanagerbp2.model.Position;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

// Factory that is responsible for building the player cards shown on the pitch.
// All card construction lives here, so the views don't have to know how a card is put together.
// A card is one VBox per position. It is created once and then switched between empty and filled.
public class PlayerCardFactory {
    // Controller used to look up the positions of a player.
    private final PlayerDetailsController playerDetailsController;
    // The icon is the same for every card, so it is loaded only once.
    private final Image playerIconImage;

    // Constructor. The controller is passed in, instead of creating a new one for every card.
    public PlayerCardFactory(PlayerDetailsController playerDetailsController) {
        this.playerDetailsController = playerDetailsController;
        this.playerIconImage = new Image(getClass().getResource("/icons/user_icon.png").toExternalForm());
    }

    // Creates a new, empty card for the given position.
    public VBox createEmptyCard(Position pos) {
        VBox card = new VBox();
        // Base class for every card on the pitch.
        card.getStyleClass().add("opacity-button");
        showEmpty(card, pos);
        return card;
    }

    // Turns an existing card back into an empty slot that only shows the position abbreviation.
    public void showEmpty(VBox card, Position pos) {
        Label placeholder = new Label(pos.getPositionAbreviation());
        placeholder.setId("placeholder");
        card.getChildren().setAll(placeholder);

        card.setId(null);
        // Removing these classes falls back to .opacity-button, so it looks like an empty slot.
        card.getStyleClass().removeAll("filled", "captain");
        // No player is stored in an empty card.
        card.setUserData(null);
    }

    // Fills an existing card with the given player. The same VBox is reused, so cards are never nested.
    public void showPlayer(VBox card, Player player) {
        card.getChildren().setAll(createPlayerInfo(player));

        card.setId("player-card");
        // Remove old state classes first, so a captain card that gets a normal player loses its colour.
        card.getStyleClass().removeAll("filled", "captain");
        // The "filled" style class makes the card fully visible.
        card.getStyleClass().add("filled");
        // If the player is a captain, change the background color.
        if (player instanceof Captain) {
            card.getStyleClass().add("captain");
        }
        // UserData is used to store the player in the VBox.
        card.setUserData(player);
    }

    // Builds the rows with player information that go inside a filled card.
    private List<Node> createPlayerInfo(Player player) {
        // Icon.
        ImageView playerIcon = new ImageView(playerIconImage);
        // Setting the size of the icon.
        playerIcon.setFitWidth(30);
        playerIcon.setFitHeight(30);

        // Player number.
        Label playerNumber = new Label(String.valueOf(player.getPlayerShirtNumber()));
        playerNumber.setId("player-number");

        // HBox for the icon and number.
        HBox playerInfoTop = new HBox(playerIcon, playerNumber);
        playerInfoTop.setSpacing(50);
        playerInfoTop.setAlignment(Pos.CENTER);

        // Player Name.
        String firstLetter = player.getPlayerFirstName().substring(0, 1);
        Label playerInfoName = new Label(firstLetter + ". " + player.getPlayerLastName());
        playerInfoName.setId("player-info-name");

        // Other viable positions list.
        Label otherPosList = new Label("  " + playerDetailsController.getOtherPosColumn(player.getPlayerId()));
        otherPosList.setId("other-pos-list");

        // Player Age.
        Label ageTag = new Label(" Age: " + player.getPlayerAge());
        ageTag.setId("age-tag");
        HBox playerInfoAge = new HBox(otherPosList, ageTag);
        playerInfoAge.setAlignment(Pos.CENTER);

        // Best position.
        Label bestPosition = new Label(playerDetailsController.getFavPosColumn(player.getPlayerId()));
        bestPosition.setId("best-position");

        // Preferred foot.
        Label prefFoot = new Label(" " + player.getPlayerPrefFoot());
        prefFoot.setId("pref-foot");
        HBox playerInfoPos = new HBox(bestPosition, prefFoot);
        playerInfoPos.setAlignment(Pos.CENTER);

        // The rows, top to bottom. They go directly into the card.
        return List.of(playerInfoTop, playerInfoName, playerInfoAge, playerInfoPos);
    }
}

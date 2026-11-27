package com.nathan.footballsquadmanagerbp2.view;

import com.nathan.footballsquadmanagerbp2.controller.PlayerDetailsController;
import com.nathan.footballsquadmanagerbp2.model.Player;
import com.nathan.footballsquadmanagerbp2.model.Position;
import com.nathan.footballsquadmanagerbp2.view.card.*;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import java.util.List;

// Factory that is responsible for building the player cards shown on the pitch, and their states.
// All card construction lives here, so the views don't have to know how a card is put together.
// A card is created once per position and then switched between states (empty, player, captain).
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

    // Creates a new card for the given position. Every card starts empty.
    public PlayerCard createCard(Position pos) {
        return new PlayerCard(pos, emptyState(pos));
    }

    // The state for a card without a player.
    public CardState emptyState(Position pos) {
        return new EmptyState(pos);
    }

    // The state for a card with the given player on it.
    // This is the only place that chooses between a normal player card and a captain card.
    public CardState playerState(Player player) {
        List<Node> content = createPlayerInfo(player);
        if (player.isCaptain()) {
            return new CaptainState(player, content);
        }
        return new PlayerState(player, content);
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

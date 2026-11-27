package com.nathan.footballsquadmanagerbp2.view;

import com.nathan.footballsquadmanagerbp2.controller.PlayerDetailsController;
import com.nathan.footballsquadmanagerbp2.model.Captain;
import com.nathan.footballsquadmanagerbp2.model.Player;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

// Factory that is responsible for building the player cards shown on the pitch.
// All card construction lives here, so the views don't have to know how a card is put together.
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

    // Creates an individual playerCard for the given player.
    public VBox createPlayerCard(Player player) {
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

        // Overall card.
        VBox playerCard = new VBox(playerInfoTop, playerInfoName, playerInfoAge, playerInfoPos);

        playerCard.setId("player-card");

        // If the player is a captain, change the background color.
        if (player instanceof Captain) {
            playerCard.getStyleClass().add("captain");
        }

        return playerCard;
    }
}

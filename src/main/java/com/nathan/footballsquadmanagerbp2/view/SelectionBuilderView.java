package com.nathan.footballsquadmanagerbp2.view;

import com.nathan.footballsquadmanagerbp2.FootballSquadManager;
import com.nathan.footballsquadmanagerbp2.controller.PlayerDetailsController;
import com.nathan.footballsquadmanagerbp2.controller.PositionController;
import com.nathan.footballsquadmanagerbp2.controller.SelectionBuilderController;
import com.nathan.footballsquadmanagerbp2.model.*;
import com.nathan.footballsquadmanagerbp2.service.*;
import com.nathan.footballsquadmanagerbp2.view.card.PlayerCard;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.util.*;

// This class is responsible for creating the view of the selection builder screen.
public class SelectionBuilderView {
    // Controller and service classes
    private SelectionBuilderController controller;
    private SelectionDetailsService selectionDetailsService;
    private PositionController positionController;
    private AlertService alertService;
    // Factory that builds the player cards.
    private PlayerCardFactory playerCardFactory;
    // Selection and selection details
    private final Selection selection;
    private final List<SelectionDetail> selectionDetails;
    // Set of selected players, set means that there are no duplicates.
    private Set<Player> selectedPlayers;
    // All cards on the pitch, so that the clear all button can function.
    private List<PlayerCard> playerCards;
    // root and grid layout
    private HBox root;
    private GridPane grid;

    // Constructor
    public SelectionBuilderView(Selection selectionPassed, List<SelectionDetail> detailsPassed) {
        this.selectionDetails = detailsPassed;
        this.selection = selectionPassed;
        initVariables();
        initLayouts();
    }

    // This method is used to get the scene of the selection builder.
    public Scene getScene() {
        // Creating the scene with the root layout and setting the size.
        Scene homeScene = new Scene(root, FootballSquadManager.screenSize[0], FootballSquadManager.screenSize[1]);
        // Setting the stylesheet for the scene.
        homeScene.getStylesheets().add(getClass().getResource("/stylesheets/new-selection-stylesheet.css").toExternalForm());
        // returning the scene.
        return homeScene;
    }

    // This method is used to initialize the variables.
    private void initVariables() {
        // Initializing the controller and service classes.
        controller = new SelectionBuilderController();
        selectionDetailsService = new SelectionDetailsService();
        positionController = new PositionController();
        alertService = new AlertService();
        playerCardFactory = new PlayerCardFactory(new PlayerDetailsController());
        // Initializing the root and grid layout.
        root = new HBox();
        grid = new GridPane();
        // HashSet is used to store the selected players, so that there are no duplicates. HashSet is faster
        selectedPlayers = new HashSet<>();
        // Initializing the list of cards on the pitch.
        playerCards = new ArrayList<>();
    }

    // This method is used to initialize the layouts.
    private void initLayouts() {
        root.setId("root-pane");

        // Create the menu bar and set its ID.
        Pane menuBar = new MenuBar().createMenuBar();
        menuBar.setId("menubar");

        // Create the title and formation tags.
        Label titleTag = new Label("Selection name: " + selection.getSelectionName());
        titleTag.setId("title-tag");

        Label formationTag = new Label("Formation: " + selection.getSelectionFormation().getFormationName());
        formationTag.setId("formation-tag");

        // Create the selection details box and set its ID.
        HBox selectionDetailsBox = new HBox(titleTag, formationTag);
        selectionDetailsBox.setId("selection-details");

        // Create the selection details table and set its ID.
        VBox selectionBox = new VBox(selectionDetailsBox, initPitchGrid(), createRemoveButton());
        selectionBox.setAlignment(Pos.CENTER);

        // Adding the selectionBox and menuBar to the root layout.
        root.getChildren().addAll(menuBar, selectionBox);
    }

    // Making the pitch and grid
    private StackPane initPitchGrid() {
        // Background image of the pitch.
        ImageView pitchImageView = new ImageView(new Image(getClass().getResource("/images/background_pitch.png").toExternalForm()));
        pitchImageView.setFitWidth(1300);
        pitchImageView.setFitHeight(1100);
        // Makes sure that the image is not distorted.
        pitchImageView.setPreserveRatio(true);

        grid.setId("grid-pane");

        // Set up all the positions on the pitch.
        setupPositionButtons();

        // StackPane is used to stack the pitch image and the grid on top of each other.
        return new StackPane(pitchImageView, grid);
    }

    // This method is used to set up the position buttons on the pitch.
    private void setupPositionButtons() {
        // All players that are available for selection.
        List<Player> players = controller.getAvailablePlayers();

        // Getting the positions from the selected formation.
        List<Position> positionsFromFormation = positionController.getPositionsList(selection.getSelectionFormation().getFormationId());

        // Getting a map of existing players in selection.
        Map<Integer, Player> positionPlayerMap = controller.getPlayerPositionMap(selectionDetails);

        // For each position in the selection, make an empty playerCard.
        for (Position pos : positionsFromFormation) {
            // Every position starts as an empty card.
            PlayerCard playerCard = playerCardFactory.createCard(pos);

            // If the position is in the Map of existing players, switch the card to that player.
            Player preselectedPlayer = positionPlayerMap.get(pos.getPositionId());
            if (preselectedPlayer != null) {
                playerCard.setState(playerCardFactory.playerState(preselectedPlayer));
            }

            // Clicking on the card, triggers a method.
            playerCard.getNode().setOnMouseClicked(_ -> handlePositionSelection(playerCard, players));

            // Adding the card to the grid based on the coordinates.
            grid.add(playerCard.getNode(), pos.getXPosition(), pos.getYPosition());
            // Remember the card, so that the clear all button can function.
            playerCards.add(playerCard);
        }
    }

    // Handling when the user clicks a card.
    private void handlePositionSelection(PlayerCard playerCard, List<Player> players) {
        Position pos = playerCard.getPosition();
        // Making a previousPlayer so that you can select the old player after overwriting the spot.
        Player previousPlayer = playerCard.getPlayer();

        // Gets the players that are not selected yet.
        Map<Player, Integer> availablePlayers = controller.getProficientPlayers(pos.getPositionId(), players, selectedPlayers);

        // Give an alert if there are no suitable players.
        if (availablePlayers.isEmpty()) {
            alertService.getAlert("No players available!");
            return;
        }

        // Maps the display message in the dialogue to the player.
        Map<String, Player> displayToPlayerMap = new HashMap<>();
        // Maps the display message to the proficiency. (this is for sorting)
        Map<String, Integer> displayToProficiencyMap = new HashMap<>();
        // List of all player options for a position.
        List<String> playerOptions = new ArrayList<>();

        // For all available players, make a displayText with the playerInfo.
        for (Map.Entry<Player, Integer> entry : availablePlayers.entrySet()) {
            Player player = entry.getKey();
            int proficiency = entry.getValue();
            String displayText = player.getPlayerFirstName() + " " + player.getPlayerLastName() + " (Proficiency: " + proficiency + ")";
            // Store the displayText with the player.
            displayToPlayerMap.put(displayText, player);
            // Store the displayText with the proficiency.
            displayToProficiencyMap.put(displayText, proficiency);
            // Add the displayText as a pickable option.
            playerOptions.add(displayText);
        }

        // Sorting by proficiency, highest first. It compares all the elements of playerOptions and sorts them based on a and b values.
        playerOptions.sort((a, b) -> {
            // Lambda expression is comparing 2 values.
            int proficiencyA = displayToProficiencyMap.get(a);
            int proficiencyB = displayToProficiencyMap.get(b);
            // Makes sure that the highest integer comes first.
            return Integer.compare(proficiencyB, proficiencyA);
        });

        // If there are no available player options, stop execution.
        if (playerOptions.isEmpty()) {
            return;
        }

        // Making the dialogueBox. First parameter is the default preselected value, second the choices.
        ChoiceDialog<String> dialogue = new ChoiceDialog<>(playerOptions.getFirst(), playerOptions);
        dialogue.setTitle("Select a player");
        dialogue.setHeaderText("Choose a player for " + pos.getPositionAbreviation());
        dialogue.setContentText("Player:");

        // Result is the option that gets selected.
        Optional<String> result = dialogue.showAndWait();
        result.ifPresent(selectedText -> {
            // Gets the player from the selectedText string.
            Player selectedPlayer = displayToPlayerMap.get(selectedText);

            // Ask controller to update selection.
            boolean updated = controller.updateSelection(selection.getSelectionId(), previousPlayer, selectedPlayer, pos.getPositionId(), selectedPlayers);

            if (updated) {
                playerCard.setState(playerCardFactory.playerState(selectedPlayer));
            } else {
                alertService.getAlert("Player already selected!");
            }
        });
    }

    // Button to remove all position player links.
    private Button createRemoveButton() {
        // Create a button to remove all players from the selection.
        Button clearAllButton = new Button("Clear all");
        clearAllButton.setId("clear-all-button");

        // Clearing all positions.
        clearAllButton.setOnAction(_ -> {
            // Turn every card on the pitch back into an empty slot.
            playerCards.forEach(card -> card.setState(playerCardFactory.emptyState(card.getPosition())));
            // Clear the selected players and remove all entries from the selection details.
            selectedPlayers.clear();
            selectionDetailsService.removeAllEntries(selection.getSelectionId());
        });
        // Return the button.
        return clearAllButton;
    }
}

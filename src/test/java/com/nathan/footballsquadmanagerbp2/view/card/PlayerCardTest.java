package com.nathan.footballsquadmanagerbp2.view.card;

import com.nathan.footballsquadmanagerbp2.model.Captain;
import com.nathan.footballsquadmanagerbp2.model.Player;
import com.nathan.footballsquadmanagerbp2.model.Position;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the State pattern on a player card (refactoring step 4).
// They check that the card looks the same as before the refactoring in every state.
class PlayerCardTest {

    private Position striker;
    private Player player;
    private Player captain;

    @BeforeAll
    static void startJavaFx() {
        // Labels and VBoxes need the JavaFX toolkit. It can only be started once per test run.
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException alreadyStarted) {
            // The toolkit is already running, which is fine.
        }
    }

    @BeforeEach
    void setUp() {
        striker = new Position(1, "Striker", "ST", 2, 0);
        player = new Player(1, "Nathan", "Geers", 21, "Right", 10, "Available");
        captain = new Captain(2, "Virgil", "van Dijk", 33, "Right", 4, "Available");
    }

    // Simple content for a filled card, so the test doesn't depend on the factory or the icon file.
    private List<Node> content(Player p) {
        return List.of(new Label(p.getPlayerLastName()));
    }

    @Test
    void newCardIsEmpty() {
        PlayerCard card = new PlayerCard(striker, new EmptyState(striker));
        VBox node = card.getNode();

        assertNull(card.getPlayer());
        assertEquals(1, node.getChildren().size());
        assertEquals("ST", ((Label) node.getChildren().get(0)).getText());
        assertTrue(node.getStyleClass().contains("opacity-button"));
        assertFalse(node.getStyleClass().contains("filled"));
    }

    @Test
    void playerStateFillsCard() {
        PlayerCard card = new PlayerCard(striker, new EmptyState(striker));

        card.setState(new PlayerState(player, content(player)));

        assertSame(player, card.getPlayer());
        assertEquals("player-card", card.getNode().getId());
        assertTrue(card.getNode().getStyleClass().contains("filled"));
        assertFalse(card.getNode().getStyleClass().contains("captain"));
    }

    @Test
    void captainStateAddsCaptainClass() {
        PlayerCard card = new PlayerCard(striker, new EmptyState(striker));

        card.setState(new CaptainState(captain, content(captain)));

        assertSame(captain, card.getPlayer());
        assertTrue(card.getNode().getStyleClass().contains("filled"));
        assertTrue(card.getNode().getStyleClass().contains("captain"));
    }

    @Test
    void replacingCaptainWithPlayerRemovesCaptainClass() {
        PlayerCard card = new PlayerCard(striker, new CaptainState(captain, content(captain)));

        card.setState(new PlayerState(player, content(player)));

        assertFalse(card.getNode().getStyleClass().contains("captain"));
        assertTrue(card.getNode().getStyleClass().contains("filled"));
    }

    @Test
    void clearingCardRemovesPlayerAndStyling() {
        PlayerCard card = new PlayerCard(striker, new CaptainState(captain, content(captain)));

        card.setState(new EmptyState(striker));

        assertNull(card.getPlayer());
        assertNull(card.getNode().getId());
        assertFalse(card.getNode().getStyleClass().contains("filled"));
        assertFalse(card.getNode().getStyleClass().contains("captain"));
        // The base class stays, so an empty card still looks like an empty slot.
        assertTrue(card.getNode().getStyleClass().contains("opacity-button"));
    }

    @Test
    void styleClassesAreNotAddedTwice() {
        PlayerCard card = new PlayerCard(striker, new EmptyState(striker));

        card.setState(new PlayerState(player, content(player)));
        card.setState(new PlayerState(player, content(player)));

        long filledCount = card.getNode().getStyleClass().stream().filter("filled"::equals).count();
        assertEquals(1, filledCount);
    }
}
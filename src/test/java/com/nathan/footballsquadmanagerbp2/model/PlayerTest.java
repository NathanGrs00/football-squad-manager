package com.nathan.footballsquadmanagerbp2.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Tests for the polymorphic isCaptain() method (refactoring step 5).
class PlayerTest {

    @Test
    void normalPlayerIsNotCaptain() {
        Player player = new Player(1, "Nathan", "Geers", 21, "Right", 10, "Available");

        assertFalse(player.isCaptain());
    }

    @Test
    void captainIsCaptain() {
        Player captain = new Captain(2, "Virgil", "van Dijk", 33, "Right", 4, "Available");

        assertTrue(captain.isCaptain());
    }

    @Test
    void captainIsCaptainWhenStoredAsPlayer() {
        // The view only knows the type Player, so this is how the factory sees a captain.
        Player captainAsPlayer = new Captain(3, "Frenkie", "de Jong", 27, "Right", 21, "Available");

        assertTrue(captainAsPlayer.isCaptain());
    }
}
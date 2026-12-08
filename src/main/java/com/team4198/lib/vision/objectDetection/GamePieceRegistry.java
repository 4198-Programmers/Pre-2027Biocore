package com.team4198.lib.vision.objectDetection;

import java.util.List;

/**
 * This class provides a location to hold all known {@link TrackedGamePiece}s.
 */
public class GamePieceRegistry {

    private List<TrackedGamePiece> gamePieces = List.of();

    public GamePieceRegistry() {}

    /**
     * Adds an object detection to the {@link GamePieceRegistry}
     * @param detection
     */
    public void register(TrackedGamePiece detection) {
        gamePieces.add(detection);
    }

    /**
     * Clears the {@link GamePieceRegistry} of all game pieces
     */
    public void clear() {
        gamePieces.clear();
    }
}

package main;

import server.*;
import utils.Sound;

/**
 * Entry point and main game loop for the Pac-Man application.
 *
 * <p>Controls:
 * <ul>
 *   <li>Start screen: {@code A} for Automatic (AI) mode, {@code M} for Manual mode.</li>
 *   <li>Manual movement: {@code W} (up), {@code A} (left), {@code S} (down), {@code D} (right).</li>
 * </ul>
 */
public class PacmanMain {
    private static Character _cmd;

    public static void main(String[] args) {
        play1();
    }

    /**
     * Initializes and runs a single game session.
     */
    public static void play1() {
    	Game game = new Game();

        // Initialize the game using predefined parameters from GameInfo
        game.init(GameInfo.MY_ID, GameInfo.CYCLIC_MODE);

        // Create the game GUI and show the start screen
        GameGui gui = new GameGui(game);
        gui.showStartScreen();

        // Start the game engine
        game.play();

        // Choose algorithm: automatic or manual
        PacManAlgo man;
        if(gui.isAutomatic())
            man = GameInfo.MY_ALGO;
        else
            man = GameInfo.MANUAL_ALGO;

        // Start background music
        Sound.playLoop("resources/pacman_sound.wav");

        // Main game loop - runs while the game is actively playing (exits on DONE or LOSE)
        while (game.getStatus() == PacmanGame.PLAY) {
            // Read keyboard input only in manual mode
            if (!gui.isAutomatic() && StdDraw.hasNextKeyTyped()) {
                _cmd = StdDraw.nextKeyTyped();
            }

            // Ask the algorithm for the next move
            int dir = man.move(game);

            // Apply the move to the game
            game.move(dir);

            // Redraw the game board
            gui.drawMap();
            StdDraw.pause(GameInfo.DT);
        }

        // Stop background music when the game ends
        Sound.stop();

        // Mark game ended if still in PLAY state
        if (game.getStatus() == PacmanGame.PLAY) {
            game.end(-1);
        }
    }

    /**
     * Returns the last keyboard command entered by the user.
     *
     * @return the current command character, or null if none exists
     */
    public static Character getCMD() {return _cmd;}

    /**
     * Clears the stored keyboard command.
     */
    public static void clearCMD() {_cmd = null;}

}

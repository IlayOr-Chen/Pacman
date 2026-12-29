package algos;

import main.PacmanMain;
import server.PacManAlgo;
import server.PacmanGame;

/**
 * Keyboard-driven manual controller for Pac-Man using W, A, S, D keys.
 */
public class ManualAlgo implements PacManAlgo {

    /**
     * Default constructor.
     */
    public ManualAlgo() {
    }

    /**
     * Returns a short description of this controller.
     *
     * @return description string for manual WASD controls
     */
    @Override
    public String getInfo() {
        return "Manual keyboard controller using W (up), A (left), S (down), D (right).";
    }

    /**
     * Determines the next move of Pac-Man based on the latest keyboard input.
     *
     * @param game the current Pac-Man game instance
     * @return an integer representing the movement direction, or {@link PacmanGame#ERR} if no key was pressed
     */
    @Override
    public int move(PacmanGame game) {
        int ans = PacmanGame.ERR;

        Character cmd = PacmanMain.getCMD();
        if (cmd != null) {
            char key = Character.toLowerCase(cmd);
            if (key == 'w') ans = PacmanGame.UP;
            else if (key == 's') ans = PacmanGame.DOWN;
            else if (key == 'a') ans = PacmanGame.LEFT;
            else if (key == 'd') ans = PacmanGame.RIGHT;

            PacmanMain.clearCMD();
        }
        return ans;
    }
}

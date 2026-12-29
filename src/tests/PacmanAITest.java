package tests;

import algos.PacmanAI;
import org.junit.jupiter.api.Test;
import server.Game;
import server.PacmanGame;
import utils.Index2D;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link algos.PacmanAI}.
 */
public class PacmanAITest {

    @Test
    void testGetInfoNotBlank() {
        PacmanAI ai = new PacmanAI();
        assertNotNull(ai.getInfo());
        assertFalse(ai.getInfo().isBlank());
    }

    @Test
    void testReturnsValidDirectionOnInitialBoard() {
        Game game = new Game();
        game.init("test", true);
        game.play();
        PacmanAI ai = new PacmanAI();

        int dir = ai.move(game);
        assertTrue(
                dir == PacmanGame.UP || dir == PacmanGame.DOWN
                        || dir == PacmanGame.LEFT || dir == PacmanGame.RIGHT,
                "AI must choose a valid cardinal direction"
        );
    }

    @Test
    void testChasesAdjacentEatableGhost() {
        Game game = new Game();
        game.init("test", true);
        game.play();
        PacmanAI ai = new PacmanAI();

        // Place ghost 0 one step below Pac-Man (11,9 -> 11,8 is free pink cell) and make it eatable
        Index2D pacPos = game.getPacman();
        Index2D target = new Index2D(pacPos.getX(), pacPos.getY() - 1);
        game.getGhosts()[0].reset(target);
        game.getGhosts()[0].setEatable(System.currentTimeMillis() + 5000);
        // Make all other ghosts eatable too so threat escape doesn't override
        for (int i = 1; i < game.getGhosts().length; i++) {
            game.getGhosts()[i].setEatable(System.currentTimeMillis() + 5000);
        }

        int dir = ai.move(game);
        assertEquals(PacmanGame.DOWN, dir, "AI should step directly onto adjacent eatable ghost");
    }

    @Test
    void testSimulatedRunCompletesWithoutException() {
        Game game = new Game();
        game.init("test", true);
        game.play();
        PacmanAI ai = new PacmanAI();

        int moves = 0;
        while (game.getStatus() == PacmanGame.PLAY && moves < 1500) {
            int dir = ai.move(game);
            game.move(dir);
            moves++;
        }

        assertTrue(
                game.getStatus() == PacmanGame.DONE
                        || game.getStatus() == PacmanGame.LOSE
                        || moves == 1500
        );
        assertTrue(game.getScore() > 0);
    }
}

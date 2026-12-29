package algos;

import server.Game;
import server.GameInfo;
import server.GhostCL;
import server.PacManAlgo;
import server.PacmanGame;
import utils.Index2D;
import utils.Map;
import utils.Map2D;
import utils.Pixel2D;

import java.awt.*;
import java.util.Random;

/**
 * Autonomous BFS-based Pac-Man controller.
 * Evaluates moves at each tick using a strict priority hierarchy:
 * escape nearby dangerous ghosts -> chase reachable eatable ghosts ->
 * collect nearby power pellets -> collect nearest regular pellet.
 */
public class PacmanAI implements PacManAlgo {
    private static final int CODE = 0;
    private static final int BLUE = Game.getIntColor(Color.BLUE, CODE);
    private static final int PINK = Game.getIntColor(Color.PINK, CODE);
    private static final int GREEN = Game.getIntColor(Color.GREEN, CODE);
    private static final int BLACK = Game.getIntColor(Color.BLACK, CODE);

    private static final int THREAT_RADIUS = 6;
    private static final int POWER_PELLET_RADIUS = 4;
    private static final int CHASE_RADIUS = 6;
    private static final double CHASE_TIME_SAFETY_MARGIN_SEC = 0.5;
    private static final Random RANDOM = new Random();

    private Pixel2D pacmanPos;
    private Map2D map;

    /**
     * Constructs a new automatic Pac-Man algorithm.
     */
    public PacmanAI() {
    }

    /**
     * Returns a short description of this algorithm.
     *
     * @return algorithm description string
     */
    @Override
    public String getInfo() {
        return "Autonomous BFS-based Pac-Man navigation algorithm.";
    }

    /**
     * Computes the next movement direction for Pac-Man based on the current game state.
     *
     * @param game the current Pac-Man game instance
     * @return an integer representing the chosen movement direction
     */
    @Override
    public int move(PacmanGame game) {
        int[][] board = game.getGame(CODE);
        GhostCL[] ghosts = game.getGhosts(CODE);

        pacmanPos = parsePosition(game.getPos(CODE));
        map = new Map(board);
        if (game instanceof Game) {
            map.setCyclic(((Game) game).isCyclic());
        }

        Map2D dists = map.allDistance(pacmanPos, BLUE);

        // Mode 1: Escape from dangerous (non-eatable) ghosts
        int dir = escapeFromBlackGhosts(ghosts, dists);
        if (dir != Game.STAY) return dir;

        // Mode 2: Chase and eat nearby eatable (white) ghosts
        dir = eatWhiteGhosts(ghosts, dists);
        if (dir != Game.STAY) return dir;

        // Mode 3: Collect nearby green power pellet if ghosts are not already eatable
        if (!isGreenActive(ghosts)) {
            Pixel2D[] closestGreenPath = closestTargetPath(GREEN, dists);
            if (closestGreenPath != null && closestGreenPath.length > 1) {
                int distToGreen = dists.getPixel(closestGreenPath[closestGreenPath.length - 1]);
                if (distToGreen >= 0 && distToGreen < POWER_PELLET_RADIUS) {
                    return directionTo(closestGreenPath[1]);
                }
            }
        }

        // Mode 4: Collect nearest pink pellet
        Pixel2D[] closestPinkPath = closestTargetPath(PINK, dists);
        if (closestPinkPath != null && closestPinkPath.length > 1) {
            return directionTo(closestPinkPath[1]);
        }

        return randomLegalDir();
    }

    /**
     * Parses a "x,y" coordinate string into a Pixel2D.
     */
    private static Pixel2D parsePosition(String pos) {
        String[] parts = pos.split(",");
        int x = Integer.parseInt(parts[0].trim());
        int y = Integer.parseInt(parts[1].trim());
        return new Index2D(x, y);
    }

    /**
     * Chooses a random legal (non-wall) direction, or STAY if none exist.
     */
    private int randomLegalDir() {
        int[] dirs = {Game.UP, Game.LEFT, Game.DOWN, Game.RIGHT};
        int[] legal = new int[4];
        int count = 0;
        for (int dir : dirs) {
            Pixel2D next = pixelStep(pacmanPos, dir);
            if (map.isInside(next) && map.getPixel(next) != BLUE) {
                legal[count++] = dir;
            }
        }
        if (count == 0) return Game.STAY;
        return legal[RANDOM.nextInt(count)];
    }

    /**
     * Checks whether any ghost is currently eatable.
     */
    private boolean isGreenActive(GhostCL[] ghosts) {
        for (GhostCL g : ghosts) {
            if (g.remainTimeAsEatable(CODE) > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds the closest dangerous ghost within THREAT_RADIUS and returns an escape direction.
     */
    private int escapeFromBlackGhosts(GhostCL[] ghosts, Map2D dists) {
        int minGhostDist = Integer.MAX_VALUE;
        Pixel2D closestGhost = null;

        for (GhostCL g : ghosts) {
            if (g.remainTimeAsEatable(CODE) > 0) continue;

            Pixel2D ghostPixel = parsePosition(g.getPos(CODE));
            if (!map.isInside(ghostPixel)) continue;
            int cell = map.getPixel(ghostPixel);
            if (cell == BLUE || cell == BLACK) continue;

            int ghostDist = dists.getPixel(ghostPixel);
            if (ghostDist >= 0 && ghostDist < minGhostDist) {
                minGhostDist = ghostDist;
                closestGhost = ghostPixel;
            }
        }

        if (closestGhost == null || minGhostDist >= THREAT_RADIUS) {
            return Game.STAY;
        }

        return escapeGhost(closestGhost);
    }

    /**
     * Selects the legal direction that maximizes post-move BFS distance from the threatening ghost.
     */
    private int escapeGhost(Pixel2D ghost) {
        int bestDir = Game.STAY;
        int bestDist = -1;

        int[] dirs = {Game.UP, Game.DOWN, Game.LEFT, Game.RIGHT};
        for (int dir : dirs) {
            Pixel2D next = pixelStep(pacmanPos, dir);
            if (!map.isInside(next) || map.getPixel(next) == BLUE) continue;

            int ghostDist = map.allDistance(next, BLUE).getPixel(ghost);
            if (ghostDist > bestDist) {
                bestDist = ghostDist;
                bestDir = dir;
            }
        }

        return bestDir;
    }

    /**
     * Computes the next pixel for a single step in the given direction, respecting map cyclicity.
     */
    private Pixel2D pixelStep(Pixel2D from, int dir) {
        int x = from.getX();
        int y = from.getY();

        if (dir == Game.UP) {
            y++;
        } else if (dir == Game.DOWN) {
            y--;
        } else if (dir == Game.LEFT) {
            x--;
        } else if (dir == Game.RIGHT) {
            x++;
        }

        if (map.isCyclic()) {
            int w = map.getWidth();
            int h = map.getHeight();
            x = (x + w) % w;
            y = (y + h) % h;
        }

        return new Index2D(x, y);
    }

    /**
     * Finds the shortest path to the nearest reachable pixel matching the given color,
     * using the precomputed BFS distance map to locate the closest target in O(W * H).
     */
    private Pixel2D[] closestTargetPath(int color, Map2D dists) {
        Pixel2D bestTarget = null;
        int minDist = Integer.MAX_VALUE;

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                if (map.getPixel(x, y) == color) {
                    int d = dists.getPixel(x, y);
                    if (d > 0 && d < minDist) {
                        minDist = d;
                        bestTarget = new Index2D(x, y);
                    }
                }
            }
        }

        if (bestTarget == null) return null;
        return map.shortestPath(pacmanPos, bestTarget, BLUE);
    }

    /**
     * Chases the closest eatable ghost if reachable within its remaining eatable window.
     */
    private int eatWhiteGhosts(GhostCL[] ghosts, Map2D dists) {
        Pixel2D target = null;
        int minDist = Integer.MAX_VALUE;
        double tickSeconds = GameInfo.DT / 1000.0;

        for (GhostCL g : ghosts) {
            double remainingSec = g.remainTimeAsEatable(CODE);
            if (remainingSec <= CHASE_TIME_SAFETY_MARGIN_SEC) continue;

            Pixel2D ghostPixel = parsePosition(g.getPos(CODE));
            if (!map.isInside(ghostPixel)) continue;

            int ghostDist = dists.getPixel(ghostPixel);
            double estimatedTravelSec = ghostDist * tickSeconds;

            if (ghostDist > 0 && ghostDist <= CHASE_RADIUS
                    && ghostDist < minDist
                    && estimatedTravelSec < remainingSec - CHASE_TIME_SAFETY_MARGIN_SEC) {
                minDist = ghostDist;
                target = ghostPixel;
            }
        }

        if (target == null) return Game.STAY;

        Pixel2D[] path = map.shortestPath(pacmanPos, target, BLUE);
        if (path == null || path.length < 2) return Game.STAY;

        return directionTo(path[1]);
    }

    /**
     * Converts a neighboring pixel into a movement direction.
     */
    private int directionTo(Pixel2D next) {
        int[] dirs = {Game.UP, Game.DOWN, Game.LEFT, Game.RIGHT};
        for (int dir : dirs) {
            if (pixelStep(pacmanPos, dir).equals(next)) {
                return dir;
            }
        }
        return Game.STAY;
    }
}

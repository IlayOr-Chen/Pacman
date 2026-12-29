package server;

import algos.ManualAlgo;
import algos.PacmanAI;

/**
 * Central configuration constants for the Pac-Man game engine and controllers.
 */
public class GameInfo {
    public static final String MY_ID = "Player1";
    public static final int CASE_SCENARIO = 4; // [0,4] level
    public static final long RANDOM_SEED = 31;
    public static final boolean CYCLIC_MODE = true;
    public static final int DT = 50; // Tick delay in milliseconds [20,200]
    public static final double RESOLUTION_NORM = 1.2; // [0.75,1.2]
    private static final PacManAlgo _manualAlgo = new ManualAlgo();
    private static final PacManAlgo _myAlgo = new PacmanAI();
    public static final PacManAlgo MANUAL_ALGO = _manualAlgo;
    public static final PacManAlgo MY_ALGO = _myAlgo;
}

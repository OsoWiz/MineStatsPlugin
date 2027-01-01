package dev.osowiz.speedrunstats.util;

/**
 * Scoring for objective based game modes.
 */
public final class ObjectiveScoring {

    public static final int POINTS_PER_OBJECTIVE = 20;
    public static final int WIN_BONUS = 50;
    private static final double MAX_TIME_MULTIPLIER = 2.d;

    private ObjectiveScoring() {}

    /**
     * @param objectivePoints points collected from completed objectives
     * @param deathScore bonus for staying alive
     * @param finishTime in seconds, infinite if the runner did not win
     * @param parTime in seconds, winning faster than this multiplies the score
     * @param eloBoost multiplier for lower ranked competitors
     */
    public static int score(int objectivePoints, int deathScore, double finishTime, double parTime, float eloBoost) {
        boolean won = finishTime < Double.POSITIVE_INFINITY;
        double score = objectivePoints + deathScore + (won ? WIN_BONUS : 0);
        score *= eloBoost;
        if (won) {
            score *= Math.max(1.d, Math.min(MAX_TIME_MULTIPLIER, parTime / finishTime));
        }
        return (int) score;
    }
}

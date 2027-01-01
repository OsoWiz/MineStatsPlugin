package dev.osowiz.speedrunstats.games;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Progress of a single competitor (a team or a solo runner) towards the goals of a game.
 */
public class ObjectiveProgress {

    private final List<String> goals;
    private final boolean ordered;
    private final int required;
    private final Set<String> completed = new LinkedHashSet<>();

    /**
     * @param goals that count towards winning
     * @param ordered whether the goals must be completed in the listed order
     * @param required number of goals needed to win
     */
    public ObjectiveProgress(List<String> goals, boolean ordered, int required) {
        this.goals = List.copyOf(goals);
        this.ordered = ordered;
        this.required = required;
    }

    /**
     * @return true if the goal counted as new progress.
     */
    public boolean complete(String goal) {
        if (isComplete() || !goals.contains(goal) || completed.contains(goal)) {
            return false;
        }
        if (ordered && !goals.get(completed.size()).equals(goal)) {
            return false;
        }
        return completed.add(goal);
    }

    public boolean isCompleted(String goal) {
        return completed.contains(goal);
    }

    public boolean isComplete() {
        return completed.size() >= required;
    }

    public int count() {
        return completed.size();
    }

    public int required() {
        return required;
    }
}

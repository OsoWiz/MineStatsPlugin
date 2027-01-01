package dev.osowiz.speedrunstats.games.settings;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/**
 * Rule changes that can be applied on top of any game mode. Each combination is ranked as its own category.
 */
public enum Modifier {

    ELYTRA("elytra");

    private final String key;

    Modifier(String key) {
        this.key = key;
    }

    public String getKey() {
        return key;
    }

    /**
     * Parses modifier keys, ignoring unknown ones.
     */
    public static Set<Modifier> fromKeys(Collection<String> keys) {
        Set<Modifier> modifiers = EnumSet.noneOf(Modifier.class);
        for (String key : keys) {
            for (Modifier modifier : values()) {
                if (modifier.key.equalsIgnoreCase(key)) {
                    modifiers.add(modifier);
                }
            }
        }
        return modifiers;
    }
}

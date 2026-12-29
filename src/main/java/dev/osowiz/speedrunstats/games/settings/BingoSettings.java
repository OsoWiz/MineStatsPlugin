package dev.osowiz.speedrunstats.games.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Settings for the achievement card game.
 *
 * @param selection how the card is chosen
 * @param cardSize number of achievements drawn to a random card
 * @param required number of achievements from the card needed to win
 * @param pool achievements a random card is drawn from
 * @param fixedCard the card used with fixed selection
 */
public record BingoSettings(Selection selection, int cardSize, int required, List<String> pool, List<String> fixedCard)
        implements ModeSettings {

    public enum Selection {
        RANDOM, FIXED
    }

    public static final List<String> DEFAULT_POOL = List.of(
            "story/mine_stone", "story/upgrade_tools", "story/smelt_iron", "story/iron_tools",
            "story/obtain_armor", "story/lava_bucket", "story/form_obsidian", "story/deflect_arrow",
            "story/enter_the_nether", "story/mine_diamond", "story/enchant_item",
            "adventure/kill_a_mob", "adventure/sleep_in_bed", "adventure/shoot_arrow", "adventure/trade",
            "adventure/ol_betsy", "adventure/summon_iron_golem",
            "husbandry/plant_seed", "husbandry/tame_an_animal", "husbandry/breed_an_animal",
            "husbandry/fishy_business", "husbandry/tactical_fishing",
            "nether/find_bastion", "nether/find_fortress", "nether/obtain_blaze_rod", "nether/distract_piglin");

    public BingoSettings {
        pool = pool.isEmpty() ? DEFAULT_POOL : pool.stream().distinct().toList();
        fixedCard = fixedCard.stream().distinct().toList();
        if (selection == Selection.FIXED && fixedCard.isEmpty()) {
            selection = Selection.RANDOM;
        }
        int available = selection == Selection.FIXED ? fixedCard.size() : pool.size();
        cardSize = selection == Selection.FIXED ? available : Math.max(1, Math.min(cardSize, available));
        required = required < 1 ? cardSize : Math.min(required, cardSize);
    }

    /**
     * Draws the card for a game.
     * @param isValid filter for achievements that exist on the server
     * @return the card, which may be smaller than the configured size if there are not enough valid achievements.
     */
    public List<String> drawCard(Random random, java.util.function.Predicate<String> isValid) {
        List<String> candidates = new ArrayList<>(selection == Selection.FIXED ? fixedCard : pool);
        candidates.removeIf(isValid.negate());
        if (selection == Selection.RANDOM) {
            Collections.shuffle(candidates, random);
        }
        return List.copyOf(candidates.subList(0, Math.min(cardSize, candidates.size())));
    }

    @Override
    public GameType type() {
        return GameType.BINGO;
    }

    @Override
    public String variant() {
        String variant = selection.name().toLowerCase() + "-" + required + "of" + cardSize;
        if (selection == Selection.FIXED) {
            variant += "=" + String.join(",", fixedCard.stream().sorted().toList());
        } else if (!pool.equals(DEFAULT_POOL)) {
            variant += "=" + String.join(",", pool.stream().sorted().toList());
        }
        return variant;
    }

    @Override
    public Map<String, String> describe() {
        return Map.of(
                "selection", selection.name().toLowerCase(),
                "card_size", String.valueOf(cardSize),
                "required", String.valueOf(required));
    }
}

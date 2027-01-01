import dev.osowiz.speedrunstats.documents.PlayerDocument;
import dev.osowiz.speedrunstats.documents.RunDocument;
import dev.osowiz.speedrunstats.games.ObjectiveProgress;
import dev.osowiz.speedrunstats.games.settings.*;
import dev.osowiz.speedrunstats.util.ObjectiveScoring;
import org.junit.Assert;
import org.junit.Test;

import java.util.*;

public class GameModeTest {

    @Test
    public void configurablePathsAreSpecificToTheMode() {
        Assert.assertTrue(GameType.STANDARD.configurablePaths().isEmpty());
        Assert.assertTrue(GameType.BINGO.configurablePaths().contains("bingo.pool"));
        Assert.assertFalse(GameType.HEIGHT_RACE.configurablePaths().contains("bingo.pool"));
        Assert.assertTrue(GameType.BOSS_HUNT.configurablePaths().contains("boss_hunt.bosses"));
    }

    @Test
    public void orderedProgressIgnoresGoalsOutOfOrder()
    {
        ObjectiveProgress progress = new ObjectiveProgress(List.of("wither", "warden"), true, 2);
        Assert.assertFalse(progress.complete("warden"));
        Assert.assertTrue(progress.complete("wither"));
        Assert.assertFalse(progress.complete("wither"));
        Assert.assertTrue(progress.complete("warden"));
        Assert.assertTrue(progress.isComplete());
    }

    @Test
    public void unorderedProgressCompletesAtRequiredCount()
    {
        ObjectiveProgress progress = new ObjectiveProgress(List.of("a", "b", "c"), false, 2);
        Assert.assertFalse(progress.complete("unknown"));
        Assert.assertTrue(progress.complete("c"));
        Assert.assertTrue(progress.complete("a"));
        Assert.assertTrue(progress.isComplete());
        Assert.assertFalse(progress.complete("b"));
    }

    @Test
    public void categoriesSeparateConfigurations()
    {
        Assert.assertEquals("standard", new StandardSettings().category(Set.of()));
        Assert.assertEquals("standard+elytra",
                new StandardSettings().category(Modifier.fromKeys(List.of("ELYTRA", "nonsense"))));
        BossHuntSettings ordered = BossHuntSettings.fromNames(List.of("wither", "warden"), true);
        BossHuntSettings reversed = BossHuntSettings.fromNames(List.of("warden", "wither"), true);
        Assert.assertNotEquals(ordered.category(Set.of()), reversed.category(Set.of()));
        Assert.assertEquals(BossHuntSettings.fromNames(List.of("wither", "warden"), false).category(Set.of()),
                BossHuntSettings.fromNames(List.of("warden", "wither"), false).category(Set.of()));
        Assert.assertEquals("height_race:bottom", new HeightRaceSettings(
                HeightRaceSettings.Direction.BOTTOM, null, false).category(Set.of()));
    }

    @Test
    public void bingoCardOnlyContainsValidAchievements()
    {
        BingoSettings random = new BingoSettings(BingoSettings.Selection.RANDOM, 5, 3,
                List.of("a", "b", "b", "invalid"), List.of());
        Assert.assertEquals(Set.of("a", "b"),
                Set.copyOf(random.drawCard(new Random(1), key -> !key.equals("invalid"))));

        BingoSettings fixed = new BingoSettings(BingoSettings.Selection.FIXED, 1, 0, List.of(), List.of("x", "y"));
        Assert.assertEquals(List.of("x", "y"), fixed.drawCard(new Random(1), key -> true));
        Assert.assertEquals(2, fixed.required());
    }

    @Test
    public void heightTargetDependsOnDirection()
    {
        HeightRaceSettings top = new HeightRaceSettings(HeightRaceSettings.Direction.TOP, null, false);
        Assert.assertFalse(top.isReached(319));
        Assert.assertTrue(top.isReached(320));
        HeightRaceSettings bottom = new HeightRaceSettings(HeightRaceSettings.Direction.BOTTOM, null, false);
        Assert.assertTrue(bottom.isReached(-60));
        Assert.assertFalse(bottom.isReached(-59));
    }

    @Test
    public void timeMultiplierOnlyRewardsFastWinners()
    {
        int loser = ObjectiveScoring.score(40, 10, Double.POSITIVE_INFINITY, 600, 1.f);
        Assert.assertEquals(50, loser);
        Assert.assertEquals(100, ObjectiveScoring.score(40, 10, 1200, 600, 1.f));
        Assert.assertEquals(200, ObjectiveScoring.score(40, 10, 10, 600, 1.f));
    }

    @Test
    public void otherCategoriesDoNotChangeStandardStats()
    {
        UUID player = UUID.randomUUID();
        PlayerDocument document = new PlayerDocument(player, "runner", 3, 0, 0, 0, 500, 3000.0);
        RunDocument standard = new RunDocument(player, UUID.randomUUID(), "runner", "standard", 0, 3000, 1, 0, 500, new Date());
        RunDocument bingo = new RunDocument(player, UUID.randomUUID(), "runner", "bingo:random-5of5", 0, 100, 2, 1, 900, new Date());

        document.updateStats(List.of(standard, bingo), "bingo:random-5of5", 4);

        Assert.assertEquals(Integer.valueOf(3), document.getRankCode());
        Assert.assertEquals(Integer.valueOf(500), document.getHighestScore());
        Assert.assertEquals(3000.0, document.getFastestTimeInSeconds(), 0.0);
        Assert.assertEquals(Integer.valueOf(3), document.getAllKills());
        Assert.assertEquals(100.0, document.statsForCategory("bingo:random-5of5").getFastestTimeInSeconds(), 0.0);
        Assert.assertEquals(Integer.valueOf(4), document.statsForCategory("bingo:random-5of5").getRankCode());
    }
}

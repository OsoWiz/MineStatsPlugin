package dev.osowiz.speedrunstats.documents;

import dev.osowiz.speedrunstats.games.settings.ModeSettings;
import dev.osowiz.speedrunstats.util.Rank;
import org.bson.codecs.pojo.annotations.BsonId;
import org.bson.codecs.pojo.annotations.BsonProperty;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerDocument {

    @BsonId
    @BsonProperty("_id")
    private UUID id;
    @BsonProperty("name")
    private String name;
    @BsonProperty("rank_code")
    private Integer rankCode;
    @BsonProperty("kills")
    private Integer allKills;
    @BsonProperty("deaths")
    private Integer allDeaths;
    @BsonProperty("games_played")
    private Integer gamesPlayed;
    @BsonProperty("highest_score")
    private Integer highestScore;
    @BsonProperty("fastest_time")
    private Double fastestTimeInSeconds;
    // categories other than standard, the fields above describe the standard speedrun
    @BsonProperty("category_stats")
    private Map<String, CategoryStats> categoryStats = new HashMap<>();

    public PlayerDocument(UUID uid, String name, int rankCode, int allKills, int allDeaths, int gamesPlayed, int highestScore, double fastestTimeInSeconds) {
        this.id = uid;
        this.name = name;
        this.rankCode = rankCode;
        this.allKills = allKills;
        this.allDeaths = allDeaths;
        this.gamesPlayed = gamesPlayed;
        this.highestScore = highestScore;
        this.fastestTimeInSeconds = fastestTimeInSeconds;
    }

    public PlayerDocument() {
        // default constructor for mongo
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRankCode() {
        return rankCode;
    }

    public Rank getRank() {
        return Rank.fromCode(rankCode);
    }

    public void setRankCode(Integer rankCode) {
        this.rankCode = rankCode;
    }

    public Integer getAllKills() {
        return allKills;
    }

    public void setAllKills(Integer allKills) {
        this.allKills = allKills;
    }

    public Integer getAllDeaths() {
        return allDeaths;
    }

    public void setAllDeaths(Integer allDeaths) {
        this.allDeaths = allDeaths;
    }

    public Integer getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(Integer gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public Integer getHighestScore() {
        return highestScore;
    }

    public void setHighestScore(Integer highestScore) {
        this.highestScore = highestScore;
    }

    public Double getFastestTimeInSeconds() {
        return fastestTimeInSeconds;
    }

    public void setFastestTimeInSeconds(Double fastestTimeInSeconds) {
        this.fastestTimeInSeconds = fastestTimeInSeconds;
    }

    public Map<String, CategoryStats> getCategoryStats() {
        return categoryStats;
    }

    public void setCategoryStats(Map<String, CategoryStats> categoryStats) {
        this.categoryStats = categoryStats;
    }

    /**
     * @return the stats of the player in the category, empty stats if never played.
     */
    public CategoryStats statsForCategory(String category) {
        if (ModeSettings.STANDARD_CATEGORY.equals(category)) {
            return new CategoryStats(rankCode, gamesPlayed, highestScore, fastestTimeInSeconds);
        }
        return categoryStats.getOrDefault(category, new CategoryStats());
    }

    /**
     * Updates the stats of one category based on all the runs of the player.
     */
    public void updateStats(List<RunDocument> allRuns, String category, int newRankCode) {
        gamesPlayed = allRuns.size();
        allKills = allRuns.stream().mapToInt(RunDocument::getKills).sum();
        allDeaths = allRuns.stream().mapToInt(RunDocument::getDeaths).sum();

        List<RunDocument> categoryRuns = allRuns.stream().filter(run -> category.equals(run.getCategory())).toList();
        CategoryStats stats = new CategoryStats(
                newRankCode,
                categoryRuns.size(),
                categoryRuns.stream().mapToInt(RunDocument::getScore).max().orElse(0),
                categoryRuns.stream().mapToDouble(RunDocument::getTime).min().orElse(Double.POSITIVE_INFINITY));
        if (ModeSettings.STANDARD_CATEGORY.equals(category)) {
            rankCode = stats.getRankCode();
            highestScore = stats.getHighestScore();
            fastestTimeInSeconds = stats.getFastestTimeInSeconds();
        } else {
            categoryStats.put(category, stats);
        }
    }

    public Double getKillsPerGame() {
        if(gamesPlayed > 0)
            return (double) allKills / gamesPlayed;
        return 0.0;
    }

}

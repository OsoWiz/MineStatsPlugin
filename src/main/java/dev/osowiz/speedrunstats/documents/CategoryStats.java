package dev.osowiz.speedrunstats.documents;

import org.bson.codecs.pojo.annotations.BsonProperty;

/**
 * Statistics of a player in a single game category.
 */
public class CategoryStats {

    @BsonProperty("rank_code")
    private Integer rankCode = 0;
    @BsonProperty("games_played")
    private Integer gamesPlayed = 0;
    @BsonProperty("highest_score")
    private Integer highestScore = 0;
    @BsonProperty("fastest_time")
    private Double fastestTimeInSeconds = Double.POSITIVE_INFINITY;

    public CategoryStats() {
        // default constructor for mongo
    }

    public CategoryStats(int rankCode, int gamesPlayed, int highestScore, double fastestTimeInSeconds) {
        this.rankCode = rankCode;
        this.gamesPlayed = gamesPlayed;
        this.highestScore = highestScore;
        this.fastestTimeInSeconds = fastestTimeInSeconds;
    }

    public Integer getRankCode() {
        return rankCode;
    }

    public void setRankCode(Integer rankCode) {
        this.rankCode = rankCode;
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
}

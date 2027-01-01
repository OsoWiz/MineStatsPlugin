package dev.osowiz.speedrunstats.games;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.documents.GameDocument;
import dev.osowiz.speedrunstats.enums.Statistic;
import dev.osowiz.speedrunstats.games.settings.GameType;
import dev.osowiz.speedrunstats.games.settings.ModeSettings;
import dev.osowiz.speedrunstats.games.settings.Modifier;
import dev.osowiz.speedrunstats.listeners.*;
import dev.osowiz.speedrunstats.prompts.TeamJoinPrompt;
import dev.osowiz.speedrunstats.runnable.ScoreboardSwapTask;
import dev.osowiz.speedrunstats.util.*;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.logging.Logger;

/**
 * A game between runners, possibly grouped into teams. This class handles everything that is common to all game modes:
 * team formation, the start countdown, finishing and saving the results. The game modes define the objectives,
 * the conditions for starting and finishing and the scoring.
 */
public abstract class Game {

    // members
    protected ArrayList<SpeedRunner> runners = new ArrayList<SpeedRunner>();
    protected SpeedrunStats plugin;
    protected Date gameDate = new Date();
    protected long startTimeNs; // start time in nanoseconds
    protected List<SpeedrunTeam> teams = new ArrayList<SpeedrunTeam>();
    // public to allow easy access to prompts. todo pass the builder only?
    public TeamBuilder teamBuilder = new TeamBuilder();
    // each gametype has their respective listeners
    protected ArrayList<SpeedrunListenerBase> listeners = new ArrayList<SpeedrunListenerBase>();

    protected SpeedrunConfig config;
    protected StatisticsHandler statsHandler;
    // Todo move scoreboard related stuff elsewhere.
    protected SpeedrunScoreBoardManager scoreBoardManager;
    Scoreboard defaultScoreBoard; // scoreboard to show when player joins the server

    public boolean isOn = false;
    private boolean finished = false;
    int triviaBoardTaskID = -1;

    private final ModeSettings settings;
    private final Set<Modifier> modifiers;

    protected Game(SpeedrunStats plugin, SpeedrunConfig config, ModeSettings settings)
    {
        this.plugin = plugin;
        this.config = config;
        this.teamBuilder.setStrategy(config.teamFormation).setPolicy(config.teamPolicy)
                .setSizeOrCount(config.teamSizeOrCount);
        this.settings = settings;
        this.modifiers = config.modifiers;
        this.statsHandler = new StatisticsHandler(this);
        for (Statistic statistic : new Statistic[] { Statistic.TARGET_HIT, Statistic.CHESTS_OPENED,
                Statistic.ANIMALS_BRED, Statistic.FISH_CAUGHT, Statistic.DAMAGE_BLOCKED_BY_SHIELD,
                Statistic.DAMAGE_DEALT, Statistic.DAMAGE_TAKEN, Statistic.SNEAK_TIME }) {
            this.statsHandler.addStatistic(statistic);
        }

        addListener(new WorldListener(plugin, this));
        addListener(new PlayerJoinListener(plugin, this));
        addListener(new MovementPreventer(plugin));
        addListener(new CatchupListener(plugin, this));
        addListener(new KillDeathListener(plugin, this));
        addListener(new PiglinbruteSpawnPreventer(plugin));
        addListener(new PiglinLootTableFixer(plugin, config.lootTable));
        addListener(new PlayerQuitListener(plugin));
        addListener(new BlockBreakPreventer(plugin));
        addListener(new DamagePreventListener(plugin));
        addListener(new LocatorBarListener(plugin));
        if (!modifiers.isEmpty()) {
            addListener(new ModifierListener(plugin, this));
        }

        // prevent pvp in all worlds at start
        plugin.getServer().getWorlds().forEach(world -> {
            plugin.getLogger().info("PVP is off in world " + world.getName());
            world.setPVP(false);
        });
    }

    protected void addListener(SpeedrunListenerBase listener) {
        listeners.add(listener);
        listener.register();
    }

    // public methods

    public SpeedRunner getRunnerByName(String nameToSearch) {
        for(SpeedRunner runner : runners) {
            if(runner.getName().equals(nameToSearch)){
                return runner;
            }
        }
        return null;
    }

    public Logger getLogger() {
        return plugin.getLogger();
    }

    public StatisticsHandler getStatsHandler() {
        return statsHandler;
    }

    /**
     * Schedules a task to be run after a delay.
     * @param task to run
     * @param delayInSeconds delay in seconds
     */
    public void scheduleTask(Runnable task, float delayInSeconds)
    {
        plugin.scheduleTask(task, delayInSeconds);
    }

    public Date getGameDate()
    {
        return gameDate;
    }

    public void registerScoreBoardManager()
    {
        plugin.getLogger().info("Registering scoreboardmanager");
        this.scoreBoardManager = new SpeedrunScoreBoardManager(plugin.getServer().getScoreboardManager());
        this.triviaBoardTaskID = generateAndRunTriviaBoards();
    }

    /** Detaches a pre-game instance before its settings are replaced. */
    public void dispose() {
        cancelTriviaBoards();
        listeners.forEach(SpeedrunListenerBase::unregister);
    }

    public void initializeAfterWorldLoad() {
        unregisterListener(WorldListener.class.getName());
        registerScoreBoardManager();
    }

    protected int generateAndRunTriviaBoards()
    {
        plugin.getLogger().info("Generating trivia boards");
        // trivia boards are registered here currently. Perhaps this should be moved or configured later.
        List<GameDocument> top5FastestRuns = plugin.getDatabase().getFastestNGames(5, getCategory());
        String fastestTitle = "Top 5 fastest runs:";
        String highestScoreTitle = "Top 5 highest scores:";
        String mostDeathsTitle = "Top 5 most deaths combined:";
        String mostKillsTitle = "Top 5 killers:";
        String mostKillsPerGameTitle = "Top 5 kills per game:";
        String highestRankTitle = "Top 5 highest ranks:";
        List<String> fastestTriviaLines = top5FastestRuns.stream().map(gameDocument -> ChatColor.BOLD + Helpers.timeToString(gameDocument.getCompletionTime()) + ChatColor.RESET +
                " by " + gameDocument.getWinnerNames() + " on " + gameDocument.getDate()).toList();
        List<String> highestScores =  plugin.getDatabase().getTopNPlayersByScore(5).stream().map(player ->
                ChatColor.BOLD + "" + Rank.fromCode(player.getRankCode()).getColor() + player.getName() + ChatColor.RESET
                        + " with " + player.getHighestScore()).toList();
        List<String> mostDeaths =  plugin.getDatabase().getTopNPlayersByDeaths(5).stream().map(player ->
                ChatColor.BOLD + "" + Rank.fromCode(player.getRankCode()).getColor() + player.getName() + ChatColor.RESET
                        + " with " + player.getAllDeaths()).toList();
        List<String> mostKills =  plugin.getDatabase().getTopNPlayersByKills(5).stream().map(player ->
                ChatColor.BOLD + "" + Rank.fromCode(player.getRankCode()).getColor() + player.getName() + ChatColor.RESET
                        + " with " + player.getAllKills()).toList();
        List<String> highestRanks =  plugin.getDatabase().getTopNRankedPlayers(5).stream().map(player ->
                ChatColor.BOLD + "" + Rank.fromCode(player.getRankCode()).getColor() + player.getName() + ChatColor.RESET
                        + " with " + Rank.fromCode(player.getRankCode()).getName()).toList();
        List<String> highestKillsPerGame = plugin.getDatabase().getTopNPlayersByKillsPerGame(5).stream().map(player ->
                ChatColor.BOLD + "" + Rank.fromCode(player.getRankCode()).getColor() + player.getName() + ChatColor.RESET
                        + " with " + String.format("%.2f", player.getKillsPerGame())).toList();

        this.scoreBoardManager.createScoreBoardWithContent("top5fastest", fastestTitle, fastestTriviaLines);
        this.scoreBoardManager.createScoreBoardWithContent("top5highest", highestScoreTitle, highestScores);
        this.scoreBoardManager.createScoreBoardWithContent("top5deaths", mostDeathsTitle, mostDeaths);
        this.scoreBoardManager.createScoreBoardWithContent("top5kills", mostKillsTitle, mostKills);
        this.scoreBoardManager.createScoreBoardWithContent("top5ranks", highestRankTitle, highestRanks);
        this.scoreBoardManager.createScoreBoardWithContent("top5kpg", mostKillsPerGameTitle, highestKillsPerGame);
        List<String> triviaBoards = new ArrayList<>();
        triviaBoards.add("default");
        triviaBoards.add("top5fastest");
        triviaBoards.add("top5highest");
        triviaBoards.add("top5deaths");
        triviaBoards.add("top5kills");
        triviaBoards.add("top5ranks");
        triviaBoards.add("top5kpg");
        return this.plugin.scheduleRecurrentTask(new ScoreboardSwapTask(triviaBoards, scoreBoardManager), 5, 10);
    }

    /**
     * Cancels the trivia board task and clears all scoreboards.
     */
    protected void cancelTriviaBoards()
    {
        if(triviaBoardTaskID != -1)
        {
            plugin.cancelTask(triviaBoardTaskID);
            runners.stream().filter(runner -> runner.spigotPlayer.isOnline()).forEach(SpeedRunner::clearScoreBoard);
        }
    }

    public SpeedRunner getRunnerByID(UUID uid) {
        for(SpeedRunner runner : runners) {
            if(runner.uid.equals(uid)){
                return runner;
            }
        }
        return null;
    }

    public List<SpeedRunner> getRunners() {
        return runners;
    }

    public boolean containsRunner(UUID uid){
        for(SpeedRunner runner : runners){
            if(runner.spigotPlayer.getUniqueId().equals(uid)){
                return true;
            }
        }
        return false;
    }

    public boolean containsRunner(String name){
        for(SpeedRunner runner : runners){
            if(runner.getName().equals(name)){
                return true;
            }
        }
        return false;
    }

    public boolean containsPlayer(Player player){
        for(SpeedRunner runner : runners){
            if(runner.spigotPlayer.getUniqueId().equals(player.getUniqueId())){
                return true;
            }
        }
        return false;
    }

    public void initScoreboard(){
        defaultScoreBoard = plugin.getServer().getScoreboardManager().getNewScoreboard();
        Objective newObj = defaultScoreBoard.registerNewObjective("speedrun", "dummy", "Speedrun", RenderType.INTEGER);
        newObj.setDisplaySlot(DisplaySlot.SIDEBAR);
        newObj.setDisplayName( "Welcome to  " + gameDate.toString());
        Score numPlayers = newObj.getScore("Players: ");
        numPlayers.setScore(runners.size());
    }

    /**
     * Unregisters a listener from this game.
     * @param listenerName to unregister
     */
    public void unregisterListener(String listenerName)
    {
        this.listeners.stream().filter(listener -> listener.name.equals(listenerName)).forEach(SpeedrunListenerBase::unregister);
    }

    public SpeedrunConfig getConfig(){
        return config;
    }

    /**
     * Sets the configuration for the game.
     * @param config configuration for the game.
     */
    public void setConfig(SpeedrunConfig config){
        this.config = config;
    }

    /**
     * Adds a player to the game.
     */
    public void addRunner(SpeedRunner runner) {
        runners.add(runner);
        scoreBoardManager.updateDefaultScoreBoard();
        if (runner.spigotPlayer.isOnline()) scoreBoardManager.getDefaultScoreBoard().setToRunner(runner);
    }

    public SpeedrunTeam getTeamByID(int teamID){
        for(SpeedrunTeam team : teams){
            if(team.teamID == teamID){
                return team;
            }
        }
        return null;
    }

    public boolean isTeamGame(){
        return !teams.isEmpty();
    }

    public int getTeamCount(){
        return teams.size();
    }

    public double getCooldownTime(){
        return config.catchupCooldown;
    }

    public float getAverageRank(){
        if(runners.isEmpty())
        {
            return 0.f;
        }

        float sum = 0;
        for(SpeedRunner runner : runners) {
            sum += runner.rank.getCode();
        }
        return sum / runners.size();
    }

    public int getHighScore(){
        int highScore = 0;
        for(SpeedRunner runner : runners) {
            if(runner.stats.getPoints() > highScore){
                highScore = runner.stats.getPoints();
            }
        }
        return highScore;
    }

    /**
     * Returns the start time of the game in nanoseconds.
     * @return start time in nanoseconds
     */
    public long getStartTime(){ return startTimeNs;}

    public GameType getGameType() {
        return settings.type();
    }

    /**
     * Returns the category of the game, determined by the game mode, its configuration and the modifiers.
     * @return category of the game
     */
    public String getCategory() {
        return settings.category(modifiers);
    }

    public Set<Modifier> getModifiers() {
        return modifiers;
    }

    /**
     * @return the configuration of the game mode as saved to the database.
     */
    public Map<String, String> getSettingsDescription() {
        return settings.describe();
    }

    /**
     * @return the runners competing together with the given runner, including the runner.
     */
    public List<SpeedRunner> getCompetitorMembers(SpeedRunner runner) {
        if (isTeamGame() && runner.teamID > SpeedrunTeam.NONE) {
            return getTeamByID(runner.teamID).getRunners();
        }
        return List.of(runner);
    }

    /**
     * Starts the game after a random countdown, if the game mode is able to start.
     * @return false if the game could not be started.
     */
    public boolean startGame() {
        if (runners.isEmpty()) {
            broadcastMessage("At least one runner is needed to start.");
            return false;
        }
        if (config.standardTeamSize > 0 && teamBuilder.getStrategy() != FormationStrategy.LOOSE
                && teamBuilder.getTeamCount(runners.size()) > ChatColorList.numColors()) {
            broadcastMessage("There are too many teams for the available colors; adjust the team configuration.");
            return false;
        }
        if (!prepare()) {
            return false;
        }
        cancelTriviaBoards();
        broadcastMessage("Game starting in 10 to 20 seconds!");

        // create teams
        if(0 < config.standardTeamSize ) {
            this.teams = teamBuilder.build(runners);
            broadcastMessage("Teams are as follows:");
            this.teams.forEach(team -> broadcastMessage(team.getTeamAsString()));
            Helpers.tellPlayersTheirTeam(teams);
        }
        describeObjectives(null).forEach(this::broadcastMessage);

        int randomCountdown = new Random().nextInt(11) + 10;
        scheduleTask(this::begin, randomCountdown);
        return true;
    }

    private void begin() {
        onStart();
        broadcastMessage("Game has started!");
        startTimeNs = System.nanoTime();
        isOn = true;
        plugin.getServer().getWorlds().forEach(world -> world.setPVP(true));
        runners.forEach(runner -> {
            runner.spigotPlayer.playSound(runner.spigotPlayer.getLocation(), Soundbank.getRandomGoatHorn(), 3.f, 1.f);
            modifiers.forEach(modifier -> ModifierListener.apply(modifier, runner.spigotPlayer));
        });
        unregisterListener(BlockBreakPreventer.name);
        unregisterListener(MovementPreventer.name);
        unregisterListener(DamagePreventListener.name);
    }

    /**
     * Starting condition of the game mode, checked before the countdown.
     * @return false to prevent the game from starting.
     */
    protected boolean prepare() {
        return true;
    }

    /**
     * Called on the server thread when the countdown ends, right before the game is on.
     */
    protected void onStart() {
    }

    /**
     * Ends the game with the given runner, and their team, as the winners. Only the first call has an effect.
     */
    public void finish(SpeedRunner winner) {
        if (finished) {
            return;
        }
        double elapsedTimeInSeconds = Helpers.nanoToSeconds(System.nanoTime() - startTimeNs);
        getCompetitorMembers(winner).forEach(member -> member.time = elapsedTimeInSeconds);

        SpeedrunTeam team = isTeamGame() ? getTeamByID(winner.teamID) : null;
        String winnerName = team != null
                ? team.teamColor + "Team " + team.teamID + " " + ChatColor.RESET
                : winner.getName();
        broadcastMessage(winnerName + " has finished the game in " + Helpers.timeToString(elapsedTimeInSeconds) + "!");
        endGame();
    }

    /**
     * Ends the game and saves the results.
     */
    public void endGame() {
        if (finished) {
            return;
        }
        finished = true;
        this.isOn = false;
        runners.forEach(runner -> {
            runner.spigotPlayer.setGameMode(GameMode.SPECTATOR);
        }); // allow flight and spectating after the game
        // if a team game, send results to players
        if(this.isTeamGame())
        {
            teams.sort(Comparator
                    .comparingDouble((SpeedrunTeam team) -> team.getRunners().stream()
                            .mapToDouble(runner -> runner.time).min().orElse(Double.POSITIVE_INFINITY))
                    .thenComparing(team -> team.getRunners().stream()
                            .mapToInt(this::getProgress).max().orElse(0), Comparator.reverseOrder()));
            Helpers.sendResultsToPlayers(teams);
        }

        plugin.showFinishedResults(this, statsHandler.calculateLeaders());
        plugin.uploadFinishedGameData();
    }

    public abstract int calculateFinalScore(SpeedRunner runner, float averageRank);

    /**
     * @return the number of objectives the runner, or their team, has completed.
     */
    public abstract int getProgress(SpeedRunner runner);

    /**
     * Human readable description of the objectives.
     * @param runner whose progress to include, or null to only describe the objectives.
     */
    public abstract List<String> describeObjectives(SpeedRunner runner);

    public void askPlayerChoices() {
        ConversationFactory factory = new ConversationFactory(plugin)
                .withFirstPrompt(new TeamJoinPrompt(this, teamBuilder.getTeamCount(runners.size())))
                .withEscapeSequence("cancel")
                .withTimeout(60)
                .thatExcludesNonPlayersWithMessage("You must be a player to join a team")
                .addConversationAbandonedListener(new ConfigurationAbandonListener());
        for(SpeedRunner runner : runners) {
           if (runner.spigotPlayer.isOnline()) factory.buildConversation(runner.spigotPlayer).begin();
        }
    }

    /**
     * Broadcasts a message to all players.
     * @param message
     */
    public void broadcastMessage(String message){
        plugin.getServer().broadcastMessage(message);
    }


    // private methods

}

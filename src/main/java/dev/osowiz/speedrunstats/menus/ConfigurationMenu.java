package dev.osowiz.speedrunstats.menus;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.games.Game;
import dev.osowiz.speedrunstats.games.settings.BingoSettings;
import dev.osowiz.speedrunstats.games.settings.BossHuntSettings;
import dev.osowiz.speedrunstats.games.settings.GameType;
import dev.osowiz.speedrunstats.util.ChatColorList;
import dev.osowiz.speedrunstats.util.FormationStrategy;
import dev.osowiz.speedrunstats.util.RafflePolicy;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.StringPrompt;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

public class ConfigurationMenu implements Listener {
    private final SpeedrunStats plugin;
    private static final List<String> COMMON_PATHS = List.of("prevent_movement_at_start", "catchup_cooldown", "modifiers");

    private static class Session implements InventoryHolder {
        private final Game game;
        private final YamlConfiguration settings = new YamlConfiguration();
        private FormationStrategy strategy;
        private RafflePolicy policy;
        private int sizeOrCount;
        private Inventory inventory;
        private final List<String> paths = new ArrayList<>();

        private Session(Game game) {
            this.game = game;
            strategy = game.teamBuilder.getStrategy();
            policy = game.teamBuilder.getPolicy();
            sizeOrCount = game.teamBuilder.getSizeOrCount();
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public ConfigurationMenu(SpeedrunStats plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        if (plugin.hasStarted) {
            player.sendMessage("The game has already started.");
            return;
        }
        Session session = new Session(plugin.getGame());
        if (plugin.getConfig().getDefaults() != null) {
            session.settings.setDefaults(plugin.getConfig().getDefaults());
            session.settings.options().copyDefaults(true);
        }
        for (String path : plugin.getConfig().getKeys(true)) {
            if (!plugin.getConfig().isConfigurationSection(path)) {
                session.settings.set(path, plugin.getConfig().get(path));
            }
        }
        show(player, session);
    }

    private void show(Player player, Session session) {
        if (plugin.hasStarted || plugin.getGame() != session.game) {
            player.sendMessage("The game configuration changed; open the menu again.");
            return;
        }
        session.inventory = Bukkit.createInventory(session, 54, Component.text("Game configuration"));
        GameType mode = GameType.fromKey(session.settings.getString("gamemode"));
        session.inventory.setItem(0, ResultsMenu.item(Material.COMPASS, "Mode: " + mode.getKey(), List.of("Click to change mode.")));
        session.inventory.setItem(1, ResultsMenu.item(Material.PLAYER_HEAD, "Teams: " +
                (session.settings.getInt("standard_team_size") > 0 ? "enabled" : "disabled"), List.of("Click to toggle.")));
        session.inventory.setItem(2, ResultsMenu.item(Material.CHEST, "Formation: " + session.strategy, List.of("Click to change.")));
        session.inventory.setItem(3, ResultsMenu.item(Material.PAPER, "Size or count: " + session.sizeOrCount,
                List.of("Left click: increase, right click: decrease.")));
        session.inventory.setItem(4, ResultsMenu.item(Material.ENDER_PEARL, "Policy: " + session.policy, List.of("Click to change.")));
        session.paths.clear();
        session.paths.addAll(COMMON_PATHS);
        for (String path : mode.configurablePaths()) {
            String selection = session.settings.getString("bingo.selection", "random");
            if (mode == GameType.BINGO && (path.equals("bingo.card") && !selection.equalsIgnoreCase("fixed")
                    || (path.equals("bingo.pool") || path.equals("bingo.card_size")) && selection.equalsIgnoreCase("fixed"))) {
                continue;
            }
            session.paths.add(path);
        }
        for (int i = 0; i < session.paths.size(); i++) {
            String path = session.paths.get(i);
            Object value = session.settings.get(path);
            session.inventory.setItem(9 + i, ResultsMenu.item(Material.WRITABLE_BOOK, path,
                    List.of("Current: " + (value == null ? "default" : value), "Click to edit in chat.")));
        }
        session.inventory.setItem(49, ResultsMenu.item(Material.EMERALD, "Apply settings", List.of("Saves settings and updates the game.")));
        session.inventory.setItem(53, ResultsMenu.item(Material.BARRIER, "Discard", List.of()));
        player.openInventory(session.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Session session)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (plugin.hasStarted || plugin.getGame() != session.game) {
            plugin.getServer().getScheduler().runTask(plugin, player::closeInventory);
            player.sendMessage("The game configuration changed; open the menu again.");
            return;
        }
        int slot = event.getRawSlot();
        if (slot == 0) {
            GameType[] modes = GameType.values();
            int next = (GameType.fromKey(session.settings.getString("gamemode")).ordinal() + 1) % modes.length;
            session.settings.set("gamemode", modes[next].getKey());
        } else if (slot == 1) {
            session.settings.set("standard_team_size", session.settings.getInt("standard_team_size") > 0 ? 0 : session.sizeOrCount);
        } else if (slot == 2) {
            FormationStrategy[] values = FormationStrategy.values();
            session.strategy = values[(session.strategy.ordinal() + 1) % values.length];
        } else if (slot == 3) {
            session.sizeOrCount = Math.max(1, Math.min(64, session.sizeOrCount + (event.isRightClick() ? -1 : 1)));
        } else if (slot == 4) {
            RafflePolicy[] values = RafflePolicy.values();
            session.policy = values[(session.policy.ordinal() + 1) % values.length];
        } else if (slot >= 9 && slot < 9 + session.paths.size()) {
            edit(player, session, session.paths.get(slot - 9));
            return;
        } else if (slot == 49) {
            String error = validate(session);
            if (error != null) {
                player.sendMessage(error);
                return;
            }
            if (session.settings.getInt("standard_team_size") > 0) {
                session.settings.set("standard_team_size", session.sizeOrCount);
            }
            session.settings.set("team_formation", session.strategy.name());
            session.settings.set("team_policy", session.policy.name());
            session.settings.set("team_size_or_count", session.sizeOrCount);
            try {
                if (plugin.applyGameConfiguration(session.game, session.settings, session.strategy, session.policy, session.sizeOrCount)) {
                    player.sendMessage("Game configuration saved.");
                } else {
                    player.sendMessage("The game has started or its configuration changed; settings were not applied.");
                }
            } catch (RuntimeException ex) {
                plugin.getLogger().log(Level.SEVERE, "Unable to apply game configuration", ex);
                player.sendMessage("Could not apply the game configuration; check the server log.");
            }
            plugin.getServer().getScheduler().runTask(plugin, player::closeInventory);
            return;
        } else if (slot == 53) {
            plugin.getServer().getScheduler().runTask(plugin, player::closeInventory);
            return;
        } else {
            return;
        }
        plugin.getServer().getScheduler().runTask(plugin, () -> show(player, session));
    }

    private void edit(Player player, Session session, String path) {
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            player.closeInventory();
            new ConversationFactory(plugin).withFirstPrompt(new StringPrompt() {
                @Override
                public String getPromptText(ConversationContext context) {
                    return "Enter " + path + " (comma-separated for lists, 'default' to clear, or 'cancel'):";
                }

                @Override
                public Prompt acceptInput(ConversationContext context, String input) {
                    plugin.getServer().getScheduler().runTask(plugin, () -> {
                        try {
                            session.settings.set(path, parse(path, input));
                        } catch (IllegalArgumentException ex) {
                            player.sendMessage(ex.getMessage());
                        }
                        show(player, session);
                    });
                    return END_OF_CONVERSATION;
                }
            }).withEscapeSequence("cancel").withTimeout(120).withLocalEcho(false).buildConversation(player).begin();
        });
    }

    private Object parse(String path, String input) {
        String value = input.trim().toLowerCase(Locale.ROOT);
        switch (path) {
            case "prevent_movement_at_start", "boss_hunt.ordered", "height_race.whole_team" -> {
                if (!value.equals("true") && !value.equals("false")) throw new IllegalArgumentException("Enter true or false.");
                return Boolean.parseBoolean(value);
            }
            case "bingo.selection" -> {
                if (!List.of("random", "fixed").contains(value)) throw new IllegalArgumentException("Enter random or fixed.");
                return value;
            }
            case "height_race.direction" -> {
                if (!List.of("top", "bottom").contains(value)) throw new IllegalArgumentException("Enter top or bottom.");
                return value;
            }
            case "height_race.target_y", "bingo.card_size", "bingo.required" -> {
                if (path.equals("height_race.target_y") && value.equals("default")) return null;
                try {
                    int number = Integer.parseInt(value);
                    if (path.startsWith("bingo.") && (number < 1 || number > 1000)
                            || path.equals("height_race.target_y") && (number < -2048 || number > 2048)) {
                        throw new IllegalArgumentException("Number is out of range.");
                    }
                    return number;
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Enter a whole number.");
                }
            }
            case "catchup_cooldown" -> {
                try {
                    double number = Double.parseDouble(value);
                    if (!Double.isFinite(number) || number < 0) throw new IllegalArgumentException("Enter a non-negative number.");
                    return number;
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Enter a non-negative number.");
                }
            }
            case "bingo.pool", "bingo.card", "boss_hunt.bosses", "modifiers" -> {
                List<String> values = value.equals("default") || value.isEmpty() ? List.of()
                        : Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isEmpty()).distinct().toList();
                if (path.equals("boss_hunt.bosses") && (values.isEmpty()
                        || values.stream().anyMatch(boss -> BossHuntSettings.Boss.fromName(boss) == null))) {
                    throw new IllegalArgumentException("Enter bosses: ender_dragon, wither, elder_guardian, warden.");
                }
                if (path.equals("modifiers") && values.stream().anyMatch(modifier -> !modifier.equals("elytra"))) {
                    throw new IllegalArgumentException("Supported modifier: elytra.");
                }
                if (path.startsWith("bingo.")) {
                    for (String key : values) {
                        NamespacedKey namespacedKey = NamespacedKey.fromString(key);
                        if (namespacedKey == null || Bukkit.getAdvancement(namespacedKey) == null) {
                            throw new IllegalArgumentException("Unknown advancement: " + key);
                        }
                    }
                }
                return values;
            }
            default -> throw new IllegalArgumentException("This setting cannot be edited.");
        }
    }

    private String validate(Session session) {
        if (session.settings.getInt("standard_team_size") > 0 && session.strategy != FormationStrategy.LOOSE) {
            int runners = session.game.getRunners().size();
            long count = session.strategy == FormationStrategy.COUNT ? Math.min(runners, session.sizeOrCount)
                    : (runners + (long) session.sizeOrCount - 1) / session.sizeOrCount;
            if (count > ChatColorList.numColors()) return "There are too many teams for the available team colors.";
        }
        if (GameType.fromKey(session.settings.getString("gamemode")) == GameType.BINGO) {
            boolean fixed = session.settings.getString("bingo.selection", "random").equalsIgnoreCase("fixed");
            List<String> entries = session.settings.getStringList(fixed ? "bingo.card" : "bingo.pool");
            if (fixed && entries.isEmpty()) return "A fixed bingo card must contain at least one advancement.";
            int available = entries.isEmpty() ? BingoSettings.DEFAULT_POOL.size() : entries.size();
            int size = fixed ? available : session.settings.getInt("bingo.card_size", 5);
            if (size < 1 || size > available) return "Bingo card size exceeds the available advancement pool.";
            int required = session.settings.getInt("bingo.required", size);
            if (required < 1 || required > size) return "Bingo required must be between 1 and the card size.";
        }
        return null;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Session) event.setCancelled(true);
    }
}

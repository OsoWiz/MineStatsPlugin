package dev.osowiz.speedrunstats.menus;

import dev.osowiz.speedrunstats.SpeedrunStats;
import dev.osowiz.speedrunstats.enums.Statistic;
import dev.osowiz.speedrunstats.games.Game;
import dev.osowiz.speedrunstats.util.Helpers;
import dev.osowiz.speedrunstats.util.SpeedRunner;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ResultsMenu implements Listener {
    private static final int PAGE_SIZE = 45;
    private final SpeedrunStats plugin;
    private List<Entry> entries = List.of();

    private record Entry(Material icon, String title, List<String> details) {}

    private static class Page implements InventoryHolder {
        private final int page;
        private Inventory inventory;

        private Page(int page) {
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    public ResultsMenu(SpeedrunStats plugin) {
        this.plugin = plugin;
    }

    public void capture(Game game, Map<Statistic, SpeedRunner> leaders) {
        List<Entry> snapshot = new ArrayList<>();
        for (SpeedRunner runner : game.getRunners()) {
            snapshot.add(new Entry(Material.PLAYER_HEAD, runner.getName(), List.of(
                    "Team: " + (runner.teamID < 0 ? "solo" : runner.teamID),
                    "Time: " + (Double.isFinite(runner.time) ? Helpers.timeToString(runner.time) : "unfinished"),
                    "Objectives: " + game.getProgress(runner),
                    "Points: " + runner.stats.getPoints(),
                    "Final score: " + game.calculateFinalScore(runner, game.getAverageRank()),
                    "Kills: " + runner.stats.getKills() + "  Deaths: " + runner.stats.getDeaths())));
        }
        leaders.forEach((stat, runner) -> snapshot.add(new Entry(Material.PAPER,
                stat.getName().replace('_', ' '),
                List.of("Leader: " + runner.getName(),
                        "Value: " + stat.getFormattedValue(runner.spigotPlayer),
                        "Based on the player's Minecraft statistics."))));
        entries = List.copyOf(snapshot);
    }

    public void open(Player player) {
        if (entries.isEmpty()) {
            player.sendMessage("No game results are available yet.");
            return;
        }
        openPage(player, 0);
    }

    private void openPage(Player player, int pageNumber) {
        Page page = new Page(pageNumber);
        page.inventory = Bukkit.createInventory(page, 54, Component.text("Game results - " + (pageNumber + 1)));
        int start = pageNumber * PAGE_SIZE;
        for (int i = start; i < Math.min(start + PAGE_SIZE, entries.size()); i++) {
            Entry entry = entries.get(i);
            page.inventory.setItem(i - start, item(entry.icon(), entry.title(), entry.details()));
        }
        if (pageNumber > 0) page.inventory.setItem(45, item(Material.ARROW, "Previous page", List.of()));
        if (start + PAGE_SIZE < entries.size()) page.inventory.setItem(53, item(Material.ARROW, "Next page", List.of()));
        player.openInventory(page.inventory);
    }

    static ItemStack item(Material material, String title, List<String> details) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(title));
        meta.lore(details.stream().map(Component::text).toList());
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getView().getTopInventory().getHolder() instanceof Page page)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;
        int slot = event.getRawSlot();
        if (slot == 45 && page.page > 0) {
            plugin.getServer().getScheduler().runTask(plugin, () -> openPage(player, page.page - 1));
        } else if (slot == 53 && (page.page + 1) * PAGE_SIZE < entries.size()) {
            plugin.getServer().getScheduler().runTask(plugin, () -> openPage(player, page.page + 1));
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof Page) event.setCancelled(true);
    }
}

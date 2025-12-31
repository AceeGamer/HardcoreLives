package me.hardcorelives;

import org.bukkit.*;
import org.bukkit.ban.BanList;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.*;

import java.util.Date;

public class HardcoreLives extends JavaPlugin implements Listener {

    private Scoreboard scoreboard;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("HardcoreLives enabled!");
    }

    private int getLives(Player player) {
        return getConfig().getInt("lives." + player.getUniqueId(), 3);
    }

    private void setLives(Player player, int lives) {
        getConfig().set("lives." + player.getUniqueId(), lives);
        saveConfig();
        updateNametag(player, lives);
    }

    private void updateNametag(Player player, int lives) {
        String teamName = "lives_" + player.getUniqueId().toString().substring(0, 12);

        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }

        team.setPrefix(ChatColor.RED + "♥ " + lives + " ");
        team.addEntry(player.getName());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        int lives = getLives(player);
        updateNametag(player, lives);
        player.sendMessage(ChatColor.GOLD + "You have " + lives + " lives remaining.");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        int livesLeft = getLives(player) - 1;
        setLives(player, livesLeft);

        if (livesLeft <= 0) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                String reason = ChatColor.DARK_RED +
                        "You lost all your lives in the Hardcore SMP!";

                Bukkit.broadcastMessage(ChatColor.RED +
                        "☠ " + player.getName() + " has lost all lives and is BANNED!");

                Bukkit.getBanList(BanList.Type.NAME)
                        .addBan(player.getName(), reason, (Date) null, "HardcoreLives");

                player.kickPlayer(reason);
            }, 1L);
        } else {
            player.sendMessage(ChatColor.RED +
                    "You lost a life! Lives remaining: " + livesLeft);
        }
    }
}

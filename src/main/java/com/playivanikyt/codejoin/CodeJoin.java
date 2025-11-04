package com.playivanikyt.codejoin;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CodeJoin extends JavaPlugin implements Listener {

    private String firstTitle, firstSubtitle, returnTitle, returnSubtitle;
    private boolean soundEnabled;
    private Sound sound;
    private float volume, pitch;
    private int fadein, stay, fadeout;

    // Храним в памяти: кто отключил сообщения
    private final Set<UUID> disabledPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();
        getServer().getPluginManager().registerEvents(this, this);
        this.getCommand("join").setExecutor(this);
        this.getCommand("join").setTabCompleter(new TabCompleteCommand());

        Bukkit.getConsoleSender().sendMessage("§6» §fПлагин §6CodeJoin §fвключился§f!");
        Bukkit.getConsoleSender().sendMessage("§6» §fВерсия: §6v1.0§f");
    }

    @Override
    public void onDisable() {
        Bukkit.getConsoleSender().sendMessage("§6» §fПлагин §6CodeJoin §fвыключился§f!");
        Bukkit.getConsoleSender().sendMessage("§6» §fВерсия: §6v1.0§f");
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        if (disabledPlayers.contains(uuid)) {
            return;
        }

        boolean isFirstJoin = !player.hasPlayedBefore();

        String title = isFirstJoin ? firstTitle : returnTitle;
        String subtitle = isFirstJoin ? firstSubtitle : returnSubtitle;

        player.sendTitle(
                translateColors(title),
                translateColors(subtitle),
                fadein, stay, fadeout
        );

        if (soundEnabled) {
            player.playSound(player.getLocation(), sound, volume, pitch);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(translateColors(getConfig().getString("messages.console", "§x§f§f§e§2§5§9CodeJoin §f- Только игроки могут использовать эту команду!")));
            return true;
        }
        Player player = (Player) sender;

        if (!player.hasPermission("codejoin.message")) {
            player.sendMessage(translateColors(getConfig().getString("messages.no-permission", "§x§f§f§e§2§5§9&l▶ У вас нет прав для использования этой команды")));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(translateColors(getConfig().getString("messages.usage", "§x§f§f§e§2§5§9&l▶ §fИспользование: §f§n/join§f <§a§non§f|§c§noff§f>")));
            return true;
        }

        String arg = args[0].toLowerCase();
        UUID uuid = player.getUniqueId();

        if (arg.equals("on")) {
            disabledPlayers.remove(uuid);
            player.sendMessage(translateColors(getConfig().getString("messages.command-on", "§x§f§f§e§2§5§9&l▶ §fПриветственные сообщения: §aвключено§f.")));
        } else if (arg.equals("off")) {
            disabledPlayers.add(uuid);
            player.sendMessage(translateColors(getConfig().getString("messages.command-off", "§x§f§f§e§2§5§9&l▶ §fПриветственные сообщения: §cотключено§f.")));
        } else {
            player.sendMessage(translateColors(getConfig().getString("messages.usage", "§x§f§f§e§2§5§9&l▶ §fИспользование: §f§n/join§f <§a§non§f|§c§noff§f>")));
        }

        return true;
    }

    private void loadConfigValues() {
        FileConfiguration config = getConfig();

        this.firstTitle = config.getString("first-join.title", "&x&F&C&D&0&5&CCodeWorld");
        this.firstSubtitle = config.getString("first-join.subtitle", "&fДобро пожаловать!");

        this.returnTitle = config.getString("return-join.title", "&aС возвращением!");
        this.returnSubtitle = config.getString("return-join.subtitle", "&fРады видеть снова!");

        this.soundEnabled = config.getBoolean("sound.enabled", true);
        if (soundEnabled) {
            try {
                this.sound = Sound.valueOf(config.getString("sound.type", "ENTITY_PLAYER_LEVELUP"));
            } catch (IllegalArgumentException e) {
                getLogger().warning("Неверный звук, используется ENTITY_PLAYER_LEVELUP");
                this.sound = Sound.ENTITY_PLAYER_LEVELUP;
            }
            this.volume = (float) config.getDouble("sound.volume", 0.5);
            this.pitch = (float) config.getDouble("sound.pitch", 1.0);
        }

        this.fadein = config.getInt("animation.fadein", 10);
        this.stay = config.getInt("animation.stay", 70);
        this.fadeout = config.getInt("animation.fadeout", 20);
    }

    private String translateColors(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }
}

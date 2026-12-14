package com.zenologia.joinrestrictor;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public class JoinRestrictor extends JavaPlugin implements Listener, TabExecutor {

    private record Settings(String kickMessage, boolean logDeniedJoins, String requiredPermission) {}

    private final Set<PlayerLoginEvent> loggedDenials = Collections.newSetFromMap(new WeakHashMap<>());
    private Settings settings;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!loadConfigValues()) {
            getLogger().severe("Joins are blocked. Fix config.yml and run joinrestrictor reload from the console.");
        }
        Bukkit.getPluginManager().registerEvents(this, this);
        this.getCommand("joinrestrictor").setExecutor(this);
        this.getCommand("joinrestrictor").setTabCompleter(this);
        getLogger().info("JoinRestrictor enabled.");
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent event) {
        if (event.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            return;
        }
        if (settings == null) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, ChatColor.RED + "Joins are temporarily disabled.");
            return;
        }
        if (!event.getPlayer().hasPermission(settings.requiredPermission())) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, settings.kickMessage());
            if (settings.logDeniedJoins() && loggedDenials.add(event)) {
                getLogger().info("Blocked join attempt by " + event.getPlayer().getName() + " [" + event.getAddress().getHostAddress() + "]");
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("joinrestrictor.reload")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to run this command.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            if (loadConfigValues()) {
                sender.sendMessage(ChatColor.GREEN + "JoinRestrictor config reloaded.");
            } else {
                String status = settings == null ? "Joins remain blocked." : "Keeping the previous settings.";
                sender.sendMessage(ChatColor.RED + "Could not reload config.yml. " + status + " Check the console.");
            }
            return true;
        }

        sender.sendMessage(ChatColor.YELLOW + "Usage: /joinrestrictor reload");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase())) {
            return Collections.singletonList("reload");
        }
        return Collections.emptyList();
    }

    private boolean loadConfigValues() {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(new File(getDataFolder(), "config.yml"));
        } catch (IOException | InvalidConfigurationException ex) {
            getLogger().severe("Could not read config.yml: " + ex.getMessage());
            return false;
        }

        if (!(config.get("required-permission") instanceof String permission) || permission.isBlank()) {
            getLogger().severe("Set required-permission to a non-empty permission node in config.yml.");
            return false;
        }

        String logging = String.valueOf(config.get("log-denied-joins", true)).strip();
        if (!logging.equalsIgnoreCase("true") && !logging.equalsIgnoreCase("false")) {
            getLogger().severe("Set log-denied-joins to true or false in config.yml.");
            return false;
        }

        String message = config.getString("kick-message", "&cYou do not have permission to join this server.");
        settings = new Settings(ChatColor.translateAlternateColorCodes('&', message),
                Boolean.parseBoolean(logging), permission.strip());
        return true;
    }
}

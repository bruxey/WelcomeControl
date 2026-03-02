package org.example.welcomecontrol;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class WelcomeControl extends JavaPlugin implements Listener, TabCompleter {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);

        PluginCommand cmd = getCommand("welcome");
        if (cmd != null) cmd.setTabCompleter(this);

        getLogger().info("WelcomeControl enabled!");
    }

    private String color(String s) {
        if (s == null) return "";
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    private String joinArgs(String[] args, int start) {
        if (args.length <= start) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < args.length; i++) {
            if (i > start) sb.append(" ");
            sb.append(args[i]);
        }
        return sb.toString();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        e.joinMessage(null);
        if (!getConfig().getBoolean("enabled", true)) return;

        Player p = e.getPlayer();
        boolean first = !p.hasPlayedBefore();

        String msg = first
                ? getConfig().getString("messages.firstjoin", "")
                : getConfig().getString("messages.join", "");

        if (msg == null || msg.isEmpty()) return;

        msg = msg.replace("%player%", p.getName());
        Bukkit.broadcastMessage(color(msg));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        e.quitMessage(null);
        if (!getConfig().getBoolean("enabled", true)) return;

        Player p = e.getPlayer();
        String msg = getConfig().getString("messages.quit", "");
        if (msg == null || msg.isEmpty()) return;

        msg = msg.replace("%player%", p.getName());
        Bukkit.broadcastMessage(color(msg.replace("%player%", p.getName())));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {

        if (!cmd.getName().equalsIgnoreCase("welcome")) return false;

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(color("&e/welcome help &7- Hilfe"));
            sender.sendMessage(color("&e/welcome toggle &7- an/aus"));
            sender.sendMessage(color("&e/welcome setjoin <text> &7- Join Text setzen"));
            sender.sendMessage(color("&e/welcome setquit <text> &7- Quit Text setzen"));
            sender.sendMessage(color("&e/welcome setfirst <text> &7- FirstJoin Text setzen"));
            sender.sendMessage(color("&e/welcome reload &7- Config neu laden"));
            sender.sendMessage(color("&e/welcome test &7- Test Nachricht"));
            return true;
        }

        if (!sender.hasPermission("welcome.admin")) {
            sender.sendMessage(color("&cKeine Rechte. (welcome.admin)"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "toggle" -> {
                boolean enabled = getConfig().getBoolean("enabled", true);
                getConfig().set("enabled", !enabled);
                saveConfig();
                sender.sendMessage(color("&aWelcomeControl ist jetzt: " + (!enabled ? "&2AN" : "&cAUS")));
                return true;
            }
            case "reload" -> {
                reloadConfig();
                sender.sendMessage(color("&aConfig neu geladen!"));
                return true;
            }
            case "test" -> {
                if (sender instanceof Player p) {
                    String join = getConfig().getString("messages.join", "");
                    String first = getConfig().getString("messages.firstjoin", "");
                    String quit = getConfig().getString("messages.quit", "");

                    sender.sendMessage(color("&7[Test] join: &f" + join.replace("%player%", p.getName())));
                    sender.sendMessage(color("&7[Test] first: &f" + first.replace("%player%", p.getName())));
                    sender.sendMessage(color("&7[Test] quit: &f" + quit.replace("%player%", p.getName())));
                } else sender.sendMessage("Nur ingame testbar.");
                return true;
            }
            case "setjoin" -> {
                String text = joinArgs(args, 1);
                getConfig().set("messages.join", text);
                saveConfig();
                sender.sendMessage(color("&aJoin-Message gespeichert!"));
                return true;
            }
            case "setquit" -> {
                String text = joinArgs(args, 1);
                getConfig().set("messages.quit", text);
                saveConfig();
                sender.sendMessage(color("&aQuit-Message gespeichert!"));
                return true;
            }
            case "setfirst" -> {
                String text = joinArgs(args, 1);
                getConfig().set("messages.firstjoin", text);
                saveConfig();
                sender.sendMessage(color("&aFirstJoin-Message gespeichert!"));
                return true;
            }
            default -> {
                sender.sendMessage(color("&cUnbekannter Befehl. &e/welcome help"));
                return true;
            }
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!command.getName().equalsIgnoreCase("welcome")) return List.of();

        boolean admin = sender.hasPermission("welcome.admin");

        if (args.length == 1) {
            List<String> list = new ArrayList<>();
            list.add("help");
            list.add("test");

            if (admin) {
                list.add("toggle");
                list.add("reload");
                list.add("setjoin");
                list.add("setquit");
                list.add("setfirst");
            }
            return filter(list, args[0]);
        }

        if (args.length == 2 && admin) {
            if (args[0].equalsIgnoreCase("setjoin")) {
                return List.of("&a+ &7%player% &fist beigetreten!");
            }
            if (args[0].equalsIgnoreCase("setquit")) {
                return List.of("&c- &7%player% &fhat den Server verlassen!");
            }
            if (args[0].equalsIgnoreCase("setfirst")) {
                return List.of("&6★ &eWillkommen %player%! &7Erstes Mal auf dem Server!");
            }
        }

        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        String in = input == null ? "" : input.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String s : options) {
            if (s.toLowerCase().startsWith(in)) out.add(s);
        }
        return out;
    }
}
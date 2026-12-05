package pl.kity;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class KitCommand implements CommandExecutor, TabCompleter {

    private static final Pattern NAME = Pattern.compile("[a-z0-9_]{1,16}");
    private static final String[] SUBS = {"nowy", "usun", "edytuj", "lista", "reload"};

    private final KityPlugin plugin;

    public KitCommand(KityPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] a) {
        if (cmd.getName().equalsIgnoreCase("kit")) {
            return kit(s, a);
        }
        return akity(s, a);
    }

    private boolean kit(CommandSender s, String[] a) {
        if (!(s instanceof Player)) {
            s.sendMessage("Ta komenda jest tylko dla graczy.");
            return true;
        }
        Player p = (Player) s;
        if (a.length == 0) {
            plugin.gui().openMenu(p, false);
            return true;
        }
        Kit kit = plugin.kits().get(a[0]);
        if (kit == null) {
            p.sendMessage(plugin.msg("&cTaki kit nie istnieje."));
            return true;
        }
        plugin.kits().claim(p, kit);
        return true;
    }

    private boolean akity(CommandSender s, String[] a) {
        if (!s.hasPermission("kit.admin")) {
            s.sendMessage(plugin.msg("&cBrak uprawnień."));
            return true;
        }
        if (a.length == 0) {
            if (s instanceof Player) {
                plugin.gui().openMenu((Player) s, true);
            } else {
                s.sendMessage(plugin.msg("Użycie: /akity <nowy|usun|edytuj|lista|reload>"));
            }
            return true;
        }

        String sub = a[0].toLowerCase(Locale.ROOT);

        if (sub.equals("nowy")) {
            if (a.length < 2) {
                s.sendMessage(plugin.msg("Użycie: &e/akity nowy <nazwa>"));
                return true;
            }
            String name = a[1].toLowerCase(Locale.ROOT);
            if (!NAME.matcher(name).matches()) {
                s.sendMessage(plugin.msg("&cNazwa: małe litery, cyfry i _, maksymalnie 16 znaków."));
                return true;
            }
            if (plugin.kits().get(name) != null) {
                s.sendMessage(plugin.msg("&cKit o takiej nazwie już istnieje."));
                return true;
            }
            if (plugin.kits().all().size() >= GuiManager.MAX_KITS) {
                s.sendMessage(plugin.msg("&cOsiągnięto limit " + GuiManager.MAX_KITS + " kitów."));
                return true;
            }
            Kit kit = plugin.kits().create(name);
            s.sendMessage(plugin.msg("&aUtworzono kit &e" + name + "&a. Permisja: &f" + kit.permission()));
            if (s instanceof Player) {
                plugin.gui().openEditor((Player) s, kit);
            }
            return true;
        }

        if (sub.equals("usun")) {
            if (a.length < 2) {
                s.sendMessage(plugin.msg("Użycie: &e/akity usun <nazwa>"));
                return true;
            }
            Kit kit = plugin.kits().get(a[1]);
            if (kit == null) {
                s.sendMessage(plugin.msg("&cTaki kit nie istnieje."));
                return true;
            }
            plugin.kits().remove(kit.getName());
            s.sendMessage(plugin.msg("&aUsunięto kit &e" + kit.getName() + "&a."));
            return true;
        }

        if (sub.equals("edytuj")) {
            if (!(s instanceof Player)) {
                s.sendMessage("Ta komenda jest tylko dla graczy.");
                return true;
            }
            if (a.length < 2) {
                s.sendMessage(plugin.msg("Użycie: &e/akity edytuj <nazwa>"));
                return true;
            }
            Kit kit = plugin.kits().get(a[1]);
            if (kit == null) {
                s.sendMessage(plugin.msg("&cTaki kit nie istnieje."));
                return true;
            }
            plugin.gui().openEditor((Player) s, kit);
            return true;
        }

        if (sub.equals("lista")) {
            List<String> names = new ArrayList<>();
            for (Kit k : plugin.kits().all()) {
                names.add(k.getName());
            }
            s.sendMessage(plugin.msg("Kity (" + names.size() + "): &f" + String.join("&7, &f", names)));
            return true;
        }

        if (sub.equals("reload")) {
            plugin.reloadAll();
            s.sendMessage(plugin.msg("&aPrzeładowano konfigurację i kity."));
            return true;
        }

        s.sendMessage(plugin.msg("Użycie: &e/akity &7| &e/akity nowy|usun|edytuj <nazwa> &7| &e/akity lista|reload"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command cmd, String label, String[] a) {
        List<String> out = new ArrayList<>();
        if (cmd.getName().equalsIgnoreCase("kit")) {
            if (a.length == 1) {
                for (Kit k : plugin.kits().all()) {
                    if (s.hasPermission(k.permission()) && k.getName().startsWith(a[0].toLowerCase(Locale.ROOT))) {
                        out.add(k.getName());
                    }
                }
            }
            return out;
        }
        if (!s.hasPermission("kit.admin")) {
            return out;
        }
        if (a.length == 1) {
            for (String sub : SUBS) {
                if (sub.startsWith(a[0].toLowerCase(Locale.ROOT))) {
                    out.add(sub);
                }
            }
        } else if (a.length == 2 && (a[0].equalsIgnoreCase("usun") || a[0].equalsIgnoreCase("edytuj"))) {
            for (Kit k : plugin.kits().all()) {
                if (k.getName().startsWith(a[1].toLowerCase(Locale.ROOT))) {
                    out.add(k.getName());
                }
            }
        }
        return out;
    }
}

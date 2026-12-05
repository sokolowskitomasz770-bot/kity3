package pl.kity;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.plugin.java.JavaPlugin;

public class KityPlugin extends JavaPlugin {

    private KitManager kits;
    private GuiManager gui;
    private String prefix;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        prefix = getConfig().getString("prefix", "&8[&6Kity&8] &7");
        kits = new KitManager(this);
        gui = new GuiManager(this);

        KitCommand cmd = new KitCommand(this);
        for (String name : new String[]{"kit", "akity"}) {
            PluginCommand pc = getCommand(name);
            if (pc != null) {
                pc.setExecutor(cmd);
                pc.setTabCompleter(cmd);
            }
        }
        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getLogger().info("Załadowano kitów: " + kits.all().size());
    }

    @Override
    public void onDisable() {
        // zamykamy otwarte edytory, żeby ich zawartość się zapisała
        for (Player p : Bukkit.getOnlinePlayers()) {
            InventoryHolder h = p.getOpenInventory().getTopInventory().getHolder();
            if (h instanceof KitEditorHolder || h instanceof KitMenuHolder) {
                p.closeInventory();
            }
        }
        if (kits != null) {
            kits.saveKits();
            kits.saveCooldowns();
        }
    }

    public void reloadAll() {
        reloadConfig();
        prefix = getConfig().getString("prefix", "&8[&6Kity&8] &7");
        kits.load();
    }

    public String msg(String text) {
        return Util.color(prefix + text);
    }

    public KitManager kits() {
        return kits;
    }

    public GuiManager gui() {
        return gui;
    }
}

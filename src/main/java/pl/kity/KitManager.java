package pl.kity;

import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KitManager {

    private final KityPlugin plugin;
    private final Map<String, Kit> kits = new LinkedHashMap<>();
    private final Map<UUID, Map<String, Long>> lastUse = new HashMap<>();
    private File kitsFile;
    private File cdFile;

    public KitManager(KityPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        kits.clear();
        lastUse.clear();
        plugin.getDataFolder().mkdirs();
        kitsFile = new File(plugin.getDataFolder(), "kits.yml");
        cdFile = new File(plugin.getDataFolder(), "cooldowns.yml");

        if (kitsFile.exists()) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(kitsFile);
            ConfigurationSection sec = cfg.getConfigurationSection("kits");
            if (sec != null) {
                for (String key : sec.getKeys(false)) {
                    Kit kit = new Kit(key);
                    kit.setCooldown(sec.getLong(key + ".cooldown", 0));
                    ItemStack icon = sec.getItemStack(key + ".icon");
                    if (icon != null) {
                        kit.setIcon(icon);
                    }
                    List<ItemStack> items = new ArrayList<>();
                    List<?> raw = sec.getList(key + ".items");
                    if (raw != null) {
                        for (Object o : raw) {
                            if (o instanceof ItemStack) {
                                items.add((ItemStack) o);
                            }
                        }
                    }
                    kit.setItems(items);
                    kits.put(key, kit);
                }
            }
        }

        if (cdFile.exists()) {
            YamlConfiguration cfg = YamlConfiguration.loadConfiguration(cdFile);
            ConfigurationSection players = cfg.getConfigurationSection("players");
            if (players != null) {
                for (String uuidStr : players.getKeys(false)) {
                    UUID uuid;
                    try {
                        uuid = UUID.fromString(uuidStr);
                    } catch (IllegalArgumentException ex) {
                        continue;
                    }
                    ConfigurationSection ps = players.getConfigurationSection(uuidStr);
                    if (ps == null) {
                        continue;
                    }
                    Map<String, Long> map = new HashMap<>();
                    for (String kitName : ps.getKeys(false)) {
                        map.put(kitName, ps.getLong(kitName));
                    }
                    lastUse.put(uuid, map);
                }
            }
        }
    }

    public void saveKits() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Kit k : kits.values()) {
            String p = "kits." + k.getName();
            cfg.set(p + ".cooldown", k.getCooldown());
            cfg.set(p + ".icon", k.getIcon());
            cfg.set(p + ".items", k.getItems());
        }
        try {
            cfg.save(kitsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Nie udało się zapisać kits.yml: " + e.getMessage());
        }
    }

    public void saveCooldowns() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, Map<String, Long>> e : lastUse.entrySet()) {
            for (Map.Entry<String, Long> k : e.getValue().entrySet()) {
                cfg.set("players." + e.getKey() + "." + k.getKey(), k.getValue());
            }
        }
        try {
            cfg.save(cdFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Nie udało się zapisać cooldowns.yml: " + e.getMessage());
        }
    }

    public Collection<Kit> all() {
        return Collections.unmodifiableCollection(kits.values());
    }

    public Kit get(String name) {
        return kits.get(name.toLowerCase());
    }

    public Kit create(String name) {
        Kit kit = new Kit(name);
        kits.put(name, kit);
        saveKits();
        return kit;
    }

    public void remove(String name) {
        kits.remove(name);
        for (Map<String, Long> m : lastUse.values()) {
            m.remove(name);
        }
        saveKits();
        saveCooldowns();
    }

    /** Pozostały cooldown w sekundach (0 = można odebrać). */
    public long remaining(Player p, Kit kit) {
        if (kit.getCooldown() <= 0 || p.hasPermission("kit.bypass")) {
            return 0;
        }
        Map<String, Long> m = lastUse.get(p.getUniqueId());
        if (m == null) {
            return 0;
        }
        Long last = m.get(kit.getName());
        if (last == null) {
            return 0;
        }
        long left = kit.getCooldown() - (System.currentTimeMillis() - last) / 1000L;
        return Math.max(0, left);
    }

    /** Próbuje wydać kit graczowi. Zwraca true, jeśli odebrano. */
    public boolean claim(Player p, Kit kit) {
        if (!p.hasPermission(kit.permission())) {
            p.sendMessage(plugin.msg("&cNie masz dostępu do kitu &e" + kit.getName() + "&c."));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return false;
        }
        long left = remaining(p, kit);
        if (left > 0) {
            p.sendMessage(plugin.msg("&cKit &e" + kit.getName() + " &cbędzie dostępny za &e" + Util.time(left) + "&c."));
            p.playSound(p.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return false;
        }
        if (kit.getItems().isEmpty()) {
            p.sendMessage(plugin.msg("&cTen kit jest pusty."));
            return false;
        }
        for (ItemStack it : kit.getItems()) {
            Map<Integer, ItemStack> rest = p.getInventory().addItem(it.clone());
            for (ItemStack r : rest.values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), r);
            }
        }
        lastUse.computeIfAbsent(p.getUniqueId(), k -> new HashMap<>())
                .put(kit.getName(), System.currentTimeMillis());
        saveCooldowns();
        p.sendMessage(plugin.msg("&aOdebrano kit &e" + kit.getName() + "&a!"));
        p.playSound(p.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        return true;
    }
}

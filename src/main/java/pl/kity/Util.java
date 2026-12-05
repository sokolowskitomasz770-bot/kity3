package pl.kity;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Util {

    private Util() {
    }

    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static List<String> color(List<String> list) {
        List<String> out = new ArrayList<>();
        for (String s : list) {
            out.add(color(s));
        }
        return out;
    }

    public static ItemStack item(Material mat, String name, String... lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.setDisplayName(color(name));
            if (lore.length > 0) {
                List<String> l = new ArrayList<>();
                for (String s : lore) {
                    l.add(color(s));
                }
                m.setLore(l);
            }
            m.addItemFlags(ItemFlag.values());
            it.setItemMeta(m);
        }
        return it;
    }

    /** Kopia przedmiotu z nową nazwą i opisem (do ikon w GUI). */
    public static ItemStack decorate(ItemStack base, String name, List<String> lore) {
        ItemStack it = base.clone();
        it.setAmount(1);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.setDisplayName(color(name));
            m.setLore(color(lore));
            m.addItemFlags(ItemFlag.values());
            it.setItemMeta(m);
        }
        return it;
    }

    public static String itemName(ItemStack it) {
        ItemMeta m = it.getItemMeta();
        if (m != null && m.hasDisplayName()) {
            return m.getDisplayName();
        }
        String n = it.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    public static String time(long s) {
        if (s <= 0) {
            return "brak";
        }
        long d = s / 86400;
        s %= 86400;
        long h = s / 3600;
        s %= 3600;
        long m = s / 60;
        long sec = s % 60;
        StringBuilder sb = new StringBuilder();
        if (d > 0) sb.append(d).append("d ");
        if (h > 0) sb.append(h).append("h ");
        if (m > 0) sb.append(m).append("min ");
        if (sec > 0) sb.append(sec).append("s");
        return sb.toString().trim();
    }
}

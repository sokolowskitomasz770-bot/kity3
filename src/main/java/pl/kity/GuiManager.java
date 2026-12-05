package pl.kity;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GuiManager {

    public static final int MAX_KITS = 28;

    private final KityPlugin plugin;

    public GuiManager(KityPlugin plugin) {
        this.plugin = plugin;
    }

    // ------------------------------------------------------------ MENU

    public void openMenu(Player p, boolean admin) {
        KitMenuHolder holder = new KitMenuHolder(admin);
        Inventory inv = Bukkit.createInventory(holder, 54,
                Util.color(admin ? "&8&lKity &7- &cAdmin" : "&8&lKity"));
        holder.setInventory(inv);
        fillMenu(p, holder);
        p.openInventory(inv);
        p.playSound(p.getLocation(), Sound.BLOCK_CHEST_OPEN, 1f, 1f);
    }

    public void fillMenu(Player p, KitMenuHolder holder) {
        Inventory inv = holder.getInventory();
        holder.getSlots().clear();

        ItemStack filler = Util.item(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, filler);
        }

        int n = 0;
        for (Kit kit : plugin.kits().all()) {
            if (n >= MAX_KITS) {
                break;
            }
            int slot = 10 + (n / 7) * 9 + (n % 7);
            inv.setItem(slot, kitIcon(p, kit, holder.isAdmin()));
            holder.getSlots().put(slot, kit.getName());
            n++;
        }
        if (n == 0) {
            inv.setItem(22, Util.item(Material.PAPER, "&7Brak kitów", "&8Nie ma jeszcze żadnych kitów"));
        }

        if (holder.isAdmin()) {
            inv.setItem(48, Util.item(Material.NETHER_STAR, "&a&lNowy kit",
                    "&7Użyj komendy:", "&e/akity nowy <nazwa>"));
            inv.setItem(50, Util.item(Material.BARRIER, "&c&lZamknij"));
        } else {
            inv.setItem(49, Util.item(Material.BARRIER, "&c&lZamknij"));
        }
    }

    private ItemStack kitIcon(Player p, Kit kit, boolean admin) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Zawartość:");
        List<ItemStack> items = kit.getItems();
        int shown = 0;
        for (ItemStack it : items) {
            if (shown >= 8) {
                break;
            }
            lore.add("&8▪ &f" + it.getAmount() + "x " + Util.itemName(it));
            shown++;
        }
        if (items.isEmpty()) {
            lore.add("&8▪ &7(pusty)");
        } else if (items.size() > 8) {
            lore.add("&8... i &f" + (items.size() - 8) + " &8więcej");
        }
        lore.add(" ");
        lore.add("&7Cooldown: &f" + Util.time(kit.getCooldown()));
        if (admin) {
            lore.add("&7Permisja: &f" + kit.permission());
            lore.add(" ");
            lore.add("&e» Kliknij, aby edytować");
        } else {
            lore.add(" ");
            if (!p.hasPermission(kit.permission())) {
                lore.add("&c✘ Nie masz dostępu do tego kitu");
            } else {
                long left = plugin.kits().remaining(p, kit);
                if (left > 0) {
                    lore.add("&e⌛ Dostępny za: &f" + Util.time(left));
                } else {
                    lore.add("&a✔ Kliknij, aby odebrać");
                }
            }
        }
        return Util.decorate(kit.getIcon(), "&e&l" + kit.getName().toUpperCase(), lore);
    }

    // ------------------------------------------------------------ EDYTOR

    public void openEditor(Player p, Kit kit) {
        KitEditorHolder holder = new KitEditorHolder(kit);
        Inventory inv = Bukkit.createInventory(holder, 54, Util.color("&8Edycja: &e" + kit.getName()));
        holder.setInventory(inv);

        int i = 0;
        for (ItemStack it : kit.getItems()) {
            if (i >= 45) {
                break;
            }
            inv.setItem(i++, it.clone());
        }

        inv.setItem(45, Util.item(Material.BLACK_STAINED_GLASS_PANE, " "));
        inv.setItem(46, Util.item(Material.TNT, "&c&lUsuń kit",
                "&7Kliknij dwa razy,", "&7aby usunąć ten kit"));
        inv.setItem(47, Util.item(Material.RED_WOOL, "&c&l-1 godz.", "&7Zmniejsza cooldown o 1 godzinę"));
        inv.setItem(48, Util.item(Material.ORANGE_WOOL, "&c&l-1 min.", "&7Zmniejsza cooldown o 1 minutę"));
        inv.setItem(49, clockButton(kit));
        inv.setItem(50, Util.item(Material.LIME_WOOL, "&a&l+1 min.", "&7Zwiększa cooldown o 1 minutę"));
        inv.setItem(51, Util.item(Material.GREEN_WOOL, "&a&l+1 godz.", "&7Zwiększa cooldown o 1 godzinę"));
        inv.setItem(52, iconButton(kit));
        inv.setItem(53, Util.item(Material.EMERALD, "&a&lZapisz i wróć", "&7Zapisuje kit i wraca do menu"));

        p.openInventory(inv);
        p.sendMessage(plugin.msg("Edytujesz kit &e" + kit.getName()
                + "&7. Wrzuć przedmioty do górnych 5 rzędów. Zmiany zapisują się przy zamknięciu."));
    }

    private ItemStack clockButton(Kit kit) {
        return Util.item(Material.CLOCK, "&e&lCooldown",
                "&7Aktualny cooldown: &f" + Util.time(kit.getCooldown()),
                "&8Cooldown 0 = brak limitu");
    }

    private ItemStack iconButton(Kit kit) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Weź item do ręki i kliknij,");
        lore.add("&7aby ustawić go jako ikonę");
        return Util.decorate(kit.getIcon(), "&b&lUstaw ikonę", lore);
    }

    /** Obsługa kliknięcia w dolny rząd edytora (sloty 45-53). */
    public void editorButton(Player p, KitEditorHolder eh, int slot) {
        Kit kit = eh.getKit();
        Inventory inv = eh.getInventory();
        switch (slot) {
            case 46:
                if (eh.isConfirmDelete()) {
                    eh.setSkipSave(true);
                    plugin.kits().remove(kit.getName());
                    p.sendMessage(plugin.msg("&aUsunięto kit &e" + kit.getName() + "&a."));
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        p.closeInventory();
                        openMenu(p, true);
                    });
                } else {
                    eh.setConfirmDelete(true);
                    inv.setItem(46, Util.item(Material.TNT, "&4&lPotwierdź usunięcie",
                            "&7Kliknij jeszcze raz,", "&7aby usunąć kit na stałe"));
                    p.sendMessage(plugin.msg("&cKliknij ponownie, aby potwierdzić usunięcie kitu."));
                }
                break;
            case 47:
                changeCooldown(eh, -3600);
                break;
            case 48:
                changeCooldown(eh, -60);
                break;
            case 50:
                changeCooldown(eh, 60);
                break;
            case 51:
                changeCooldown(eh, 3600);
                break;
            case 52:
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType().isAir()) {
                    p.sendMessage(plugin.msg("&cWeź do ręki przedmiot, który ma być ikoną."));
                } else {
                    ItemStack icon = hand.clone();
                    icon.setAmount(1);
                    kit.setIcon(icon);
                    inv.setItem(52, iconButton(kit));
                    p.sendMessage(plugin.msg("&aUstawiono nową ikonę kitu."));
                }
                break;
            case 53:
                Bukkit.getScheduler().runTask(plugin, () -> {
                    p.closeInventory();
                    openMenu(p, true);
                });
                break;
            default:
                break;
        }
    }

    private void changeCooldown(KitEditorHolder eh, long delta) {
        Kit kit = eh.getKit();
        kit.setCooldown(Math.max(0, kit.getCooldown() + delta));
        eh.getInventory().setItem(49, clockButton(kit));
    }
}

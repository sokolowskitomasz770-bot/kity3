package pl.kity;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GuiListener implements Listener {

    private final KityPlugin plugin;

    public GuiListener(KityPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player)) {
            return;
        }
        Player p = (Player) e.getWhoClicked();
        InventoryHolder h = e.getInventory().getHolder();

        if (h instanceof KitMenuHolder) {
            KitMenuHolder mh = (KitMenuHolder) h;
            e.setCancelled(true);
            int raw = e.getRawSlot();
            if (raw < 0 || raw >= 54) {
                return;
            }
            if (mh.isAdmin()) {
                if (raw == 50) {
                    Bukkit.getScheduler().runTask(plugin, p::closeInventory);
                    return;
                }
                if (raw == 48) {
                    Bukkit.getScheduler().runTask(plugin, p::closeInventory);
                    p.sendMessage(plugin.msg("Aby stworzyć kit, wpisz &e/akity nowy <nazwa>"));
                    return;
                }
            } else if (raw == 49) {
                Bukkit.getScheduler().runTask(plugin, p::closeInventory);
                return;
            }

            String name = mh.getSlots().get(raw);
            if (name == null) {
                return;
            }
            Kit kit = plugin.kits().get(name);
            if (kit == null) {
                return;
            }
            if (mh.isAdmin()) {
                Bukkit.getScheduler().runTask(plugin, () -> plugin.gui().openEditor(p, kit));
            } else {
                plugin.kits().claim(p, kit);
                plugin.gui().fillMenu(p, mh);
            }
            return;
        }

        if (h instanceof KitEditorHolder) {
            KitEditorHolder eh = (KitEditorHolder) h;
            if (e.getAction() == InventoryAction.COLLECT_TO_CURSOR) {
                e.setCancelled(true);
                return;
            }
            int raw = e.getRawSlot();
            if (raw < 45 || raw >= 54) {
                return; // pole na przedmioty albo ekwipunek gracza
            }
            e.setCancelled(true);
            plugin.gui().editorButton(p, eh, raw);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        InventoryHolder h = e.getInventory().getHolder();
        if (h instanceof KitMenuHolder) {
            e.setCancelled(true);
            return;
        }
        if (h instanceof KitEditorHolder) {
            for (int s : e.getRawSlots()) {
                if (s >= 45 && s < 54) {
                    e.setCancelled(true);
                    return;
                }
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        InventoryHolder h = e.getInventory().getHolder();
        if (!(h instanceof KitEditorHolder)) {
            return;
        }
        KitEditorHolder eh = (KitEditorHolder) h;
        if (eh.isSkipSave()) {
            return;
        }
        Kit kit = eh.getKit();
        if (plugin.kits().get(kit.getName()) != kit) {
            return;
        }
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < 45; i++) {
            ItemStack it = e.getInventory().getItem(i);
            if (it != null && !it.getType().isAir()) {
                items.add(it.clone());
            }
        }
        kit.setItems(items);
        plugin.kits().saveKits();
        if (e.getPlayer() instanceof Player) {
            ((Player) e.getPlayer()).sendMessage(plugin.msg("&aZapisano kit &e" + kit.getName() + "&a."));
        }
    }
}

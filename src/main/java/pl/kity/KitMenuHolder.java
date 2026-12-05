package pl.kity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public class KitMenuHolder implements InventoryHolder {

    private final boolean admin;
    private final Map<Integer, String> slots = new HashMap<>();
    private Inventory inventory;

    public KitMenuHolder(boolean admin) {
        this.admin = admin;
    }

    public boolean isAdmin() {
        return admin;
    }

    public Map<Integer, String> getSlots() {
        return slots;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}

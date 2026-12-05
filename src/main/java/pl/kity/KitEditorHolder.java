package pl.kity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class KitEditorHolder implements InventoryHolder {

    private final Kit kit;
    private Inventory inventory;
    private boolean confirmDelete;
    private boolean skipSave;

    public KitEditorHolder(Kit kit) {
        this.kit = kit;
    }

    public Kit getKit() {
        return kit;
    }

    public boolean isConfirmDelete() {
        return confirmDelete;
    }

    public void setConfirmDelete(boolean confirmDelete) {
        this.confirmDelete = confirmDelete;
    }

    public boolean isSkipSave() {
        return skipSave;
    }

    public void setSkipSave(boolean skipSave) {
        this.skipSave = skipSave;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}

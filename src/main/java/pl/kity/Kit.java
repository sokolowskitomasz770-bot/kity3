package pl.kity;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class Kit {

    private final String name;
    private ItemStack icon = new ItemStack(Material.CHEST);
    private long cooldown; // sekundy, 0 = brak
    private List<ItemStack> items = new ArrayList<>();

    public Kit(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String permission() {
        return "kit." + name;
    }

    public ItemStack getIcon() {
        return icon;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon;
    }

    public long getCooldown() {
        return cooldown;
    }

    public void setCooldown(long cooldown) {
        this.cooldown = cooldown;
    }

    public List<ItemStack> getItems() {
        return items;
    }

    public void setItems(List<ItemStack> items) {
        this.items = items;
    }
}

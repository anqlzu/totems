package tech.permadeathtotems;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class TotemItems {

    private final PermadeathTotems plugin;
    private final NamespacedKey key;

    public TotemItems(PermadeathTotems plugin) {
        this.plugin = plugin;
        this.key = new NamespacedKey(plugin, "totem_type");
    }

    /** Crea UN tótem del tipo indicado (los tótems no se apilan). */
    public ItemStack create(TotemType type) {
        ItemStack item = new ItemStack(Material.TOTEM_OF_UNDYING, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.setDisplayName(type.getDisplayName());

        List<String> lore = new ArrayList<>();
        int hearts = plugin.extraHearts(type);
        if (type.isNeverFails()) {
            lore.add(ChatColor.GRAY + "Funciona como la Medalla de Superviviente.");
            lore.add(ChatColor.GRAY + "Nunca falla.");
        }
        if (type.isFullHeal()) {
            lore.add(ChatColor.GRAY + "Al usarse regenera toda tu vida.");
        }
        if (hearts > 0) {
            lore.add(ChatColor.RED + "+" + hearts + " corazones extra en la mano. No se acumulan.");
        }
        if (!lore.isEmpty()) meta.setLore(lore);

        meta.setCustomModelData(plugin.modelData(type));
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, type.getId());

        // Igual que la medalla del plugin base: Unbreakable = nunca falla.
        if (type.isNeverFails()) {
            meta.setUnbreakable(true);
            meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        }

        item.setItemMeta(meta);
        return item;
    }

    /** Devuelve el tipo de tótem personalizado, o null si es un tótem normal / otro item. */
    public TotemType typeOf(ItemStack item) {
        if (item == null || item.getType() != Material.TOTEM_OF_UNDYING || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        String id = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
        return TotemType.fromId(id);
    }
}

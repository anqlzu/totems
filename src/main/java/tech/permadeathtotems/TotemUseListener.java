package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Tótem de Rempa: al usarse cura la vida completa.
 * Se ejecuta en HIGHEST (antes del MONITOR del plugin Permadeath). Si Permadeath hace
 * fallar el tótem, el jugador muere y la curación del siguiente tick se cancela sola.
 */
public class TotemUseListener implements Listener {

    private final TotemItems items;
    private final PermadeathTotems plugin;

    public TotemUseListener(TotemItems items, PermadeathTotems plugin) {
        this.items = items;
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        // Vanilla usa primero el tótem de la mano principal y luego el de la secundaria.
        ItemStack used = player.getInventory().getItemInMainHand();
        if (used == null || used.getType() != Material.TOTEM_OF_UNDYING) {
            used = player.getInventory().getItemInOffHand();
        }

        TotemType type = items.typeOf(used);
        if (type == null || !type.isFullHeal()) return;

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline() || player.isDead()) return;
            AttributeInstance max = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (max == null) return;
            player.setHealth(max.getValue());
            player.sendMessage(ChatColor.LIGHT_PURPLE + "¡El Tótem de Rempa te ha curado por completo!");
        });
    }
}

package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Corazones extra SOLO mientras el tótem esté en la mano principal o en la secundaria.
 * No se acumulan: si llevas dos tótems con corazones, se aplica solo el bono más alto.
 * Usa un único AttributeModifier, así que no pisa el sistema de vida de Permadeath.
 */
public class HeartsManager implements Listener {

    private static final UUID MODIFIER_ID =
            UUID.nameUUIDFromBytes("permadeathtotems:extra-hearts".getBytes(StandardCharsets.UTF_8));

    private final PermadeathTotems plugin;
    private final TotemItems items;

    public HeartsManager(PermadeathTotems plugin, TotemItems items) {
        this.plugin = plugin;
        this.items = items;
    }

    /** UUID de los modificadores de la versión anterior (uno por tótem); se limpian al actualizar. */
    private UUID legacyId(TotemType type) {
        return UUID.nameUUIDFromBytes(("permadeathtotems:" + type.getId()).getBytes(StandardCharsets.UTF_8));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> update(player), 5L);
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player);
        }
    }

    public void removeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
            if (attr == null) continue;
            AttributeModifier current = find(attr, MODIFIER_ID);
            if (current != null) attr.removeModifier(current);
            removeLegacy(attr);
            clamp(player, attr);
        }
    }

    public void update(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (attr == null) return;

        removeLegacy(attr);

        // Mejor bono entre la mano principal y la secundaria (sin sumar).
        int best = Math.max(heartsOf(player.getInventory().getItemInMainHand()),
                            heartsOf(player.getInventory().getItemInOffHand()));
        double amount = best * 2.0; // 1 corazón = 2 HP

        AttributeModifier existing = find(attr, MODIFIER_ID);
        if (existing != null && (best <= 0 || existing.getAmount() != amount)) {
            attr.removeModifier(existing);
            existing = null;
        }
        if (best > 0 && existing == null) {
            attr.addModifier(new AttributeModifier(MODIFIER_ID, "permadeathtotems_extra_hearts",
                    amount, AttributeModifier.Operation.ADD_NUMBER));
        }
        clamp(player, attr);
    }

    private int heartsOf(ItemStack item) {
        TotemType type = items.typeOf(item);
        return type == null ? 0 : Math.max(0, plugin.extraHearts(type));
    }

    private void removeLegacy(AttributeInstance attr) {
        for (TotemType type : TotemType.values()) {
            AttributeModifier old = find(attr, legacyId(type));
            if (old != null) attr.removeModifier(old);
        }
    }

    private AttributeModifier find(AttributeInstance attr, UUID id) {
        for (AttributeModifier modifier : attr.getModifiers()) {
            if (modifier.getUniqueId().equals(id)) return modifier;
        }
        return null;
    }

    private void clamp(Player player, AttributeInstance attr) {
        double max = attr.getValue();
        if (player.getHealth() > max) player.setHealth(max);
    }
}

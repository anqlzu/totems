package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class DropListener implements Listener {

    /** Una regla de drop válida entre dos días (ambos incluidos). Las probabilidades van en %. */
    private static class DropRule {
        final double fromDay, toDay, remmington, dalton;

        DropRule(double fromDay, double toDay, double remmington, double dalton) {
            this.fromDay = fromDay;
            this.toDay = toDay;
            this.remmington = remmington;
            this.dalton = dalton;
        }

        boolean appliesTo(long day) {
            return day >= fromDay && day <= toDay;
        }
    }

    private static final String[] SAD_MESSAGES = {
            "Vaya que mala suerte, ese ravager no tenia nada :(",
            "¡Porras... otro ravager sin suerte!",
            "Nada... hoy no hay totem :(",
            "¡Hoy no es tu día!"
    };

    private final PermadeathTotems plugin;
    private final TotemItems items;

    public DropListener(PermadeathTotems plugin, TotemItems items) {
        this.plugin = plugin;
        this.items = items;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        EntityType entity = event.getEntityType();
        List<ItemStack> drops = event.getDrops();
        long day = currentDay();

        if (entity == EntityType.EVOKER) {
            // El tótem normal del Evoker siempre se reemplaza (Permadeath ya lo quita desde el día 20).
            if (plugin.getConfig().getBoolean("totems.remmington.replace-vanilla-drop", true)) {
                removePlainTotems(drops);
            }
            // Por defecto: hasta el día 19. Desde el día 20 no suelta Remmington ni Dalton.
            applyRules(drops, rules("drop-rules.evoker", new DropRule(0, 19, 100.0, 1.0)), day);

        } else if (entity == EntityType.RAVAGER) {
            handleRavager(event, drops, day);
        }

        // Finch (murciélago) y Rempa (warden): siguen con su probabilidad fija del config.
        for (TotemType type : TotemType.values()) {
            if (type == TotemType.REMMINGTON || type == TotemType.DALTON) continue;
            if (type.getDropFrom() != entity) continue;

            double chance = type == TotemType.REMPA ? rempaChance(day) : plugin.dropChance(type);
            if (roll(chance)) drops.add(items.create(type));
        }
    }

    private void handleRavager(EntityDeathEvent event, List<ItemStack> drops, long day) {
        LivingEntity mob = event.getEntity();
        if (day < 20) return;

        if (day < 40) {
            // Ravager (cualquiera) muerto por un jugador: días 20-24 -> 1%, días 25-39 -> 20%.
            Player killer = mob.getKiller();
            if (killer == null) return;

            boolean dropped = applyRules(drops,
                    rules("drop-rules.ravager", new DropRule(20, 24, 1.0, 0.0), new DropRule(25, 39, 20.0, 0.0)), day);

            if (dropped) {
                killer.sendMessage(ChatColor.YELLOW + "¡Un tótem!");
                killer.playSound(killer.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 10f, -5f);
            } else {
                String sad = SAD_MESSAGES[ThreadLocalRandom.current().nextInt(SAD_MESSAGES.length)];
                killer.sendMessage(ChatColor.RED + sad);
            }
            return;
        }

        // Desde el día 40: solo el Ultra Ravager, y solo en el Nether.
        boolean ultra = mob.getCustomName() != null && mob.getCustomName().contains(ChatColor.GOLD + "Ultra Ravager");
        if (ultra && mob.getWorld().getEnvironment() == World.Environment.NETHER) {
            applyRules(drops,
                    rules("drop-rules.ultra-ravager", new DropRule(40, 59, 100.0, 1.0), new DropRule(60, 9999, 33.0, 0.0)), day);
        }
    }

    /** Aplica las reglas del día actual. Devuelve true si cayó al menos un tótem. */
    private boolean applyRules(List<ItemStack> drops, List<DropRule> rules, long day) {
        boolean any = false;
        for (DropRule rule : rules) {
            if (!rule.appliesTo(day)) continue;
            if (roll(rule.remmington)) {
                drops.add(items.create(TotemType.REMMINGTON));
                any = true;
            }
            if (roll(rule.dalton)) {
                drops.add(items.create(TotemType.DALTON));
                any = true;
            }
        }
        return any;
    }

    /** Lee las reglas del config; si no existen, usa las de por defecto. */
    private List<DropRule> rules(String path, DropRule... defaults) {
        List<Map<?, ?>> raw = plugin.getConfig().getMapList(path);
        if (raw.isEmpty()) return Arrays.asList(defaults);

        List<DropRule> out = new ArrayList<>();
        for (Map<?, ?> map : raw) {
            out.add(new DropRule(num(map, "from-day", 0), num(map, "to-day", 9999),
                    num(map, "remmington", 0), num(map, "dalton", 0)));
        }
        return out;
    }

    private double num(Map<?, ?> map, String key, double fallback) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : fallback;
    }

    /** Rempa: probabilidad normal hasta el dia anterior a late-from-day; desde ese dia baja a late-drop-chance. */
    private double rempaChance(long day) {
        long lateFrom = plugin.getConfig().getLong("totems.rempa.late-from-day", 30);
        if (day >= lateFrom) {
            return plugin.getConfig().getDouble("totems.rempa.late-drop-chance", 1.0);
        }
        return plugin.dropChance(TotemType.REMPA);
    }

    private boolean roll(double chance) {
        return chance > 0 && ThreadLocalRandom.current().nextDouble() * 100.0 < chance;
    }

    private void removePlainTotems(List<ItemStack> drops) {
        Iterator<ItemStack> it = drops.iterator();
        while (it.hasNext()) {
            ItemStack drop = it.next();
            if (drop != null && drop.getType() == Material.TOTEM_OF_UNDYING && items.typeOf(drop) == null) {
                it.remove();
            }
        }
    }

    /** Día actual de Permadeath (se lee por reflexión para no depender de su jar al compilar). */
    private long currentDay() {
        try {
            Plugin permadeath = Bukkit.getPluginManager().getPlugin("Permadeath");
            if (permadeath == null) return 0;
            Object value = permadeath.getClass().getMethod("getDay").invoke(permadeath);
            return value instanceof Number ? ((Number) value).longValue() : 0;
        } catch (Exception e) {
            return 0;
        }
    }
}

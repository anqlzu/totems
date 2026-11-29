package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Permadeath envía su propio resource pack (Dropbox) al entrar. Si en config.yml activas
 * resource-pack.enabled, este listener envía el pack fusionado (original + tótems) un poco
 * después, para que reemplace al original.
 */
public class ResourcePackListener implements Listener {

    private final PermadeathTotems plugin;

    public ResourcePackListener(PermadeathTotems plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("resource-pack.enabled", false)) return;

        String raw = plugin.getConfig().getString("resource-pack.url", "");
        if (raw == null || raw.trim().isEmpty()) return;

        final String url = raw.trim();
        final long delay = plugin.getConfig().getLong("resource-pack.delay-ticks", 40L);
        final Player player = event.getPlayer();

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline()) player.setResourcePack(url);
        }, delay);
    }
}

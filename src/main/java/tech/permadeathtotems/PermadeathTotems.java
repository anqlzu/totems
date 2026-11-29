package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class PermadeathTotems extends JavaPlugin {

    private TotemItems items;
    private HeartsManager hearts;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        items = new TotemItems(this);
        hearts = new HeartsManager(this, items);

        getServer().getPluginManager().registerEvents(new DropListener(this, items), this);
        getServer().getPluginManager().registerEvents(new TotemUseListener(items, this), this);
        getServer().getPluginManager().registerEvents(new ResourcePackListener(this), this);
        getServer().getPluginManager().registerEvents(hearts, this);

        PluginCommand cmd = getCommand("pdtotem");
        if (cmd != null) {
            TotemCommand handler = new TotemCommand(items);
            cmd.setExecutor(handler);
            cmd.setTabCompleter(handler);
        }

        // Revisa cada 0.2 s qué tótems lleva cada jugador en las manos.
        Bukkit.getScheduler().runTaskTimer(this, () -> hearts.updateAll(), 20L, 4L);
    }

    @Override
    public void onDisable() {
        if (hearts != null) hearts.removeAll();
    }

    public double dropChance(TotemType t) {
        return getConfig().getDouble("totems." + t.getId() + ".drop-chance", t.getDefaultChance());
    }

    public int extraHearts(TotemType t) {
        return getConfig().getInt("totems." + t.getId() + ".extra-hearts", t.getDefaultHearts());
    }

    public int modelData(TotemType t) {
        return getConfig().getInt("totems." + t.getId() + ".custom-model-data", t.getDefaultModelData());
    }
}

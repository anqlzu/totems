package tech.permadeathtotems;

import org.bukkit.ChatColor;
import org.bukkit.entity.EntityType;

public enum TotemType {

    // id, nombre, mob que lo suelta, % drop, corazones, modelData, nunca falla (como la medalla), cura completa
    FINCH("finch", ChatColor.AQUA + "Tótem de Finch", EntityType.BAT, 1.0, 2, 7001, true, false),
    REMMINGTON("remmington", ChatColor.GOLD + "Tótem de Remmington", EntityType.EVOKER, 100.0, 0, 7002, false, false),
    DALTON("dalton", ChatColor.YELLOW + "Tótem de Dalton", EntityType.EVOKER, 1.0, 2, 7003, false, false),
    REMPA("rempa", ChatColor.LIGHT_PURPLE + "Tótem de Rempa", EntityType.WARDEN, 5.0, 0, 7004, false, true);

    private final String id;
    private final String displayName;
    private final EntityType dropFrom;
    private final double defaultChance;
    private final int defaultHearts;
    private final int defaultModelData;
    private final boolean neverFails;
    private final boolean fullHeal;

    TotemType(String id, String displayName, EntityType dropFrom, double defaultChance,
              int defaultHearts, int defaultModelData, boolean neverFails, boolean fullHeal) {
        this.id = id;
        this.displayName = displayName;
        this.dropFrom = dropFrom;
        this.defaultChance = defaultChance;
        this.defaultHearts = defaultHearts;
        this.defaultModelData = defaultModelData;
        this.neverFails = neverFails;
        this.fullHeal = fullHeal;
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public EntityType getDropFrom() { return dropFrom; }
    public double getDefaultChance() { return defaultChance; }
    public int getDefaultHearts() { return defaultHearts; }
    public int getDefaultModelData() { return defaultModelData; }
    public boolean isNeverFails() { return neverFails; }
    public boolean isFullHeal() { return fullHeal; }

    public static TotemType fromId(String id) {
        if (id == null) return null;
        for (TotemType t : values()) {
            if (t.id.equalsIgnoreCase(id)) return t;
        }
        return null;
    }
}

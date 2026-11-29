package tech.permadeathtotems;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class TotemCommand implements CommandExecutor, TabCompleter {

    private final TotemItems items;

    public TotemCommand(TotemItems items) {
        this.items = items;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(ChatColor.YELLOW + "Uso: /" + label + " give <finch|remmington|dalton|rempa> [jugador] [cantidad]");
            return true;
        }

        TotemType type = TotemType.fromId(args[1]);
        if (type == null) {
            sender.sendMessage(ChatColor.RED + "Tótem desconocido: " + args[1]);
            return true;
        }

        Player target;
        if (args.length >= 3) {
            target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage(ChatColor.RED + "Jugador no encontrado: " + args[2]);
                return true;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage(ChatColor.RED + "Desde consola debes indicar un jugador.");
            return true;
        }

        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[3])));
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Cantidad inválida: " + args[3]);
                return true;
            }
        }

        for (int i = 0; i < amount; i++) {
            HashMap<Integer, ItemStack> leftover = target.getInventory().addItem(items.create(type));
            for (ItemStack rest : leftover.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), rest);
            }
        }

        sender.sendMessage(ChatColor.GREEN + "Entregado " + amount + "x " + type.getDisplayName()
                + ChatColor.GREEN + " a " + target.getName() + ".");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("give");
        } else if (args.length == 2) {
            for (TotemType t : TotemType.values()) out.add(t.getId());
        } else if (args.length == 3) {
            for (Player p : Bukkit.getOnlinePlayers()) out.add(p.getName());
        } else if (args.length == 4) {
            out.addAll(Arrays.asList("1", "8", "64"));
        }

        String current = args[args.length - 1].toLowerCase(Locale.ROOT);
        out.removeIf(s -> !s.toLowerCase(Locale.ROOT).startsWith(current));
        return out;
    }
}

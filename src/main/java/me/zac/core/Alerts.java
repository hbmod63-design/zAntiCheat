package me.zac.core;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.util.*;

public class Alerts implements CommandExecutor {
    private final Set<UUID> muted = new HashSet<>();
    private final Map<String, Long> cooldown = new HashMap<>();

    public boolean send(Check c, Player p, String detail) {
        long now = System.currentTimeMillis();
        String key = p.getUniqueId() + c.name;
        if (now - cooldown.getOrDefault(key, 0L) < 1000) return false;
        cooldown.put(key, now);

        Component msg = MiniMessage.miniMessage().deserialize(
                "<bold><gradient:#FF004C:#FF9A00>ZAntiCheat</gradient></bold> <#555555>» "
              + "<#FFFFFF><player> <#AAAAAA>failed <gradient:" + c.from + ":" + c.to + ">"
              + c.name + "</gradient> <#777777>(<detail>)",
                Placeholder.unparsed("player", p.getName()),
                Placeholder.unparsed("detail", detail));

        for (Player staff : Bukkit.getOnlinePlayers())
            if (staff.hasPermission("zanticheat.alerts") && !muted.contains(staff.getUniqueId()))
                staff.sendMessage(msg);
        Bukkit.getConsoleSender().sendMessage(msg);
        return true;
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player p)) return true;
        boolean on = muted.remove(p.getUniqueId());
        if (!on) muted.add(p.getUniqueId());
        p.sendMessage("Alerts " + (on ? "enabled" : "disabled"));
        return true;
    }
}

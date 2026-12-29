package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.Check;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerJoinEvent;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public class BanEvasionCheck extends Check {
    private final File file;
    private final YamlConfiguration yml;

    public BanEvasionCheck(ZAntiCheat p) {
        super(p, "Ban Evasion", "#F953C6", "#B91D73");
        file = new File(p.getDataFolder(), "ips.yml");
        yml = YamlConfiguration.loadConfiguration(file);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        var p = e.getPlayer();
        if (p.getAddress() == null) return;
        try {
            String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(p.getAddress().getAddress().getHostAddress()
                            .getBytes(StandardCharsets.UTF_8)));
            List<String> ids = new ArrayList<>(yml.getStringList(hash));
            String me = p.getUniqueId().toString();
            for (String id : ids) {
                var other = Bukkit.getOfflinePlayer(UUID.fromString(id));
                if (!id.equals(me) && other.isBanned()) {
                    Bukkit.getScheduler().runTaskLater(plugin, () ->
                            flag(p, "same IP as banned " + other.getName()), 20L);
                    break;
                }
            }
            if (!ids.contains(me)) {
                ids.add(me);
                yml.set(hash, ids);
                yml.save(file);
            }
        } catch (Exception ex) {
            plugin.getLogger().warning("Ban evasion check failed: " + ex.getMessage());
        }
    }
}

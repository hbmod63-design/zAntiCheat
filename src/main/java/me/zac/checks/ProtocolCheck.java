package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.Check;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import java.util.*;

public class ProtocolCheck extends Check {
    private final Map<UUID, long[]> rate = new HashMap<>();

    public ProtocolCheck(ZAntiCheat p) { super(p, "Packet Exploit", "#C9D6FF", "#7F7FD5"); }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        var p = e.getPlayer();
        if (Math.abs(e.getTo().getPitch()) > 90.1) flag(p, "invalid pitch");
        long now = System.currentTimeMillis();
        long[] r = rate.computeIfAbsent(p.getUniqueId(), k -> new long[]{now, 0});
        r[1]++;
        if (now - r[0] >= 3000) {
            double perSecond = r[1] * 1000.0 / (now - r[0]);
            if (perSecond > 25) flag(p, "timer " + (int) perSecond + "/s");
            r[0] = now;
            r[1] = 0;
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) { rate.remove(e.getPlayer().getUniqueId()); }
}

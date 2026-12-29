package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.*;

public class AutoClickerCheck extends Check {
    public AutoClickerCheck(ZAntiCheat p) { super(p, "AutoClicker", "#11998E", "#38EF7D"); }

    @EventHandler
    public void onSwing(PlayerAnimationEvent e) {
        if (e.getAnimationType() != PlayerAnimationType.ARM_SWING) return;
        if (e.getPlayer().getTargetBlockExact(5) != null) return; // mining
        var q = plugin.data().get(e.getPlayer()).clicks;
        long now = System.currentTimeMillis();
        q.add(now);
        while (!q.isEmpty() && now - q.peek() > 1000) q.poll();
        if (q.size() > 18) flag(e.getPlayer(), q.size() + " CPS");
    }
}

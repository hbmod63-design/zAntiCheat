package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.*;

public class TriggerBotCheck extends Check implements CombatCheck {
    public TriggerBotCheck(ZAntiCheat p) { super(p, "TriggerBot", "#FF416C", "#FF4B2B"); }

    @Override
    public boolean onHit(Hit h) {
        PlayerData d = h.data();
        boolean instant = h.target().getUniqueId().equals(d.crosshair)
                && h.tick() - d.crosshairSince <= 1;
        d.triggerStreak = instant ? d.triggerStreak + 1 : Math.max(0, d.triggerStreak - 1);
        if (d.triggerStreak >= 6) {
            flag(h.attacker(), "instant hits without a miss");
            d.triggerStreak = 3;
        }
        return false;
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent e) {
        if (e.getAnimationType() != PlayerAnimationType.ARM_SWING) return;
        PlayerData d = plugin.data().get(e.getPlayer());
        int tick = Bukkit.getCurrentTick();
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (Math.abs(d.lastHitTick - tick) > 1) d.triggerStreak = 0;
        }, 2L);
    }
}

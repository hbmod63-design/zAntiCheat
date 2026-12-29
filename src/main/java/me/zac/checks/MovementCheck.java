package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.potion.PotionEffectType;

public class MovementCheck extends Check {
    public MovementCheck(ZAntiCheat p) { super(p, "Movement", "#00C6FF", "#0072FF"); }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        PlayerData d = plugin.data().get(p);
        if (p.getAllowFlight() || p.isGliding() || p.isRiptiding() || p.isInsideVehicle()
                || p.isInWater() || p.isClimbing()
                || p.hasPotionEffect(PotionEffectType.LEVITATION)
                || Bukkit.getCurrentTick() < d.exemptUntil) {
            d.airTicks = d.speedBuffer = 0;
            return;
        }
        double dx = e.getTo().getX() - e.getFrom().getX();
        double dz = e.getTo().getZ() - e.getFrom().getZ();
        var speed = p.getPotionEffect(PotionEffectType.SPEED);
        double max = 0.8 + (speed == null ? 0 : (speed.getAmplifier() + 1) * 0.15);
        d.speedBuffer = Math.hypot(dx, dz) > max ? d.speedBuffer + 2 : Math.max(0, d.speedBuffer - 1);
        if (d.speedBuffer > 10) { flag(p, "speed"); d.speedBuffer = 0; }

        boolean ground = false;
        for (double x : new double[]{-0.3, 0.3})
            for (double z : new double[]{-0.3, 0.3})
                if (!e.getTo().clone().add(x, -0.6, z).getBlock().isPassable()) ground = true;
        double dy = e.getTo().getY() - e.getFrom().getY();
        d.airTicks = !ground && dy >= -0.01 ? d.airTicks + 1 : 0;
        if (d.airTicks > 20) { flag(p, "fly"); d.airTicks = 0; }
    }
}

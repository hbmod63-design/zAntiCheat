package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.util.Vector;
import java.time.Duration;
import java.util.*;

public class ElytraTargetCheck extends Check implements CombatCheck {
    private final Map<UUID, int[]> bans = new HashMap<>(); // survives relogging

    public ElytraTargetCheck(ZAntiCheat p) { super(p, "ElytraTarget", "#FF0000", "#FF00E6"); }

    private static double angle(Vector a, Vector b) {
        if (a.lengthSquared() < 0.001 || b.lengthSquared() < 0.001) return 180;
        return Math.toDegrees(a.angle(b));
    }

    private static int score(int v, boolean ok) {
        return ok ? Math.min(40, v + 1) : Math.max(0, v - 2);
    }

    public void tick(Player p) {
        PlayerData d = plugin.data().get(p);
        if (!p.isGliding()) {
            d.etLock = d.etRotation = d.etMovement = d.etPrediction = 0;
            d.etRangeSince = -1;
            return;
        }
        var eye = p.getEyeLocation().toVector();
        var look = p.getEyeLocation().getDirection();

        // 1. target selection
        LivingEntity best = null;
        double bestAngle = 30;
        for (Entity e : p.getNearbyEntities(20, 20, 20)) {
            if (!(e instanceof LivingEntity t) || !t.isGliding()) continue;
            if (!(t instanceof Player) && !plugin.tests().isBot(t)) continue;
            double a = angle(look, t.getBoundingBox().getCenter().subtract(eye));
            if (a < bestAngle) { best = t; bestAngle = a; }
        }
        if (best == null) {
            d.etLock = score(d.etLock, false);
            d.etRangeSince = -1;
            return;
        }
        d.etLock = score(d.etLock, best.getUniqueId().equals(d.etTarget));
        d.etTarget = best.getUniqueId();

        var to = best.getBoundingBox().getCenter().subtract(eye);
        var own = plugin.data().velocity(p);
        var predicted = to.clone().add(plugin.data().velocity(best).multiply(3));

        d.etRotation = score(d.etRotation, bestAngle < 6);                   // 2. rotation
        d.etMovement = score(d.etMovement, angle(own, to) < 20);             // 3. movement
        d.etPrediction = score(d.etPrediction, angle(own, predicted) < 15);  // 4. prediction

        if (to.length() > 3.5) d.etRangeSince = -1;
        else if (d.etRangeSince < 0) d.etRangeSince = Bukkit.getCurrentTick();
    }

    @Override
    public boolean onHit(Hit h) {
        PlayerData d = h.data();
        boolean attack = d.etRangeSince >= 0 && h.tick() - d.etRangeSince <= 3; // 5. attack
        if (!attack || !h.target().getUniqueId().equals(d.etTarget)) return false;
        if (d.etLock < 12 || d.etRotation < 12 || d.etMovement < 12 || d.etPrediction < 12)
            return false;
        long now = System.currentTimeMillis();
        if (now - d.etLastFlag < 3000) return false;
        d.etLastFlag = now;

        Player p = h.attacker();
        int[] count = bans.computeIfAbsent(p.getUniqueId(), k -> new int[1]);
        boolean test = plugin.tests().isBot(h.target());
        if (!test) count[0]++;
        flag(p, test ? "test bot, no punishment" : "violation " + count[0] + "/5");

        if (count[0] >= 5) {
            count[0] = 0;
            Bukkit.getScheduler().runTask(plugin, () -> {
                p.ban("Unfair Advantage Detected", Duration.ofDays(30), "ZAntiCheat");
                p.kick(net.kyori.adventure.text.Component.text("Unfair Advantage Detected"));
            });
        }
        return false;
    }
}

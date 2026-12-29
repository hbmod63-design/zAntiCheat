package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.util.*;

public class ReachCheck extends Check implements CombatCheck {
    public ReachCheck(ZAntiCheat p) { super(p, "Reach", "#F7971E", "#FFD200"); }

    @Override
    public boolean onHit(Hit h) {
        Vector eye = h.attacker().getEyeLocation().toVector();
        double best = Double.MAX_VALUE;
        for (BoundingBox b : plugin.data().boxes(h.target())) {
            Vector near = new Vector(
                    Math.clamp(eye.getX(), b.getMinX(), b.getMaxX()),
                    Math.clamp(eye.getY(), b.getMinY(), b.getMaxY()),
                    Math.clamp(eye.getZ(), b.getMinZ(), b.getMaxZ()));
            best = Math.min(best, eye.distance(near));
        }
        boolean fast = h.attacker().isGliding() || h.target().isGliding()
                || h.attacker().isRiptiding();
        double max = fast ? 4.5 : 3.3;
        if (best > max) flag(h.attacker(), String.format("%.2f blocks", best));
        return false;
    }
}

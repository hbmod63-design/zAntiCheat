package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;

public class AimAssistCheck extends Check implements CombatCheck {
    public AimAssistCheck(ZAntiCheat p) { super(p, "AimAssist", "#8E2DE2", "#4A00E0"); }

    @Override
    public boolean onHit(Hit h) {
        PlayerData d = h.data();
        // only sample while the player is actually turning
        if (h.tick() - d.rotationTick > 2 || d.yawDelta < 1.5) return false;
        var eye = h.attacker().getEyeLocation();
        var to = h.target().getBoundingBox().getCenter().subtract(eye.toVector());
        var look = eye.getDirection();
        // horizontal error only
        to.setY(0);
        look.setY(0);
        if (to.lengthSquared() < 0.01 || look.lengthSquared() < 0.01) return false;
        d.aimErrors.add(Math.toDegrees(look.angle(to)));
        if (d.aimErrors.size() < 15) return false;

        double mean = d.aimErrors.stream().mapToDouble(x -> x).average().orElse(0);
        double sd = Math.sqrt(d.aimErrors.stream()
                .mapToDouble(x -> (x - mean) * (x - mean)).average().orElse(0));
        if (mean < 3 && sd < 1) flag(h.attacker(), String.format("error %.1f, dev %.2f", mean, sd));
        d.aimErrors.clear();
        return false;
    }
}

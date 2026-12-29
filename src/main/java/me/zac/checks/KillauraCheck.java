package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;

public class KillauraCheck extends Check implements CombatCheck {
    public KillauraCheck(ZAntiCheat p) { super(p, "Killaura", "#FC466B", "#3F5EFB"); }

    @Override
    public boolean onHit(Hit h) {
        var eye = h.attacker().getEyeLocation();
        var to = h.target().getBoundingBox().getCenter().subtract(eye.toVector());
        double angle = Math.toDegrees(eye.getDirection().angle(to));
        boolean multi = h.data().lastTarget != null
                && !h.data().lastTarget.equals(h.target().getUniqueId())
                && h.data().crosshair != null
                && h.tick() - h.data().crosshairSince == 0 && h.data().yawDelta > 60;
        if (angle > 100 && to.length() > 1.5) flag(h.attacker(), "attack behind view");
        else if (multi) flag(h.attacker(), "fast target switch");
        return false;
    }
}

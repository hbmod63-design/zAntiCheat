package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;

public class AimbotCheck extends Check implements CombatCheck {
    public AimbotCheck(ZAntiCheat p) { super(p, "Aimbot", "#ED213A", "#93291E"); }

    @Override
    public boolean onHit(Hit h) {
        PlayerData d = h.data();
        if (h.tick() - d.rotationTick > 1 || d.yawDelta < 30) return false;
        var eye = h.attacker().getEyeLocation();
        var to = h.target().getBoundingBox().getCenter().subtract(eye.toVector());
        if (Math.toDegrees(eye.getDirection().angle(to)) < 3 && ++d.snapCount >= 3) {
            flag(h.attacker(), "repeated snap aim");
            d.snapCount = 0;
        }
        return false;
    }
}

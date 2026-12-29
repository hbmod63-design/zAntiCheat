package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.util.*;

public class HitBoxCheck extends Check implements CombatCheck {
    public HitBoxCheck(ZAntiCheat p) { super(p, "HitBox", "#00F5A0", "#00D9F5"); }

    @Override
    public boolean onHit(Hit h) {
        Vector eye = h.attacker().getEyeLocation().toVector();
        Vector now = h.attacker().getEyeLocation().getDirection();
        Vector prev = h.data().prevDirection == null ? now : h.data().prevDirection;
        for (BoundingBox box : plugin.data().boxes(h.target())) {
            BoundingBox b = box.clone().expand(0.2);
            if (b.contains(eye) || b.rayTrace(eye, now, 7) != null
                    || b.rayTrace(eye, prev, 7) != null) return false;
        }
        flag(h.attacker(), "hit outside hitbox");
        return true;
    }
}

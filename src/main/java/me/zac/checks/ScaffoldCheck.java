package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.Check;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockPlaceEvent;

public class ScaffoldCheck extends Check {
    public ScaffoldCheck(ZAntiCheat p) { super(p, "Scaffold", "#FDC830", "#F37335"); }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        var p = e.getPlayer();
        if (e.getBlock().getY() >= p.getLocation().getY()) return;
        var eye = p.getEyeLocation();
        var to = e.getBlockAgainst().getLocation().add(0.5, 0.5, 0.5).toVector()
                .subtract(eye.toVector());
        if (Math.toDegrees(eye.getDirection().angle(to)) > 65)
            flag(p, "placed without looking");
    }
}

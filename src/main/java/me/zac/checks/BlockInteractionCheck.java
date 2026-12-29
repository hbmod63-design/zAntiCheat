package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.Check;
import org.bukkit.GameMode;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;

public class BlockInteractionCheck extends Check {
    public BlockInteractionCheck(ZAntiCheat p) {
        super(p, "Illegal Block Interaction", "#B24592", "#F15F79");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        var p = e.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) return;
        double dist = p.getEyeLocation()
                .distance(e.getBlock().getLocation().add(0.5, 0.5, 0.5));
        if (dist > 6) flag(p, String.format("broke at %.1f blocks", dist));
    }
}

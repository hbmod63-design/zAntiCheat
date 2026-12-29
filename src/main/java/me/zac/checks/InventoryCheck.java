package me.zac.checks;

import me.zac.ZAntiCheat;
import me.zac.core.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;

public class InventoryCheck extends Check implements CombatCheck {
    public InventoryCheck(ZAntiCheat p) { super(p, "Inventory Exploit", "#A8E063", "#56AB2F"); }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getWhoClicked() instanceof Player p && p.isSprinting() && !p.isGliding())
            flag(p, "clicked while sprinting");
    }

    @Override
    public boolean onHit(Hit h) {
        var type = h.attacker().getOpenInventory().getTopInventory().getType();
        if (type != InventoryType.CRAFTING && type != InventoryType.CREATIVE)
            flag(h.attacker(), "attacked with inventory open");
        return false;
    }
}

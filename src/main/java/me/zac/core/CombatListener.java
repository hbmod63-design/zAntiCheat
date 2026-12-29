package me.zac.core;

import me.zac.ZAntiCheat;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

public class CombatListener implements Listener {
    private final ZAntiCheat plugin;

    public CombatListener(ZAntiCheat plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (e.getCause() != DamageCause.ENTITY_ATTACK) return;
        if (!(e.getDamager() instanceof Player p) || !(e.getEntity() instanceof LivingEntity t)) return;
        if (!(t instanceof Player) && !plugin.tests().isBot(t)) return;
        if (p.getGameMode() == GameMode.CREATIVE) return;

        PlayerData d = plugin.data().get(p);
        Hit hit = new Hit(p, t, d, Bukkit.getCurrentTick());
        d.lastHitTick = hit.tick();
        for (Check c : plugin.checks())
            if (c instanceof CombatCheck cc && cc.onHit(hit)) e.setCancelled(true);
        d.lastTarget = t.getUniqueId();
    }
}

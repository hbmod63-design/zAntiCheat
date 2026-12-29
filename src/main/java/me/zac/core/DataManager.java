
package me.zac.core;

import me.zac.ZAntiCheat;
import org.bukkit.Bukkit;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.*;

public class DataManager implements Listener {
    private final ZAntiCheat plugin;
    private final Map<UUID, PlayerData> players = new HashMap<>();
    private final Map<UUID, Deque<BoundingBox>> history = new HashMap<>();

    public DataManager(ZAntiCheat plugin) {
        this.plugin = plugin;
    }

    public PlayerData get(Player p) {
        return players.computeIfAbsent(p.getUniqueId(), k -> new PlayerData());
    }

    public void record(Entity e) {
        Deque<BoundingBox> q = history.computeIfAbsent(
                e.getUniqueId(), k -> new ArrayDeque<>()
        );
        q.addFirst(e.getBoundingBox());
        if (q.size() > 8) q.removeLast();
    }

    /** Recent hitboxes, newest first (lag compensation). */
    public List<BoundingBox> boxes(Entity e) {
        List<BoundingBox> list = new ArrayList<>();
        list.add(e.getBoundingBox());
        list.addAll(history.getOrDefault(
                e.getUniqueId(), new ArrayDeque<>()
        ));
        return list;
    }

    public Vector velocity(Entity e) {
        List<BoundingBox> b = boxes(e);
        if (b.size() < 3) return new Vector();
        return b.get(1).getCenter().subtract(b.get(2).getCenter());
    }

    public void forget(UUID id) {
        history.remove(id);
    }

    public void tick(Player p) {
        record(p);
        PlayerData d = get(p);

        RayTraceResult r = p.getWorld().rayTraceEntities(
                p.getEyeLocation(),
                p.getEyeLocation().getDirection(),
                4.5,
                e -> e != p && (e instanceof Player || plugin.tests().isBot(e))
        );

        UUID now = r == null || r.getHitEntity() == null
                ? null
                : r.getHitEntity().getUniqueId();

        if (!Objects.equals(now, d.crosshair)) {
            d.crosshair = now;
            d.crosshairSince = Bukkit.getCurrentTick();
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onMove(PlayerMoveEvent e) {
        float delta = Math.abs(
                e.getTo().getYaw() - e.getFrom().getYaw()
        ) % 360;

        if (delta > 180) delta = 360 - delta;

        PlayerData d = get(e.getPlayer());
        d.prevDirection = e.getFrom().getDirection();
        d.yawDelta = delta;
        d.rotationTick = Bukkit.getCurrentTick();
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent e) {
        get(e.getPlayer()).exemptUntil = Bukkit.getCurrentTick() + 40;
        forget(e.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onVelocity(PlayerVelocityEvent e) {
        get(e.getPlayer()).exemptUntil = Bukkit.getCurrentTick() + 60;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        get(e.getPlayer()).exemptUntil = Bukkit.getCurrentTick() + 60;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        players.remove(e.getPlayer().getUniqueId());
        forget(e.getPlayer().getUniqueId());
    }
}

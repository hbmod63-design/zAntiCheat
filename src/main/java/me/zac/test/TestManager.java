package me.zac.test;

import me.zac.ZAntiCheat;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.util.Vector;
import java.util.*;

public class TestManager implements Listener, CommandExecutor {
    private static final class Bot {
        Zombie entity;
        boolean flying;
        Location center;
        Vector dir = new Vector(0.45, 0, 0);
        int ticks;
    }

    private static final class Menu implements InventoryHolder {
        public Inventory getInventory() { return null; }
    }

    private final ZAntiCheat plugin;
    private final Map<UUID, Bot> bots = new HashMap<>();
    private final Random random = new Random();

    public TestManager(ZAntiCheat plugin) { this.plugin = plugin; }

    public boolean isBot(Entity e) {
        return bots.values().stream().anyMatch(b -> b.entity.equals(e));
    }

    @Override
    public boolean onCommand(CommandSender s, Command cmd, String label, String[] args) {
        if (!(s instanceof Player p)) return true;
        remove(p.getUniqueId());
        if (cmd.getName().equalsIgnoreCase("actestexit")) {
            p.sendMessage("Test bot removed.");
            return true;
        }
        Bot b = new Bot();
        b.entity = p.getWorld().spawn(front(p, 3), Zombie.class, z -> {
            z.setAI(false);
            z.setSilent(true);
            z.setAdult();
            z.setPersistent(false);
            z.setShouldBurnInDay(false);
            z.setCanPickupItems(false);
            z.customName(Component.text("ZAC Test Bot (right-click)"));
            z.setCustomNameVisible(true);
            z.getEquipment().clear();
            z.getEquipment().setHelmet(new ItemStack(Material.PLAYER_HEAD));
        });
        bots.put(p.getUniqueId(), b);
        p.sendMessage("Bot spawned. Right-click it. Use /actestexit to remove it.");
        return true;
    }

    private Location front(Player p, double distance) {
        Vector v = p.getLocation().getDirection().setY(0);
        if (v.lengthSquared() < 0.01) v = new Vector(1, 0, 0);
        return p.getLocation().add(v.normalize().multiply(distance));
    }

    @EventHandler
    public void onRightClick(PlayerInteractEntityEvent e) {
        Bot b = bots.get(e.getPlayer().getUniqueId());
        if (b == null || !b.entity.equals(e.getRightClicked())) return;
        e.setCancelled(true);
        Inventory inv = Bukkit.createInventory(new Menu(), 9, Component.text("Choose a test"));
        inv.setItem(0, item(Material.STICK, "Reach"));
        inv.setItem(2, item(Material.TARGET, "AimAssist"));
        inv.setItem(4, item(Material.TRIPWIRE_HOOK, "TriggerBot"));
        inv.setItem(6, item(Material.ARMOR_STAND, "HitBox"));
        inv.setItem(8, item(Material.ELYTRA, "ElytraTarget"));
        e.getPlayer().openInventory(inv);
    }

    private ItemStack item(Material m, String name) {
        ItemStack i = new ItemStack(m);
        var meta = i.getItemMeta();
        meta.displayName(Component.text(name));
        i.setItemMeta(meta);
        return i;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Menu)) return;
        e.setCancelled(true);
        Player p = (Player) e.getWhoClicked();
        Bot b = bots.get(p.getUniqueId());
        if (b == null || e.getRawSlot() > 8 || e.getCurrentItem() == null) return;

        int slot = e.getRawSlot();
        b.flying = slot == 8;
        b.entity.setGliding(false);
        b.entity.getEquipment().setChestplate(b.flying ? new ItemStack(Material.ELYTRA) : null);
        Location at = front(p, slot == 0 ? 5 : 3);
        if (b.flying) {
            at.add(0, 6, 0);
            b.center = at.clone();
            b.ticks = 0;
            p.sendMessage("Equip an elytra and rockets, then chase the bot.");
        }
        plugin.data().forget(b.entity.getUniqueId());
        b.entity.teleport(at);
        if (b.flying) b.entity.setGliding(true);
        p.closeInventory();
    }

    public void tick() {
        for (Bot b : bots.values()) {
            if (!b.entity.isValid()) continue;
            if (b.flying) fly(b);
            plugin.data().record(b.entity);
        }
    }

    private void fly(Bot b) {
        if (b.ticks++ % 100 == 0) {
            double a = random.nextDouble() * Math.PI * 2;
            b.dir = new Vector(Math.cos(a) * 0.45, (random.nextDouble() - 0.5) * 0.2,
                    Math.sin(a) * 0.45);
            b.entity.getWorld().playSound(b.entity.getLocation(),
                    Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1f, 1f);
        }
        Location next = b.entity.getLocation().add(b.dir);
        // stay inside a 15 x 15 area
        if (Math.abs(next.getX() - b.center.getX()) > 7.5) b.dir.setX(-b.dir.getX());
        if (Math.abs(next.getZ() - b.center.getZ()) > 7.5) b.dir.setZ(-b.dir.getZ());
        if (Math.abs(next.getY() - b.center.getY()) > 3) b.dir.setY(-b.dir.getY());
        next = b.entity.getLocation().add(b.dir);
        next.setDirection(b.dir);
        b.entity.setGliding(true);
        b.entity.teleport(next);
        next.getWorld().spawnParticle(Particle.FIREWORK, next, 3, 0.1, 0.1, 0.1, 0);
    }

    @EventHandler
    public void onGlide(EntityToggleGlideEvent e) {
        if (isBot(e.getEntity()) && !e.isGliding()) e.setCancelled(true);
    }

    // hurt animation without dying; runs after the checks
    @EventHandler(priority = EventPriority.HIGH)
    public void onDamage(EntityDamageEvent e) {
        if (isBot(e.getEntity())) e.setDamage(0);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) { remove(e.getPlayer().getUniqueId()); }

    private void remove(UUID owner) {
        Bot b = bots.remove(owner);
        if (b == null) return;
        plugin.data().forget(b.entity.getUniqueId());
        b.entity.remove();
    }

    public void removeAll() {
        new ArrayList<>(bots.keySet()).forEach(this::remove);
    }
}

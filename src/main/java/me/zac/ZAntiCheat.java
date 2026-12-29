package me.zac;

import me.zac.checks.*;
import me.zac.core.*;
import me.zac.test.TestManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.List;

public final class ZAntiCheat extends JavaPlugin {
    private DataManager data;
    private Alerts alerts;
    private TestManager tests;
    private ElytraTargetCheck elytraTarget;
    private List<Check> checks;

    @Override
    public void onEnable() {
        data = new DataManager(this);
        alerts = new Alerts();
        tests = new TestManager(this);
        elytraTarget = new ElytraTargetCheck(this);
        checks = List.of(
                new HitBoxCheck(this), new ReachCheck(this), new TriggerBotCheck(this),
                new AimAssistCheck(this), new AimbotCheck(this), new KillauraCheck(this),
                new AutoClickerCheck(this), new MovementCheck(this), new ScaffoldCheck(this),
                new BlockInteractionCheck(this), elytraTarget, new ElytraExploitCheck(this),
                new ProtocolCheck(this), new InventoryCheck(this), new BanEvasionCheck(this));

        var pm = getServer().getPluginManager();
        pm.registerEvents(data, this);
        pm.registerEvents(tests, this);
        pm.registerEvents(new CombatListener(this), this);
        checks.forEach(c -> pm.registerEvents(c, this));

        getCommand("alertac").setExecutor(alerts);
        getCommand("actesting").setExecutor(tests);
        getCommand("actestexit").setExecutor(tests);

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            tests.tick();
            for (Player p : Bukkit.getOnlinePlayers()) {
                data.tick(p);
                elytraTarget.tick(p);
            }
        }, 1L, 1L);
    }

    @Override
    public void onDisable() {
        if (tests != null) tests.removeAll();
    }

    public DataManager data() { return data; }
    public Alerts alerts() { return alerts; }
    public TestManager tests() { return tests; }
    public List<Check> checks() { return checks; }
}

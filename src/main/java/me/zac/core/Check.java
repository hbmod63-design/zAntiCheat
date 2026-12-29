package me.zac.core;

import me.zac.ZAntiCheat;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

public abstract class Check implements Listener {
    protected final ZAntiCheat plugin;
    public final String name, from, to;

    protected Check(ZAntiCheat plugin, String name, String from, String to) {
        this.plugin = plugin;
        this.name = name;
        this.from = from;
        this.to = to;
    }

    protected boolean flag(Player p, String detail) {
        return plugin.alerts().send(this, p, detail);
    }
}

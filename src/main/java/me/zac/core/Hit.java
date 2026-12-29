package me.zac.core;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public record Hit(Player attacker, LivingEntity target, PlayerData data, int tick) {}

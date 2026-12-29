package me.zac.core;

public interface CombatCheck {
    /** Return true to cancel the hit. */
    boolean onHit(Hit hit);
}

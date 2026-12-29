package me.zac.core;

import org.bukkit.util.Vector;
import java.util.*;

public class PlayerData {
    public Vector prevDirection;
    public float yawDelta;
    public int rotationTick, exemptUntil, lastHitTick = -100;
    public UUID crosshair, lastTarget;
    public int crosshairSince;

    public int triggerStreak, snapCount, speedBuffer, airTicks;
    public final Deque<Double> aimErrors = new ArrayDeque<>();
    public final Deque<Long> clicks = new ArrayDeque<>();

    public UUID etTarget;
    public int etLock, etRotation, etMovement, etPrediction, etRangeSince = -1, etFlags;
    public long etLastFlag;
}

package nadiendev.umc.mutants.bosses.common;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;

/**
 * The attack animation of a boss, synced like the animations of Mutant Monsters: the server picks an animation id and
 * both sides count its ticks. The synced value packs the id with a play counter, so playing the same id twice restarts it.
 */
public final class BossAnimation {

    public static final int NONE = 0;

    private final Entity entity;
    private final EntityDataAccessor<Integer> key;
    private int lastValue;
    private int tick;

    public BossAnimation(Entity entity, EntityDataAccessor<Integer> key) {
        this.entity = entity;
        this.key = key;
    }

    /** The id of the playing animation, {@link #NONE} when idle. */
    public int id() {
        return this.entity.getEntityData().get(this.key) & 0xFF;
    }

    public boolean is(int id) {
        return this.id() == id;
    }

    public boolean isIdle() {
        return this.id() == NONE;
    }

    /** Ticks since the playing animation started. */
    public int tick() {
        return this.tick;
    }

    /** Ticks since the animation started, with the partial tick, for models. */
    public float time(float partialTick) {
        return this.isIdle() ? 0.0F : this.tick + partialTick;
    }

    /** Starts {@code id} on the server. */
    public void play(int id) {
        int value = this.entity.getEntityData().get(this.key);
        int next = ((value >>> 8) + 1 & 0xFFFF) << 8 | id & 0xFF;
        this.entity.getEntityData().set(this.key, next);
        this.lastValue = next;
        this.tick = 0;
    }

    public void stop() {
        if (!this.isIdle()) {
            this.play(NONE);
        }
    }

    /** Counts the ticks; called every tick on both sides. */
    public void update() {
        int value = this.entity.getEntityData().get(this.key);
        if (value != this.lastValue) {
            this.lastValue = value;
            this.tick = 0;
        } else if ((value & 0xFF) != NONE) {
            this.tick++;
        }
    }
}

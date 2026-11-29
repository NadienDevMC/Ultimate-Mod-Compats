package nadiendev.umc.mutants.ultimatebosses.entity;

/** The Mutant Monsters style moves every mutant boss has, plus the cast of its twist. Synced to clients by entity event. */
public enum MutantMove {
    /** Both fists into the ground, then a seismic wave toward the target. */
    SLAM(24, 11, 120),
    /** Grabs the target, lifts it and throws it away. */
    THROW(22, 6, 160),
    /** A long roar that pushes back and weakens everything around. */
    ROAR(40, 8, 420),
    /** The boss' own mutant twist. */
    CAST(20, 10, 0);

    /** The first entity event id; each move uses {@code EVENT_BASE + ordinal}. */
    public static final byte EVENT_BASE = 90;

    private final int duration;
    private final int hitTick;
    private final int cooldown;

    MutantMove(int duration, int hitTick, int cooldown) {
        this.duration = duration;
        this.hitTick = hitTick;
        this.cooldown = cooldown;
    }

    public int duration() {
        return duration;
    }

    /** The tick of the move where it lands. */
    public int hitTick() {
        return hitTick;
    }

    public int cooldown() {
        return cooldown;
    }

    public byte event() {
        return (byte) (EVENT_BASE + ordinal());
    }

    public static MutantMove fromEvent(byte id) {
        int index = id - EVENT_BASE;
        return index >= 0 && index < values().length ? values()[index] : null;
    }
}

package nadiendev.umc.mutants.endgame.creatures.item;

/**
 * Revenant Totem (Mutant Zombie): a totem that does not break. From anywhere in the inventory it brings you back from
 * a lethal blow (not from the void or /kill): 8 health, Regeneration II, Absorption II, Fire Resistance and Strength.
 * Five minutes of cooldown and one charge of durability per revival. The revival itself is in the events; a vanilla
 * totem in your hand is used first.
 */
public class RevenantTotemItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 6000;

    public RevenantTotemItem(Properties properties) {
        super(properties);
    }
}

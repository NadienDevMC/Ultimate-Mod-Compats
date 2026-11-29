package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** A tier above netherite for the mutant weapons: mines like netherite, repaired with netherite ingots. */
public record EndgameTier(int uses, float speed, float damageBonus, int enchantment) implements Tier {

    public static final EndgameTier CLEAVER = new EndgameTier(2800, 9.0F, 5.0F, 18);
    public static final EndgameTier FROST = new EndgameTier(2400, 9.0F, 5.0F, 16);
    public static final EndgameTier TUSK = new EndgameTier(2600, 10.0F, 5.0F, 15);

    @Override
    public int getUses() {
        return this.uses;
    }

    @Override
    public float getSpeed() {
        return this.speed;
    }

    @Override
    public float getAttackDamageBonus() {
        return this.damageBonus;
    }

    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
    }

    @Override
    public int getEnchantmentValue() {
        return this.enchantment;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.NETHERITE_INGOT);
    }
}

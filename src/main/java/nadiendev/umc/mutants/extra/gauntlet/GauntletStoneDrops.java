package nadiendev.umc.mutants.extra.gauntlet;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * The Infinity Stones are not crafted: mutants drop them, only when a player took part in the kill (like
 * {@code killed_by_player}). The drops are added on {@link LivingDropsEvent}, which only fires on a real death with
 * drops, so the Mutant Zombie (Mutant Monsters), which can get up again, only drops on its final death. The table works
 * by entity id, so mutants of a mod that is not installed are simply never seen.
 */
public final class GauntletStoneDrops {

    /** Chance of every stone drop: 0.1% per kill by a player. */
    static final float CHANCE = nadiendev.umc.mutants.MutantsRegistry.SPECIAL_DROP_CHANCE;

    /** Entity id -> {stone index in GauntletItems.STONES, chance}. */
    private static final Map<ResourceLocation, float[]> DROPS = new HashMap<>();

    static {
        add("soul", CHANCE, "umc:mutant_wither");
        add("time", CHANCE, "umc:mutant_ender_dragon");
        add("reality", CHANCE, "mutantmonsters:mutant_zombie");
        add("power", CHANCE, "umc:mutant_warden");
        add("space", CHANCE, "mutantmonsters:mutant_enderman", "umc:mutant_shulker", "umc:mutant_drowned", "umc:mutant_husk",
                "umc:mutant_frozen_zombie", "umc:mutant_jungle_zombie");
        add("mind", CHANCE, "mutantmonsters:mutant_skeleton", "mutantmonsters:mutant_creeper", "mutantmonsters:mutant_snow_golem",
                "umc:mutant_wither_skeleton", "umc:mutant_blaze", "umc:mutant_spider", "umc:mutant_hoglin", "umc:mutant_ravager",
                "umc:mutant_iron_golem", "umc:mutant_wolf", "umc:mutant_axolotl", "umc:mutant_cat", "umc:mutant_bat");
    }

    private GauntletStoneDrops() {
    }

    private static void add(String stone, float chance, String... entities) {
        int index = java.util.Arrays.asList(GauntletItems.STONES).indexOf(stone);
        for (String entity : entities) {
            DROPS.put(ResourceLocation.parse(entity), new float[]{index, chance});
        }
    }

    static void register(IEventBus bus) {
        bus.addListener(GauntletStoneDrops::onDrops);
    }

    private static void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) {
            return;
        }
        float[] drop = DROPS.get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        if (drop == null || !(event.getSource().getEntity() instanceof Player || entity.getKillCredit() instanceof Player)) {
            return;
        }
        if (drop[1] < 1.0F && entity.getRandom().nextFloat() >= drop[1]) {
            return;
        }
        ItemStack stone = new ItemStack(GauntletItems.STONE_ITEMS.get((int) drop[0]).get());
        event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5, entity.getZ(), stone));
    }
}

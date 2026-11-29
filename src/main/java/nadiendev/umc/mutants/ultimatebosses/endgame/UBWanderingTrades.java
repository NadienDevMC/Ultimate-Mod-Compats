package nadiendev.umc.mutants.ultimatebosses.endgame;

import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import nadiendev.umc.mutants.ultimatebosses.MutantUltimateBosses;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/**
 * The Thunder Deal Mace is not crafted: the Wandering Trader sells it, as a rare trade, for the Mutant Pikachu Empresario
 * Core and 32 emeralds (one per trader, no villager experience). Registered with the Ultimate Bosses mutants.
 */
public final class UBWanderingTrades {

    private UBWanderingTrades() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(UBWanderingTrades::onWandererTrades);
    }

    private static void onWandererTrades(WandererTradesEvent event) {
        event.getRareTrades().add(new BasicItemListing(
                new ItemStack(MutantUltimateBosses.CORES.get(MutantUBProfile.PIKACHU_EMPRESARIO).get()),
                new ItemStack(Items.EMERALD, 32),
                new ItemStack(UBEndgame.get(UBEndgameSpec.PIKACHU_EMPRESARIO)),
                1, 0, 0.0F));
    }
}

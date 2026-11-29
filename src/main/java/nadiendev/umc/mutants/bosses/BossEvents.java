package nadiendev.umc.mutants.bosses;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Game events of the mutant boss items that do not need Twilight Forest. */
public final class BossEvents {

    /** How long the End Hydra armor needs before it can save its wearer again: five minutes. */
    public static final int HYDRA_ARMOR_COOLDOWN = 6000;

    private BossEvents() {
    }

    /** The full End Hydra armor cheats death once every five minutes and gives back half of the health. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !wearsFullHydraArmor(player)) {
            return;
        }
        Item chest = BossRegistry.END_HYDRA_CHESTPLATE.get();
        if (player.getCooldowns().isOnCooldown(chest)) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth() * 0.5F);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
        player.getCooldowns().addCooldown(chest, HYDRA_ARMOR_COOLDOWN);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.0F, 1.4F);
        if (player.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.DRAGON_BREATH, player.getX(), player.getY() + 1, player.getZ(), 80, 0.6, 1.0, 0.6, 0.05);
        }
    }

    public static boolean wearsFullHydraArmor(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(BossRegistry.END_HYDRA_HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(BossRegistry.END_HYDRA_CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(BossRegistry.END_HYDRA_LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(BossRegistry.END_HYDRA_BOOTS.get());
    }
}

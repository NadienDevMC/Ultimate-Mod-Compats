package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Lifebloom Charm (Mutant Axolotl), works from anywhere in the inventory. In water it gives Water Breathing, Dolphin's
 * Grace and a slow Regeneration. When your health drops below 30% you play dead like the axolotl: a burst of
 * Regeneration III, Resistance and invisibility, and every mob hunting you loses track of you. Three minutes of
 * cooldown, one charge of durability per rescue.
 */
public class LifebloomCharmItem extends EndgameAbilityItem {

    public static final int PLAY_DEAD_COOLDOWN = 3600;

    public LifebloomCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player) || !player.isAlive()) {
            return;
        }
        if (level.getGameTime() % 20 == 0 && player.isInWaterOrBubble()) {
            refresh(player, MobEffects.WATER_BREATHING, 0, 220);
            refresh(player, MobEffects.DOLPHINS_GRACE, 0, 60);
            refresh(player, MobEffects.REGENERATION, 0, 100);
        }
        if (player.getHealth() <= player.getMaxHealth() * 0.3F && !player.getCooldowns().isOnCooldown(this)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 2));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80, 0));
            for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0), m -> m.getTarget() == player)) {
                mob.setTarget(null);
                mob.setLastHurtByMob(null);
            }
            server.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.5, 0.5, 0.5, 0.1);
            server.sendParticles(ParticleTypes.BUBBLE_POP, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.6, 0.8, 0.6, 0.05);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.AXOLOTL_HURT, SoundSource.PLAYERS, 1.0F, 0.6F);
            EndgamePowers.spend(player, stack, null, PLAY_DEAD_COOLDOWN, 1);
        }
    }

    private static void refresh(Player player, Holder<MobEffect> effect, int amplifier, int duration) {
        MobEffectInstance current = player.getEffect(effect);
        if (current == null || current.getAmplifier() <= amplifier && current.getDuration() < duration - 40) {
            player.addEffect(new MobEffectInstance(effect, duration, amplifier, true, false, true));
        }
    }
}

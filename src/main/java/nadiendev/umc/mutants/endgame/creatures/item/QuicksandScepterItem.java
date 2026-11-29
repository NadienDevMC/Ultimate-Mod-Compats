package nadiendev.umc.mutants.endgame.creatures.item;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Quicksand Scepter (Mutant Husk): right click turns the ground where you aim (up to 24 blocks) into quicksand for a
 * moment: every foe within 4.5 blocks is dragged down, crushed and can barely move.
 */
public class QuicksandScepterItem extends EndgameAbilityItem {

    public static final int COOLDOWN = 320;
    private static final double RADIUS = 4.5;

    public QuicksandScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = EndgamePowers.aim(player, 24.0);
        if (hit.getType() == HitResult.Type.MISS) {
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            Vec3 center = hit.getLocation();
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(RADIUS, 3.0, RADIUS),
                    e -> EndgamePowers.isFoe(player, e) && e.position().distanceToSqr(center) <= RADIUS * RADIUS + 4.0)) {
                target.hurt(player.damageSources().playerAttack(player), 6.0F);
                target.setDeltaMovement(target.getDeltaMovement().multiply(0.2, 1.0, 0.2).add(0.0, -0.6, 0.0));
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3), player);
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1), player);
            }
            BlockParticleOption sand = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
            for (int ring = 1; ring <= 4; ring++) {
                server.sendParticles(sand, center.x, center.y + 0.1, center.z, 30 * ring, ring, 0.1, ring, 0.05);
            }
            server.sendParticles(ParticleTypes.CLOUD,
                    center.x, center.y + 0.3, center.z, 20, RADIUS * 0.5, 0.2, RADIUS * 0.5, 0.01);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 2.0F, 0.5F);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.HUSK_CONVERTED_TO_ZOMBIE, SoundSource.PLAYERS, 0.8F, 0.5F);
            EndgamePowers.spend(player, stack, hand, COOLDOWN, 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}

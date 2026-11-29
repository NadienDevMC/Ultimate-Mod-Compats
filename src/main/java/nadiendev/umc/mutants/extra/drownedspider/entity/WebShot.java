package nadiendev.umc.mutants.extra.drownedspider.entity;

import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.extra.drownedspider.DrownedSpiderTypes;
import nadiendev.umc.mutants.extra.drownedspider.block.DecayingWebBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * A ball of sticky web. A creature it hits takes a little damage, is slowed and poisoned, and a decaying web is spun
 * where it stands; a block it hits gets a decaying web in front of it. Shot by the Mutant Spider (webs only when
 * mobGriefing is on) and by the Broodweaver Spinneret (stronger, and it never hurts players, pets or allies).
 */
public class WebShot extends ThrowableItemProjectile {

    public WebShot(EntityType<? extends WebShot> type, Level level) {
        super(type, level);
    }

    public WebShot(Level level, LivingEntity shooter) {
        super(DrownedSpiderTypes.WEB_SHOT.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.COBWEB;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.012;
    }

    private boolean fromPlayer() {
        return this.getOwner() instanceof Player;
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner instanceof Player player) {
            return EndgamePowers.isFoe(player, target);
        }
        // The spider never webs itself or another spider.
        return !(target instanceof MutantSpider) && !(target instanceof net.minecraft.world.entity.monster.Spider);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();
        boolean player = this.fromPlayer();
        target.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity living ? living : null), player ? 7.0F : 4.0F);
        if (target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, player ? 3 : 2), owner);
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, player ? 1 : 0), owner);
        }
        if (this.maySpin()) {
            DecayingWebBlock.spin(this.level(), target.blockPosition());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (this.maySpin()) {
            BlockPos pos = result.getBlockPos().relative(result.getDirection());
            DecayingWebBlock.spin(this.level(), pos);
        }
    }

    private boolean maySpin() {
        return this.fromPlayer() || this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.COBWEB)),
                    this.getX(), this.getY(), this.getZ(), 10, 0.2, 0.2, 0.2, 0.08);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 0.8F, 0.6F);
            this.discard();
        }
    }
}

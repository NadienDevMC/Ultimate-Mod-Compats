package nadiendev.umc.mutants.bosses.twilight.item;

import java.util.List;
import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.bosses.twilight.TwilightBosses;
import nadiendev.umc.mutants.bosses.twilight.entity.CarminiteGrenade;
import nadiendev.umc.mutants.bosses.twilight.entity.ThrownMjolnir;
import nadiendev.umc.mutants.replacement.MutantReplacement;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import twilightforest.entity.monster.LoyalZombie;
import twilightforest.init.TFEntities;

/** The weapons and tools dropped by the Twilight Forest mutant bosses. Their tooltips read {@code <item key>.desc}. */
public final class TwilightBossItems {

    private TwilightBossItems() {
    }

    static void describe(Item item, List<Component> tooltip) {
        tooltip.add(Component.translatable(item.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
    }

    /** Mutant Naga Fang: a longsword whose every hit in a row adds speed and damage (handled in TwilightEvents). */
    public static class NagaFang extends SwordItem {
        public NagaFang(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /**
     * Scepter of the Mutant Legion: hold use to drain life from what you look at with a beam; sneak and use to raise two
     * mutated undead bodyguards (loyal zombies of Twilight Forest made much stronger).
     */
    public static class LegionScepter extends Item {
        public LegionScepter(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.isShiftKeyDown()) {
                if (level instanceof ServerLevel server) {
                    for (int i = 0; i < 2; i++) {
                        LoyalZombie guard = TFEntities.LOYAL_ZOMBIE.get().create(server);
                        if (guard == null) {
                            continue;
                        }
                        Vec3 at = player.position().add(player.getRandom().nextGaussian() * 1.5, 0, player.getRandom().nextGaussian() * 1.5);
                        guard.moveTo(at.x, player.getY(), at.z, player.getYRot(), 0);
                        MutantReplacement.markRolled(guard);
                        guard.finalizeSpawn(server, server.getCurrentDifficultyAt(guard.blockPosition()), MobSpawnType.MOB_SUMMONED, null);
                        guard.setTame(true, false);
                        guard.setOwnerUUID(player.getUUID());
                        guard.setCustomName(Component.translatable("entity.umc.mutant_bodyguard"));
                        guard.getAttribute(Attributes.MAX_HEALTH).setBaseValue(60.0);
                        guard.setHealth(60.0F);
                        guard.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 2));
                        guard.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 1));
                        guard.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1));
                        server.addFreshEntity(guard);
                        server.sendParticles(ParticleTypes.SOUL, at.x, player.getY() + 1, at.z, 20, 0.4, 0.8, 0.4, 0.05);
                    }
                    level.playSound(null, player.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 1.0F, 0.6F);
                    stack.hurtAndBreak(10, player, LivingEntity.getSlotForHand(hand));
                }
                player.getCooldowns().addCooldown(this, 600);
                return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        @Override
        public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
            if (level.isClientSide || remaining % 5 != 0) {
                return;
            }
            Vec3 eye = user.getEyePosition();
            Vec3 end = eye.add(user.getLookAngle().scale(20.0));
            EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(level, user, eye, end,
                    user.getBoundingBox().expandTowards(user.getLookAngle().scale(20.0)).inflate(1.0), e -> e instanceof LivingEntity && e.isAlive());
            if (hit == null) {
                return;
            }
            LivingEntity victim = (LivingEntity) hit.getEntity();
            BossFx.line(level, new DustParticleOptions(new Vector3f(0.6F, 0.0F, 0.1F), 1.2F), eye.subtract(0, 0.3, 0), victim.position().add(0, 1, 0), 0.5);
            if (victim.hurt(level.damageSources().indirectMagic(user, user), 3.0F)) {
                user.heal(1.5F);
                stack.hurtAndBreak(1, user, EquipmentSlot.MAINHAND);
            }
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 72000;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.BOW;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** Minoshroom Seismic Axe: use on the ground to slam it, a shockwave that launches enemies. Sneak to strip logs. */
    public static class SeismicAxe extends AxeItem {
        public SeismicAxe(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            Player player = context.getPlayer();
            if (player == null || player.isShiftKeyDown()) {
                return super.useOn(context);
            }
            Level level = context.getLevel();
            if (!level.isClientSide) {
                for (LivingEntity victim : BossFx.victims(player, player.position(), 6.0)) {
                    if (victim instanceof Player other && !player.canHarmPlayer(other)) {
                        continue;
                    }
                    if (victim.hurt(level.damageSources().playerAttack(player), 9.0F)) {
                        Vec3 push = victim.position().subtract(player.position()).normalize();
                        victim.push(push.x * 0.8, 1.1, push.z * 0.8);
                        victim.hurtMarked = true;
                    }
                }
                BossFx.groundRing(level, player.position(), 3.0);
                BossFx.groundRing(level, player.position(), 5.5);
                ((ServerLevel) level).sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, player.getX(), player.getY() + 0.5, player.getZ(), 40, 3, 0.3, 3, 0);
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
                context.getItemInHand().hurtAndBreak(3, player, LivingEntity.getSlotForHand(context.getHand()));
            }
            player.getCooldowns().addCooldown(this, 60);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** Mutant Hydra Meat: never runs out. Every bite feeds and gives Regeneration III, then it needs a minute to grow back. */
    public static class HydraMeat extends Item {
        public HydraMeat(Properties properties) {
            super(properties);
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            super.finishUsingItem(stack.copy(), level, entity);
            if (!level.isClientSide) {
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 2));
            }
            if (entity instanceof Player player) {
                player.getCooldowns().addCooldown(this, 1200);
            }
            return stack;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** Nine-Maw Bow: needs no arrows; every shot is a fan of five to nine burning arrows, more the longer it is drawn. */
    public static class NineMawBow extends BowItem {
        public NineMawBow(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }

        @Override
        public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
            int charge = this.getUseDuration(stack, user) - timeLeft;
            float power = getPowerForTime(charge);
            if (power < 0.3F || !(user instanceof Player player)) {
                return;
            }
            if (!level.isClientSide) {
                int arrows = 5 + Math.round(power * 4);
                for (int i = 0; i < arrows; i++) {
                    float spread = (i - (arrows - 1) / 2.0F) * 5.0F;
                    Arrow arrow = new Arrow(level, player, new ItemStack(Items.ARROW), stack);
                    arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + spread, 0.0F, power * 3.0F, 1.0F);
                    arrow.igniteForSeconds(100);
                    arrow.setCritArrow(power >= 1.0F);
                    arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
                    level.addFreshEntity(arrow);
                }
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.7F + power * 0.3F);
            level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6F, 1.2F);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** Carminite Cannon: fires red energy grenades that burst without breaking blocks. */
    public static class CarminiteCannon extends Item {
        public CarminiteCannon(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                CarminiteGrenade grenade = new CarminiteGrenade(TwilightBosses.CARMINITE_GRENADE.get(), player, level);
                grenade.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.6F, 0.5F);
                level.addFreshEntity(grenade);
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
            }
            level.playSound(null, player.blockPosition(), SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 0.8F, 1.4F);
            player.getCooldowns().addCooldown(this, 25);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** Mutant Mjölnir: a heavy hammer. Hold use and release to throw it: it comes back and chains lightning. */
    public static class Mjolnir extends SwordItem {
        public Mjolnir(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }

        @Override
        public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
            if (!(user instanceof Player player) || this.getUseDuration(stack, user) - timeLeft < 10) {
                return;
            }
            if (!level.isClientSide) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
                ThrownMjolnir.shoot(player, stack, player.getLookAngle(), 20.0, 14.0F, true);
                if (!player.getAbilities().instabuild) {
                    player.getInventory().removeItem(stack);
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.6F);
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 72000;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.SPEAR;
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }
}

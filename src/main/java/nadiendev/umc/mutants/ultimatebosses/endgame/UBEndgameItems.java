package nadiendev.umc.mutants.ultimatebosses.endgame;

import java.util.List;
import javax.annotation.Nullable;
import nadiendev.umc.mutants.bosses.common.BossFx;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The end-game items crafted from the cores of the mutant Ultimate Bosses bosses. Each one takes the identity of its
 * boss. Passive and on-hit powers live in {@link UBEndgameEvents}; the tooltips read {@code <item key>.desc} and
 * {@code <item key>.desc2}.
 */
public final class UBEndgameItems {

    private UBEndgameItems() {
    }

    static void describe(Item item, List<Component> tooltip) {
        tooltip.add(Component.translatable(item.getDescriptionId() + ".desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(item.getDescriptionId() + ".desc2").withStyle(ChatFormatting.DARK_AQUA));
    }

    /** The first living entity on the line of sight within {@code range}, stopped by blocks. */
    @Nullable
    static LivingEntity lookTarget(Player player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eye.add(look.scale(range));
        BlockHitResult block = player.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }
        AABB box = player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eye, end, box,
                e -> e instanceof LivingEntity living && BossFx.canHit(player, living));
        return hit != null ? (LivingEntity) hit.getEntity() : null;
    }

    /** Hostile creatures (and creatures hunting the player) around {@code player}. */
    static List<LivingEntity> enemies(Player player, double radius) {
        return BossFx.victims(player, player.position(), radius).stream()
                .filter(e -> e instanceof Enemy || (e instanceof Mob mob && mob.getTarget() == player)
                        || (e instanceof Player other && player.canHarmPlayer(other)))
                .toList();
    }

    static void effect(LivingEntity target, Holder<MobEffect> effect, int ticks, int amplifier, Entity source) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier), source);
    }

    /** Base of the charms and staffs: a single item with durability, repaired with netherite ingots. */
    public static class Charm extends Item {
        public Charm(Properties properties) {
            super(properties);
        }

        @Override
        public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
            return repair.is(Items.NETHERITE_INGOT);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }

        /** Spends durability and starts the cooldown after a successful use. */
        protected InteractionResultHolder<ItemStack> used(Player player, InteractionHand hand, int damage, int cooldown) {
            ItemStack stack = player.getItemInHand(hand);
            stack.hurtAndBreak(damage, player, LivingEntity.getSlotForHand(hand));
            player.getCooldowns().addCooldown(this, cooldown);
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(stack, player.level().isClientSide);
        }
    }

    /** An armor piece whose power lives in {@link UBEndgameEvents}. */
    public static class Armor extends ArmorItem {
        public Armor(Holder<ArmorMaterial> material, Type type, Properties properties) {
            super(material, type, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    /** A sword-like weapon with a described power. */
    public static class Weapon extends SwordItem {
        public Weapon(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    // ---------------------------------------------------------------- Chill

    /**
     * Chill Toxin Flask (El Chico Chill de Cojones: poison, slowness, toxic clouds). Use to drop a toxic cloud where you
     * look; while held, poison cannot touch you.
     */
    public static class ChillToxinFlask extends Charm {
        public ChillToxinFlask(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!level.isClientSide) {
                Vec3 eye = player.getEyePosition();
                Vec3 end = eye.add(player.getLookAngle().scale(20.0));
                BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                LivingEntity target = lookTarget(player, 20.0);
                Vec3 at = target != null ? target.position() : hit.getLocation();
                AreaEffectCloud cloud = new AreaEffectCloud(level, at.x, BossFx.groundY(level, at, 6), at.z);
                cloud.setOwner(player);
                cloud.setRadius(4.0F);
                cloud.setRadiusPerTick(-0.01F);
                cloud.setDuration(160);
                cloud.setWaitTime(0);
                cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                cloud.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                level.addFreshEntity(cloud);
                level.playSound(null, at.x, at.y, at.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.PLAYERS, 1.0F, 0.7F);
            }
            return used(player, hand, 1, 240);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            if (!level.isClientSide && entity instanceof Player player && entity.tickCount % 10 == 0
                    && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)) {
                player.removeEffect(MobEffects.POISON);
            }
        }
    }

    // ---------------------------------------------------------------- Miguel

    /** Horn of the Dark Roar (Pana Miguel: blindness, nausea, darkness roar). Use to roar at every enemy around you. */
    public static class DarkRoarHorn extends Charm {
        public DarkRoarHorn(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!level.isClientSide) {
                for (LivingEntity target : enemies(player, 10.0)) {
                    effect(target, MobEffects.DARKNESS, 160, 0, player);
                    effect(target, MobEffects.BLINDNESS, 100, 0, player);
                    effect(target, MobEffects.CONFUSION, 160, 1, player);
                    effect(target, MobEffects.WEAKNESS, 160, 0, player);
                    Vec3 push = target.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.2);
                    target.push(push.x, 0.35, push.z);
                    target.hurtMarked = true;
                }
                ((ServerLevel) level).sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 3.0, 0.8, 3.0, 0.02);
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 1.2F, 0.9F);
            }
            return used(player, hand, 1, 600);
        }
    }

    // ---------------------------------------------------------------- Pikachu Empresario

    /**
     * Thunder Deal Mace (Pikachu Empresario: every boss effect, thunder deals, gold and emeralds). A heavy mace; use to
     * close a deal: pay one emerald and lightning strikes up to four enemies with every effect of the boss.
     */
    public static class ThunderDealMace extends Weapon {
        /** The thrown hammer entity belongs to the Twilight Forest mutants, so throwing needs Twilight Forest. */
        private static final boolean THROWABLE = net.neoforged.fml.ModList.get().isLoaded("twilightforest");

        public ThunderDealMace(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (THROWABLE) {
                player.startUsingItem(hand);
                return InteractionResultHolder.consume(player.getItemInHand(hand));
            }
            return emeraldStrike(level, player, hand);
        }

        /** The old power, kept for when Twilight Forest (and so the thrown hammer) is not installed. */
        private InteractionResultHolder<ItemStack> emeraldStrike(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            List<LivingEntity> targets = enemies(player, 12.0);
            if (targets.isEmpty() || (!player.getAbilities().instabuild && !player.getInventory().hasAnyOf(java.util.Set.of(Items.EMERALD)))) {
                return InteractionResultHolder.fail(stack);
            }
            if (level instanceof ServerLevel server) {
                if (!player.getAbilities().instabuild) {
                    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                        if (player.getInventory().getItem(i).is(Items.EMERALD)) {
                            player.getInventory().getItem(i).shrink(1);
                            break;
                        }
                    }
                }
                int count = 0;
                for (LivingEntity target : targets) {
                    if (count++ >= 4) {
                        break;
                    }
                    BossFx.lightning(server, target.position(), true, player);
                    target.hurt(level.damageSources().indirectMagic(player, player), 12.0F);
                    effect(target, MobEffects.POISON, 100, 0, player);
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, 100, 1, player);
                    effect(target, MobEffects.BLINDNESS, 60, 0, player);
                    effect(target, MobEffects.CONFUSION, 100, 0, player);
                    effect(target, MobEffects.DIG_SLOWDOWN, 100, 1, player);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 0.6F);
                stack.hurtAndBreak(4, player, LivingEntity.getSlotForHand(hand));
            }
            player.getCooldowns().addCooldown(this, 300);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        /** Thrown like Thor's Mutant Mjolnir: hold use, release to throw; it flies back and chains lightning on hit. */
        @Override
        public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
            if (!THROWABLE || !(user instanceof Player player) || this.getUseDuration(stack, user) - timeLeft < 10) {
                return;
            }
            if (!level.isClientSide) {
                stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
                nadiendev.umc.mutants.bosses.twilight.entity.ThrownMjolnir.shoot(player, stack, player.getLookAngle(), 20.0, 14.0F, true);
                if (!player.getAbilities().instabuild) {
                    player.getInventory().removeItem(stack);
                }
            }
            level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 0.6F);
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return THROWABLE ? 72000 : 0;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return THROWABLE ? UseAnim.SPEAR : UseAnim.NONE;
        }
    }

    // ---------------------------------------------------------------- Cult Lovato

    /** Frostsong Staff (The Cult Lovato Boss: sonic boom, frost grip, cherry igloos). Use to fire a freezing sonic boom. */
    public static class FrostsongStaff extends Charm {
        public FrostsongStaff(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                Vec3 eye = player.getEyePosition();
                Vec3 look = player.getLookAngle();
                for (int i = 1; i <= 20; i++) {
                    Vec3 at = eye.add(look.scale(i));
                    server.sendParticles(i % 4 == 0 ? ParticleTypes.SONIC_BOOM : ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                }
                AABB area = player.getBoundingBox().expandTowards(look.scale(20.0)).inflate(2.0);
                for (Entity entity : level.getEntities(player, area, e -> e instanceof LivingEntity living && BossFx.canHit(player, living))) {
                    LivingEntity target = (LivingEntity) entity;
                    Vec3 to = target.position().add(0, target.getBbHeight() / 2, 0).subtract(eye);
                    if (to.length() > 20.0 || to.normalize().dot(look) < 0.96) {
                        continue;
                    }
                    if (target.hurt(level.damageSources().sonicBoom(player), 14.0F)) {
                        target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 120));
                        effect(target, MobEffects.MOVEMENT_SLOWDOWN, 100, 2, player);
                        effect(target, MobEffects.DIG_SLOWDOWN, 100, 1, player);
                    }
                }
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.0F, 1.3F);
            }
            return used(player, hand, 1, 100);
        }
    }

    // ---------------------------------------------------------------- Herobrine Mage

    /**
     * Fang Ring Grimoire (Herobrine Mage: evoker fangs, wither). Use to raise two rings of fangs around you; sneak and use
     * to send a line of fangs where you look.
     */
    public static class FangRingGrimoire extends Charm {
        public FangRingGrimoire(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    float yaw = player.getYRot() * Mth.DEG_TO_RAD;
                    for (int i = 1; i <= 14; i++) {
                        double x = player.getX() - Mth.sin(yaw) * (1.0 + i * 1.1);
                        double z = player.getZ() + Mth.cos(yaw) * (1.0 + i * 1.1);
                        fang(level, player, x, z, player.getYRot() * Mth.DEG_TO_RAD, i);
                    }
                } else {
                    ring(level, player, 2.2, 8, 0);
                    ring(level, player, 4.0, 14, 4);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.0F, 0.8F);
            }
            return used(player, hand, 1, 120);
        }

        private static void ring(Level level, Player player, double radius, int count, int delay) {
            for (int i = 0; i < count; i++) {
                float angle = (float) (i * Math.PI * 2 / count);
                fang(level, player, player.getX() + Mth.cos(angle) * radius, player.getZ() + Mth.sin(angle) * radius, angle, delay);
            }
        }

        private static void fang(Level level, Player player, double x, double z, float yaw, int delay) {
            double y = BossFx.groundY(level, new Vec3(x, player.getY() + 2, z), 6);
            level.addFreshEntity(new EvokerFangs(level, x, y, z, yaw, delay, player));
        }
    }

    // ---------------------------------------------------------------- Herobrine Builder

    /** Builder's Wrecking Hammer (Herobrine Builder: bricks and webs). A pickaxe that breaks 3x3 (UBEndgameEvents). */
    public static class WreckingHammer extends PickaxeItem {
        public WreckingHammer(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    // ---------------------------------------------------------------- Herobrine Warrior

    /** Berserker Greataxe (Herobrine Warrior: berserk). Hits harder the lower your health (UBEndgameEvents). */
    public static class BerserkerGreataxe extends AxeItem {
        public BerserkerGreataxe(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            describe(this, tooltip);
        }
    }

    // ---------------------------------------------------------------- Herobrine Spy

    /**
     * Shadow Cloak of the Spy (Herobrine Spy: shadow cloak, blindness). Use to vanish: invisibility and speed, nearby
     * creatures lose you, and your next melee hit within 10 seconds is a double-damage backstab.
     */
    public static class ShadowCloak extends Charm {
        public static final String BACKSTAB = "umc_shadow_backstab";

        public ShadowCloak(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, false, false, true));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, false, true));
                for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0), m -> m.getTarget() == player)) {
                    mob.setTarget(null);
                    mob.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0), player);
                }
                player.getPersistentData().putLong(BACKSTAB, level.getGameTime() + 200);
                server.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.5, 0.8, 0.5, 0.02);
                level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.0F, 0.8F);
            }
            return used(player, hand, 1, 900);
        }
    }

    // ---------------------------------------------------------------- Herobrine Stalker

    /** Stalker's Ender Fang (Herobrine Stalker: ender stalk). Use to blink behind the creature you look at. */
    public static class StalkerEnderFang extends Weapon {
        public StalkerEnderFang(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            LivingEntity target = lookTarget(player, 24.0);
            if (target == null) {
                return InteractionResultHolder.fail(stack);
            }
            if (level instanceof ServerLevel server) {
                Vec3 behind = target.position().subtract(Vec3.directionFromRotation(0.0F, target.getYRot()).scale(1.6));
                if (!level.noCollision(player, player.getBoundingBox().move(behind.subtract(player.position())))) {
                    behind = target.position().subtract(target.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(1.6));
                }
                server.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.4, 0.8, 0.4, 0.4);
                Vec3 face = target.getEyePosition().subtract(behind.add(0, player.getEyeHeight(), 0));
                float yaw = (float) (Mth.atan2(face.z, face.x) * Mth.RAD_TO_DEG) - 90.0F;
                player.teleportTo(server, behind.x, behind.y, behind.z, java.util.Set.of(), yaw, player.getXRot());
                player.resetFallDistance();
                effect(target, MobEffects.MOVEMENT_SLOWDOWN, 60, 1, player);
                server.sendParticles(ParticleTypes.REVERSE_PORTAL, behind.x, behind.y + 1.0, behind.z, 40, 0.4, 0.8, 0.4, 0.1);
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.7F);
                stack.hurtAndBreak(5, player, LivingEntity.getSlotForHand(hand));
            }
            player.getCooldowns().addCooldown(this, 160);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    // ---------------------------------------------------------------- SrNadien

    /** Pomeca Wither Staff (SrNadien: wither volley, "Mandale pomeca"). Use to fire a volley of three wither skulls. */
    public static class PomecaWitherStaff extends Charm {
        public PomecaWitherStaff(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (!level.isClientSide) {
                for (int i = -1; i <= 1; i++) {
                    Vec3 dir = Vec3.directionFromRotation(player.getXRot(), player.getYRot() + i * 9.0F);
                    TamedSkull skull = new TamedSkull(level, player, dir);
                    skull.setPos(player.getX() + dir.x, player.getEyeY() - 0.2 + dir.y, player.getZ() + dir.z);
                    level.addFreshEntity(skull);
                }
                level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.8F, 1.1F);
            }
            return used(player, hand, 1, 50);
        }
    }

    /** A wither skull fired by a player: it hurts and withers like the Wither's own, but never breaks blocks. */
    static class TamedSkull extends WitherSkull {
        TamedSkull(Level level, LivingEntity owner, Vec3 direction) {
            super(level, owner, direction);
        }

        @Override
        protected void onHit(HitResult result) {
            if (result.getType() == HitResult.Type.ENTITY) {
                this.onHitEntity((EntityHitResult) result);
            } else if (result.getType() == HitResult.Type.BLOCK) {
                this.onHitBlock((BlockHitResult) result);
            }
            if (!this.level().isClientSide) {
                this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.0F, false, Level.ExplosionInteraction.NONE);
                this.discard();
            }
        }
    }

    // ---------------------------------------------------------------- JoanFo

    /**
     * Lucky Roulette Charm (JoanFo: luck, lucky roulette). Luck while carried; use to spin the roulette for a strong
     * buff, sometimes two, rarely a bust.
     */
    public static class LuckyRouletteCharm extends Charm {
        private static final List<Holder<MobEffect>> PRIZES = List.of(MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED,
                MobEffects.REGENERATION, MobEffects.DAMAGE_RESISTANCE, MobEffects.DIG_SPEED, MobEffects.ABSORPTION);

        public LuckyRouletteCharm(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                int roll = player.getRandom().nextInt(100);
                if (roll < 10) {
                    player.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 200, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                    level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1.0F, 1.0F);
                } else {
                    int prizes = roll >= 80 ? 2 : 1;
                    for (int i = 0; i < prizes; i++) {
                        Holder<MobEffect> prize = PRIZES.get(player.getRandom().nextInt(PRIZES.size()));
                        player.addEffect(new MobEffectInstance(prize, 600, prize == MobEffects.ABSORPTION || prize == MobEffects.DIG_SPEED ? 2 : 1));
                    }
                    server.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.6, 0.8, 0.6, 0.0);
                    level.playSound(null, player.blockPosition(), prizes == 2 ? SoundEvents.PLAYER_LEVELUP : SoundEvents.EXPERIENCE_ORB_PICKUP,
                            SoundSource.PLAYERS, 1.0F, 1.2F);
                }
            }
            return used(player, hand, 1, 1200);
        }

        @Override
        public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
            if (!level.isClientSide && entity instanceof Player player && entity.tickCount % 40 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 100, 0, true, false, true));
            }
        }
    }

    // ---------------------------------------------------------------- Goten

    /**
     * Alto Guiso Pot (Goten: stew feast, poison, "Alto guiso"). Eat from it: a full meal that cures harmful effects and
     * gives regeneration, then the stew needs a minute and a half to simmer again.
     */
    public static class AltoGuisoPot extends Charm {
        private static final List<Holder<MobEffect>> CURES = List.of(MobEffects.POISON, MobEffects.WITHER, MobEffects.HUNGER,
                MobEffects.CONFUSION, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.WEAKNESS, MobEffects.DIG_SLOWDOWN, MobEffects.BLINDNESS);

        public AltoGuisoPot(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (entity instanceof Player player) {
                if (!level.isClientSide) {
                    player.getFoodData().eat(8, 1.2F);
                    for (Holder<MobEffect> cure : CURES) {
                        player.removeEffect(cure);
                    }
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                    level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.8F, 0.9F);
                    stack.hurtAndBreak(1, player, player.getUsedItemHand() == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
                }
                player.getCooldowns().addCooldown(this, 1800);
            }
            return stack;
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 32;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.EAT;
        }
    }

    // ---------------------------------------------------------------- Troe

    /**
     * Chrono Amethyst Clock (Troe: slow field, amethyst, clocks). Use to slow time around you: enemies crawl, projectiles
     * nearly stop, and you speed up.
     */
    public static class ChronoClock extends Charm {
        public ChronoClock(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            if (level instanceof ServerLevel server) {
                for (LivingEntity target : enemies(player, 8.0)) {
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, 120, 3, player);
                    effect(target, MobEffects.DIG_SLOWDOWN, 120, 1, player);
                    effect(target, MobEffects.WEAKNESS, 120, 0, player);
                }
                for (Projectile shot : level.getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(8.0), p -> p.getOwner() != player)) {
                    shot.setDeltaMovement(shot.getDeltaMovement().scale(0.15));
                    shot.hurtMarked = true;
                }
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1));
                BossFx.groundRing(level, player.position(), 8.0);
                server.sendParticles(new DustParticleOptions(new Vector3f(0.6F, 0.4F, 0.9F), 1.5F), player.getX(), player.getY() + 1.0,
                        player.getZ(), 60, 4.0, 1.0, 4.0, 0.0);
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 0.5F);
            }
            return used(player, hand, 1, 800);
        }
    }

    // ---------------------------------------------------------------- Mushashi

    /** Haymaker Scythe (Mushashi: haymaker, hay, "Que matas bobo"). Use for a sweeping haymaker that launches enemies. */
    public static class HaymakerScythe extends Weapon {
        public HaymakerScythe(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (level instanceof ServerLevel server) {
                Vec3 look = player.getLookAngle().multiply(1, 0, 1).normalize();
                for (LivingEntity target : BossFx.victims(player, player.position(), 4.5)) {
                    Vec3 to = target.position().subtract(player.position()).multiply(1, 0, 1);
                    if (to.lengthSqr() > 1.0E-4 && to.normalize().dot(look) < 0.4) {
                        continue;
                    }
                    if (target.hurt(level.damageSources().playerAttack(player), 16.0F)) {
                        target.push(look.x * 2.0, 0.9, look.z * 2.0);
                        target.hurtMarked = true;
                        effect(target, MobEffects.UNLUCK, 200, 0, player);
                    }
                }
                Vec3 front = player.position().add(look.scale(2.0));
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, front.x, player.getY() + 1.0, front.z, 3, 1.0, 0.2, 1.0, 0.0);
                level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 0.6F);
                stack.hurtAndBreak(4, player, LivingEntity.getSlotForHand(hand));
            }
            player.getCooldowns().addCooldown(this, 120);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    // ---------------------------------------------------------------- Matheu

    /**
     * Elder Tide Spear (Matheu: elder guardian curse, prismarine, the sea). Hold use to charge an elder guardian beam and
     * release it on the creature you look at; it charges twice as fast in water or rain.
     */
    public static class ElderTideSpear extends Weapon {
        public ElderTideSpear(Tier tier, Properties properties) {
            super(tier, properties);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(player.getItemInHand(hand));
        }

        private static int chargeTime(LivingEntity user) {
            return user.isInWaterOrRain() ? 15 : 30;
        }

        @Override
        public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
            int used = this.getUseDuration(stack, user) - remaining;
            if (level instanceof ServerLevel server && used == chargeTime(user)) {
                server.sendParticles(ParticleTypes.BUBBLE_POP, user.getX(), user.getY() + 1.2, user.getZ(), 20, 0.4, 0.4, 0.4, 0.05);
                level.playSound(null, user.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 0.8F, 1.4F);
            }
        }

        @Override
        public void releaseUsing(ItemStack stack, Level level, LivingEntity user, int timeLeft) {
            int used = this.getUseDuration(stack, user) - timeLeft;
            if (!(user instanceof Player player) || used < chargeTime(user)) {
                return;
            }
            LivingEntity target = lookTarget(player, 24.0);
            if (target == null) {
                return;
            }
            if (level instanceof ServerLevel) {
                BossFx.line(level, ParticleTypes.BUBBLE, player.getEyePosition().subtract(0, 0.3, 0), target.position().add(0, target.getBbHeight() / 2, 0), 0.4);
                if (target.hurt(level.damageSources().indirectMagic(player, player), 18.0F)) {
                    effect(target, MobEffects.DIG_SLOWDOWN, 200, 2, player);
                    effect(target, MobEffects.MOVEMENT_SLOWDOWN, 60, 0, player);
                }
                level.playSound(null, target.blockPosition(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.PLAYERS, 0.8F, 1.2F);
                stack.hurtAndBreak(3, player, player.getUsedItemHand() == InteractionHand.OFF_HAND ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
            }
            player.getCooldowns().addCooldown(this, 80);
        }

        @Override
        public int getUseDuration(ItemStack stack, LivingEntity entity) {
            return 72000;
        }

        @Override
        public UseAnim getUseAnimation(ItemStack stack) {
            return UseAnim.SPEAR;
        }
    }
}

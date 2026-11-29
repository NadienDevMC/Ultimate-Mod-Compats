package nadiendev.umc.mutants.ultimatebosses.endgame;

import nadiendev.umc.mutants.bosses.common.BossFx;
import nadiendev.umc.mutants.ultimatebosses.MutantUltimateBosses;
import nadiendev.umc.mutants.ultimatebosses.entity.MutantUBBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The passive and on-hit powers of the end-game items, (the core drop of the mutant bosses is now a 0.1% loot table drop). */
public final class UBEndgameEvents {

    /** Set while the Wrecking Hammer breaks the blocks around the first one, so those breaks do not chain. */
    private static boolean hammering;

    private UBEndgameEvents() {
    }

    private static boolean holds(Player player, UBEndgameSpec spec) {
        return player.getMainHandItem().is(UBEndgame.get(spec));
    }

    private static boolean wears(LivingEntity entity, EquipmentSlot slot, UBEndgameSpec spec) {
        return entity.getItemBySlot(slot).is(UBEndgame.get(spec));
    }

    /** A melee hit from {@code source}: the attacker hit directly. */
    private static boolean melee(DamageSource source) {
        return source.getEntity() != null && source.getEntity() == source.getDirectEntity() && !source.is(DamageTypeTags.IS_PROJECTILE);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (victim.level().isClientSide) {
            return;
        }

        // Attacker side: the Berserker Greataxe and the Shadow Cloak backstab.
        if (source.getEntity() instanceof Player player && melee(source)) {
            if (holds(player, UBEndgameSpec.HEROBRINE_WARRIOR)) {
                float missing = 1.0F - player.getHealth() / player.getMaxHealth();
                event.setAmount(event.getAmount() * (1.0F + 0.6F * missing));
            }
            long backstab = player.getPersistentData().getLong(UBEndgameItems.ShadowCloak.BACKSTAB);
            if (backstab > player.level().getGameTime()) {
                event.setAmount(event.getAmount() * 2.0F);
                player.getPersistentData().remove(UBEndgameItems.ShadowCloak.BACKSTAB);
                player.removeEffect(MobEffects.INVISIBILITY);
                ((ServerLevel) player.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT,
                        victim.getX(), victim.getY() + victim.getBbHeight() / 2, victim.getZ(), 20, 0.3, 0.3, 0.3, 0.3);
            }
        }

        if (!(victim instanceof Player wearer)) {
            return;
        }

        // Mirror Ward Chestplate: projectiles are reflected to the shooter.
        if (source.is(DamageTypeTags.IS_PROJECTILE) && wears(wearer, EquipmentSlot.CHEST, UBEndgameSpec.CULT_OWNER)) {
            Item chest = UBEndgame.get(UBEndgameSpec.CULT_OWNER);
            if (!wearer.getCooldowns().isOnCooldown(chest)) {
                event.setCanceled(true);
                if (source.getEntity() instanceof LivingEntity shooter && shooter != wearer) {
                    shooter.hurt(wearer.damageSources().thorns(wearer), event.getAmount() * 0.5F);
                    shooter.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1), wearer);
                }
                wearer.getItemBySlot(EquipmentSlot.CHEST).hurtAndBreak(2, wearer, EquipmentSlot.CHEST);
                wearer.getCooldowns().addCooldown(chest, 60);
                wearer.level().playSound(null, wearer.blockPosition(), net.minecraft.sounds.SoundEvents.SHIELD_BLOCK,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.4F);
                return;
            }
        }

        // Cactus Thorn Leggings: no cactus or berry bush damage, and melee attackers are pricked.
        if (wears(wearer, EquipmentSlot.LEGS, UBEndgameSpec.ARRIVEDBOG)) {
            if (source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH)) {
                event.setCanceled(true);
                return;
            }
            if (melee(source) && source.getEntity() instanceof LivingEntity attacker && attacker != wearer) {
                attacker.hurt(wearer.damageSources().thorns(wearer), Math.max(2.0F, event.getAmount() * 0.3F));
                attacker.addEffect(new MobEffectInstance(MobEffects.HUNGER, 100, 1), wearer);
            }
        }

        // Crown of Herobrine: lightning answers whoever hurts you.
        if (wears(wearer, EquipmentSlot.HEAD, UBEndgameSpec.HEROBRINE) && source.getEntity() instanceof LivingEntity attacker
                && attacker != wearer && BossFx.canHit(wearer, attacker)) {
            Item crown = UBEndgame.get(UBEndgameSpec.HEROBRINE);
            if (!wearer.getCooldowns().isOnCooldown(crown)) {
                BossFx.lightning((ServerLevel) wearer.level(), attacker.position(), true, wearer);
                attacker.hurt(wearer.damageSources().indirectMagic(wearer, wearer), 8.0F);
                wearer.getCooldowns().addCooldown(crown, 100);
            }
        }
    }

    /** Crown of Herobrine: night vision, and nearby monsters glow. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 20 != 0 || !wears(player, EquipmentSlot.HEAD, UBEndgameSpec.HEROBRINE)) {
            return;
        }
        MobEffectInstance vision = player.getEffect(MobEffects.NIGHT_VISION);
        if (vision == null || vision.getDuration() < 240) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, true));
        }
        for (LivingEntity monster : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24.0),
                e -> e instanceof Enemy && e.isAlive())) {
            monster.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false), player);
        }
    }

    /** Builder's Wrecking Hammer: breaks 3x3 on the face you mine, unless you sneak. */
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (hammering || !(event.getPlayer() instanceof ServerPlayer player) || player.isShiftKeyDown()
                || !holds(player, UBEndgameSpec.HEROBRINE_BUILDER)) {
            return;
        }
        ItemStack hammer = player.getMainHandItem();
        if (!hammer.isCorrectToolForDrops(event.getState())) {
            return;
        }
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, false);
        Direction.Axis axis = hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK
                ? block.getDirection().getAxis() : Direction.Axis.Y;
        BlockPos center = event.getPos();
        float hardness = event.getState().getDestroySpeed(event.getLevel(), center);
        hammering = true;
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if ((a == 0 && b == 0) || hammer.isEmpty()) {
                        continue;
                    }
                    BlockPos pos = switch (axis) {
                        case X -> center.offset(0, a, b);
                        case Y -> center.offset(a, 0, b);
                        case Z -> center.offset(a, b, 0);
                    };
                    BlockState state = player.level().getBlockState(pos);
                    float speed = state.getDestroySpeed(player.level(), pos);
                    if (state.isAir() || speed < 0 || speed > hardness + 5.0F || !hammer.isCorrectToolForDrops(state)) {
                        continue;
                    }
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            hammering = false;
        }
    }

    // The core used to be forced into the drops here when the loot table missed it; it is now a 0.1% special drop of the
    // loot table, so that safety net was removed (it would have made the core guaranteed again).
}

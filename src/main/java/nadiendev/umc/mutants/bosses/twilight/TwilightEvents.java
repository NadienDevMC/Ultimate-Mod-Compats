package nadiendev.umc.mutants.bosses.twilight;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import twilightforest.init.TFMobEffects;

/** The powers of the Twilight Forest mutant boss items: Naga Fang combos, the Crown of Eternal Winter and the Thunder God Chestplate. */
public final class TwilightEvents {

    private static final String COMBO = "umc_naga_fang_combo";
    private static final String COMBO_TIME = "umc_naga_fang_time";
    private static final int MAX_COMBO = 8;
    private static final int COMBO_WINDOW = 40;

    private TwilightEvents() {
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (event.getSource().is(DamageTypeTags.IS_LIGHTNING) && target.getItemBySlot(EquipmentSlot.CHEST).is(TwilightBosses.THUNDER_GOD_CHESTPLATE.get())) {
            event.setCanceled(true);
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player) || event.getSource().getDirectEntity() != player) {
            return;
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(TwilightBosses.CROWN_OF_ETERNAL_WINTER.get())) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), player);
            target.addEffect(new MobEffectInstance(TFMobEffects.FROSTY, 60, 0), player);
        }
        if (player.getMainHandItem().is(TwilightBosses.MUTANT_NAGA_FANG.get())) {
            CompoundTag data = player.getPersistentData();
            long now = player.level().getGameTime();
            int combo = now - data.getLong(COMBO_TIME) > COMBO_WINDOW ? 0 : data.getInt(COMBO);
            event.setAmount(event.getAmount() + combo * 1.5F);
            combo = Math.min(MAX_COMBO, combo + 1);
            data.putInt(COMBO, combo);
            data.putLong(COMBO_TIME, now);
            setComboSpeed(player, combo);
        }
    }

    /** Each hit in the combo makes the fang swing faster. */
    private static void setComboSpeed(Player player, int combo) {
        AttributeInstance speed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (speed == null) {
            return;
        }
        if (combo <= 0) {
            speed.removeModifier(TwilightBosses.id("naga_fang_combo"));
        } else {
            speed.addOrUpdateTransientModifier(new AttributeModifier(TwilightBosses.id("naga_fang_combo"), 0.12 * combo,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @SubscribeEvent
    public static void onLightning(EntityStruckByLightningEvent event) {
        if (event.getEntity() instanceof LivingEntity living && living.getItemBySlot(EquipmentSlot.CHEST).is(TwilightBosses.THUNDER_GOD_CHESTPLATE.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        if (player.tickCount % 10 == 0) {
            CompoundTag data = player.getPersistentData();
            if (data.getInt(COMBO) > 0 && (player.level().getGameTime() - data.getLong(COMBO_TIME) > COMBO_WINDOW
                    || !player.getMainHandItem().is(TwilightBosses.MUTANT_NAGA_FANG.get()))) {
                data.putInt(COMBO, 0);
                setComboSpeed(player, 0);
            }
        }
        if (player.getItemBySlot(EquipmentSlot.HEAD).is(TwilightBosses.CROWN_OF_ETERNAL_WINTER.get())) {
            player.setTicksFrozen(0);
            if (player.hasEffect(TFMobEffects.FROSTY)) {
                player.removeEffect(TFMobEffects.FROSTY);
            }
            if (player.onGround()) {
                frostWalk(player);
            }
        }
    }

    /** Freezes the water around the feet into frosted ice, like Frost Walker II. */
    private static void frostWalk(Player player) {
        Level level = player.level();
        BlockState frosted = Blocks.FROSTED_ICE.defaultBlockState();
        BlockPos feet = player.blockPosition();
        int radius = 3;
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-radius, -1, -radius), feet.offset(radius, -1, radius))) {
            if (!pos.closerToCenterThan(player.position(), radius)) {
                continue;
            }
            if (!level.getBlockState(pos.above()).isAir()) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state == FrostedIceBlock.meltsInto() && frosted.canSurvive(level, pos) && level.isUnobstructed(frosted, pos, CollisionContext.empty())) {
                level.setBlockAndUpdate(pos, frosted);
                level.scheduleTick(pos, Blocks.FROSTED_ICE, 60 + player.getRandom().nextInt(60));
            }
        }
    }
}

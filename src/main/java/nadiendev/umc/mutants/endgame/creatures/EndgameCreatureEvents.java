package nadiendev.umc.mutants.endgame.creatures;

import java.util.Map;
import java.util.function.Supplier;
import nadiendev.umc.mutants.endgame.creatures.item.EndgamePowers;
import nadiendev.umc.mutants.endgame.creatures.item.FrostbiteGreatswordItem;
import nadiendev.umc.mutants.endgame.creatures.item.RevenantTotemItem;
import nadiendev.umc.mutants.endgame.creatures.item.WitherbaneCleaverItem;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The powers that react to damage (Witherbane Cleaver backstab, Frostbite shatter, Titan Chestplate, Endersoul Crown),
 * the Revenant Totem revival and the special drops of the five mutants of Mutant Monsters.
 */
public final class EndgameCreatureEvents {

    public static final int TITAN_COOLDOWN = 40;
    public static final int CROWN_COOLDOWN = 120;
    public static final float TITAN_CHANCE = 0.25F;
    public static final float CROWN_CHANCE = 0.3F;

    /** The mutants of Mutant Monsters and the special drop each one leaves when a player kills it. */
    private static final Map<ResourceLocation, Supplier<? extends Item>> MUTANT_MONSTERS_DROPS = Map.of(
            ResourceLocation.fromNamespaceAndPath("mutantmonsters", "mutant_zombie"), EndgameCreatureItems.UNDYING_HEART,
            ResourceLocation.fromNamespaceAndPath("mutantmonsters", "mutant_skeleton"), EndgameCreatureItems.SKELETON_MARROW,
            ResourceLocation.fromNamespaceAndPath("mutantmonsters", "mutant_creeper"), EndgameCreatureItems.CREEPER_CORE,
            ResourceLocation.fromNamespaceAndPath("mutantmonsters", "mutant_enderman"), EndgameCreatureItems.ENDERSOUL_CORE,
            ResourceLocation.fromNamespaceAndPath("mutantmonsters", "mutant_snow_golem"), EndgameCreatureItems.MUTANT_SNOWCORE);

    private EndgameCreatureEvents() {
    }

    /**
     * Mutant Monsters rolls its own drops in custom death code (the zombie can even get up again), so the special drop is
     * added to the drops of the real death (0.1% chance), only when a player took part in the kill (like {@code killed_by_player}).
     * Its own drops are left untouched.
     */
    static void onMutantMonstersDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        Supplier<? extends Item> drop = MUTANT_MONSTERS_DROPS.get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
        if (drop == null || entity.level().isClientSide) {
            return;
        }
        boolean byPlayer = event.isRecentlyHit() || event.getSource().getEntity() instanceof Player;
        if (!byPlayer || entity.getRandom().nextFloat() >= nadiendev.umc.mutants.MutantsRegistry.SPECIAL_DROP_CHANCE) {
            return;
        }
        ItemEntity item = new ItemEntity(entity.level(), entity.getX(), entity.getY() + 0.5, entity.getZ(), new ItemStack(drop.get()));
        item.setDefaultPickUpDelay();
        event.getDrops().add(item);
    }

    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) {
            return;
        }
        DamageSource source = event.getSource();
        if (target instanceof Player player && dodge(event, player, source)) {
            return;
        }
        if (source.getEntity() instanceof Player attacker && source.getDirectEntity() == attacker && source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) {
            ItemStack weapon = attacker.getMainHandItem();
            if (weapon.is(EndgameCreatureItems.WITHERBANE_CLEAVER.get()) && isBehind(attacker, target)) {
                event.setAmount(event.getAmount() * WitherbaneCleaverItem.BACKSTAB_MULTIPLIER);
                if (target.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
                }
            } else if (weapon.is(EndgameCreatureItems.FROSTBITE_GREATSWORD.get()) && target.isFullyFrozen()) {
                event.setAmount(event.getAmount() * FrostbiteGreatswordItem.SHATTER_MULTIPLIER);
                target.setTicksFrozen(0);
                if (target.level() instanceof ServerLevel level) {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                            target.getX(), target.getY(0.5), target.getZ(), 30, 0.4, 0.5, 0.4, 0.2);
                    level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2F, 0.7F);
                }
            }
        }
        if (target instanceof Player player) {
            retaliate(player, source);
        }
    }

    /** Whether the attacker stands in the back half of where the target looks. */
    private static boolean isBehind(Player attacker, LivingEntity target) {
        Vec3 facing = Vec3.directionFromRotation(0.0F, target.getYHeadRot());
        Vec3 toAttacker = attacker.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
        return toAttacker.lengthSqr() > 1.0E-4 && toAttacker.normalize().dot(facing) < -0.2;
    }

    /** Endersoul Crown: a chance to dodge an attack from a creature by teleporting away. */
    private static boolean dodge(LivingIncomingDamageEvent event, Player player, DamageSource source) {
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.is(EndgameCreatureItems.ENDERSOUL_CROWN.get()) || source.getEntity() == null || source.getEntity() == player
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || player.getCooldowns().isOnCooldown(head.getItem())
                || player.getRandom().nextFloat() >= CROWN_CHANCE) {
            return false;
        }
        double x = player.getX(), y = player.getY(), z = player.getZ();
        for (int attempt = 0; attempt < 16; attempt++) {
            double tx = x + (player.getRandom().nextDouble() - 0.5) * 16.0;
            double ty = Mth.clamp(y + (player.getRandom().nextInt(16) - 8), player.level().getMinBuildHeight(),
                    player.level().getMinBuildHeight() + ((ServerLevel) player.level()).getLogicalHeight() - 1);
            double tz = z + (player.getRandom().nextDouble() - 0.5) * 16.0;
            if (player.randomTeleport(tx, ty, tz, true)) {
                event.setCanceled(true);
                player.resetFallDistance();
                player.level().playSound(null, x, y, z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
                ((ServerLevel) player.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 1.0, z, 30, 0.4, 0.8, 0.4, 0.1);
                player.getCooldowns().addCooldown(head.getItem(), CROWN_COOLDOWN);
                return true;
            }
        }
        return false;
    }

    /** Titan Chestplate: a chance to throw a melee attacker back with a golem's smash. */
    private static void retaliate(Player player, DamageSource source) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(EndgameCreatureItems.TITAN_CHESTPLATE.get()) || !(source.getDirectEntity() instanceof LivingEntity attacker)
                || source.getEntity() != attacker || attacker == player || player.getCooldowns().isOnCooldown(chest.getItem())
                || player.getRandom().nextFloat() >= TITAN_CHANCE) {
            return;
        }
        attacker.hurt(player.damageSources().playerAttack(player), 6.0F);
        Vec3 away = attacker.position().subtract(player.position()).multiply(1.0, 0.0, 1.0);
        if (away.lengthSqr() > 1.0E-4) {
            attacker.knockback(1.6, -away.x, -away.z);
        }
        attacker.setDeltaMovement(attacker.getDeltaMovement().add(0.0, 0.6, 0.0));
        attacker.hurtMarked = true;
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.0F, 0.8F);
        player.getCooldowns().addCooldown(chest.getItem(), TITAN_COOLDOWN);
    }

    /** Revenant Totem: brings the player back from a lethal blow, from anywhere in the inventory. */
    static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        Item totem = EndgameCreatureItems.REVENANT_TOTEM.get();
        if (player.getCooldowns().isOnCooldown(totem)) {
            return;
        }
        ItemStack stack = find(player.getInventory(), totem);
        if (stack.isEmpty()) {
            return;
        }
        event.setCanceled(true);
        player.setHealth(8.0F);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
        player.level().broadcastEntityEvent(player, (byte) 35);
        ((ServerLevel) player.level()).sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.5, 0.8, 0.5, 0.05);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ZOMBIE_VILLAGER_CURE, SoundSource.PLAYERS, 1.0F, 0.7F);
        EndgamePowers.spend(player, stack, null, RevenantTotemItem.COOLDOWN, 1);
    }

    private static ItemStack find(Inventory inventory, Item item) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}

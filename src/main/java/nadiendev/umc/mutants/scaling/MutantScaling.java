package nadiendev.umc.mutants.scaling;

import javax.annotation.Nullable;
import nadiendev.umc.UltimateModCompats;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Mutants grow stronger against the players who keep killing them. Every kill of a mutant adds one level for the killer
 * (or for the killer's whole FTB Teams party), up to {@link #MAX_LEVEL}; each level gives {@link #STEP} more health and
 * damage. A mutant takes the highest level among the players near it, so it is as strong as the player who already
 * killed it before, and it never gets weaker.
 */
public final class MutantScaling {

    /** Extra health and damage per level: 10%. */
    public static final double STEP = 0.10;
    /** Ten levels: +100%. */
    public static final int MAX_LEVEL = 10;
    /** How close a player has to be for a mutant to take that player's level. */
    private static final double RANGE = 32.0;
    /** Set on a mutant once it has its level; the value is that level. */
    private static final String LEVEL_TAG = "umc_mutant_scaling";
    private static final ResourceLocation HEALTH_ID = ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, "mutant_scaling");

    private MutantScaling() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(MutantScaling::onTick);
        NeoForge.EVENT_BUS.addListener(MutantScaling::onDrops);
        NeoForge.EVENT_BUS.addListener(MutantScaling::onDamage);
    }

    /** A mutant of this mod or of Mutant Monsters: any mob whose id starts with "mutant_". */
    public static boolean isMutant(Entity entity) {
        if (!(entity instanceof Mob)) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id.getPath().startsWith("mutant_")
                && (id.getNamespace().equals(UltimateModCompats.MODID) || id.getNamespace().equals("mutantmonsters"));
    }

    /** The level a mutant was given, or -1 when no player has come near it yet. */
    public static int levelOf(Entity mutant) {
        return mutant.getPersistentData().contains(LEVEL_TAG) ? mutant.getPersistentData().getInt(LEVEL_TAG) : -1;
    }

    /** The key kills are stored under: the player's FTB Teams party when there is one, the player otherwise. */
    static java.util.UUID ownerOf(ServerPlayer player) {
        if (ModList.get().isLoaded("ftbteams")) {
            java.util.UUID team = FtbTeamsLink.partyOf(player);
            if (team != null) {
                return team;
            }
        }
        return player.getUUID();
    }

    /**
     * Once a second, the mutant looks at the players near it and takes the highest level among them: the level of the
     * player (or party) that already killed this kind of mutant the most. It only ever goes up.
     */
    private static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (entity.tickCount % 20 != 0 || !(entity.level() instanceof ServerLevel level) || !isMutant(entity)
                || isTamed(entity) || levelOf(entity) >= MAX_LEVEL) {
            return;
        }
        MutantScalingData data = MutantScalingData.get(level.getServer());
        ResourceLocation type = typeOf(entity);
        int best = -1;
        for (Player player : level.players()) {
            if (player instanceof ServerPlayer serverPlayer && !serverPlayer.isSpectator()
                    && serverPlayer.distanceToSqr(entity) <= RANGE * RANGE) {
                best = Math.max(best, data.level(ownerOf(serverPlayer), type));
            }
        }
        if (best > levelOf(entity)) {
            apply((Mob) entity, best);
        }
    }

    private static void apply(Mob mutant, int scaling) {
        mutant.getPersistentData().putInt(LEVEL_TAG, scaling);
        if (scaling <= 0) {
            return;
        }
        AttributeInstance health = mutant.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            float fraction = mutant.getHealth() / mutant.getMaxHealth();
            health.addOrReplacePermanentModifier(new AttributeModifier(HEALTH_ID, STEP * scaling,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            mutant.setHealth(mutant.getMaxHealth() * fraction);
        }
    }

    /** Damage goes through here instead of the attack attribute, so ranged and special attacks scale as well. */
    private static void onDamage(LivingIncomingDamageEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker == null || !isMutant(attacker)) {
            return;
        }
        int scaling = levelOf(attacker);
        if (scaling > 0) {
            event.setAmount((float) (event.getAmount() * (1.0 + STEP * scaling)));
        }
    }

    /** Counted when the loot drops, so a mutant zombie that revives only counts once, on its final death. */
    private static void onDrops(LivingDropsEvent event) {
        LivingEntity dead = event.getEntity();
        if (!(dead.level() instanceof ServerLevel level) || !isMutant(dead) || isTamed(dead)
                || !(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }
        MutantScalingData.get(level.getServer()).addKill(ownerOf(killer), typeOf(dead));
    }

    @Nullable
    private static ResourceLocation typeOf(Entity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }

    /** Friendly mutants (tamed with Mythical A, for instance) never scale. */
    private static boolean isTamed(Entity entity) {
        return entity instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null;
    }
}

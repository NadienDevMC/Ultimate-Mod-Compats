package nadiendev.umc.mutants.ultimatebosses;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/**
 * Everything that tells one mutant Ultimate Bosses boss from another: its base boss, stats, body, signature on-hit
 * effects, the UB abilities it keeps, its mutant twist and its loot. Pure data with no Ultimate Bosses classes, so the
 * datagen can read it without Ultimate Bosses installed.
 */
public enum MutantUBProfile {

    CHILL("chill", "El Chico Chill de Cojones", "El Chico Chill de Cojones", 120, 30, 0.28, Body.STANDARD, 1.0F,
            0x3E7D3A, 0xB5E06B, Twist.TOXIC_CLOUDS, null, "chill", List.of(),
            List.of(effect(MobEffects.POISON, 140, 0), effect(MobEffects.MOVEMENT_SLOWDOWN, 140, 1)),
            List.of(loot("minecraft:spider_eye", 2, 5, 1.0F), loot("minecraft:fermented_spider_eye", 1, 3, 0.6F))),
    MIGUEL("miguel", "Pana Miguel", "Pana Miguel", 200, 57, 0.28, Body.STANDARD, 1.05F,
            0x4A3B2A, 0x1A1A1A, Twist.DARKNESS_ROAR, null, "miguel", List.of(),
            List.of(effect(MobEffects.BLINDNESS, 100, 0), effect(MobEffects.CONFUSION, 140, 1)),
            List.of(loot("minecraft:ink_sac", 3, 8, 1.0F), loot("minecraft:sculk_catalyst", 1, 1, 0.25F))),
    PIKACHU_EMPRESARIO("pikachu_empresario", "Pikachu Empresario", "Pikachu Empresario", 500, 250, 0.28, Body.STANDARD, 1.1F,
            0xF2D33B, 0x2B2B2B, Twist.THUNDER_DEAL, null, "pikachu_empresario", List.of(),
            List.of(effect(MobEffects.POISON, 140, 1), effect(MobEffects.MOVEMENT_SLOWDOWN, 140, 1), effect(MobEffects.BLINDNESS, 100, 1),
                    effect(MobEffects.CONFUSION, 140, 1), effect(MobEffects.DIG_SLOWDOWN, 200, 1)),
            List.of(loot("minecraft:gold_block", 1, 3, 1.0F), loot("minecraft:emerald_block", 1, 2, 0.6F),
                    loot("minecraft:lightning_rod", 1, 2, 0.5F))),
    CULT_LOVATO("cult_lovato", "The Cult Lovato Boss", "The Cult Lovato Boss", 150, 15, 0.28, Body.ROBED, 1.0F,
            0xE8A6C8, 0xEAF6FF, Twist.FROST_GRIP, null, "cult_lovato", List.of(Ability.SONIC),
            List.of(effect(MobEffects.HUNGER, 200, 3), effect(MobEffects.MOVEMENT_SLOWDOWN, 200, 3), effect(MobEffects.DIG_SLOWDOWN, 200, 3),
                    effect(MobEffects.CONFUSION, 200, 3)),
            List.of(loot("minecraft:blue_ice", 2, 6, 1.0F), loot("minecraft:cherry_sapling", 1, 3, 0.5F),
                    loot("minecraft:echo_shard", 1, 2, 0.4F))),
    CULT_OWNER("cult_owner", "The Cult Owner Boss", "The Cult Owner Boss", 350, 55, 0.28, Body.ROBED, 1.1F,
            0x2E1F3B, 0x8E2A2A, Twist.MIRROR_WARD, null, "cult_owner", List.of(Ability.CULT_KIT, Ability.ARROW_IMMUNE),
            List.of(effect(MobEffects.HUNGER, 400, 6), effect(MobEffects.MOVEMENT_SLOWDOWN, 400, 6), effect(MobEffects.DIG_SLOWDOWN, 400, 6),
                    effect(MobEffects.CONFUSION, 400, 6), effect(MobEffects.WITHER, 400, 6)),
            List.of(loot("minecraft:totem_of_undying", 1, 1, 0.5F), loot("minecraft:echo_shard", 1, 3, 0.6F),
                    loot("minecraft:wither_rose", 1, 3, 0.5F))),
    HEROBRINE("herobrine", "Herobrine", "Herobrine", 666, 40, 0.32, Body.STANDARD, 1.15F,
            0x1E6FB8, 0xFFFFFF, Twist.DREAD_BLINK, null, "herobrine", List.of(Ability.MINIONS),
            List.of(),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 3, 1.0F), loot("minecraft:nether_star", 1, 1, 0.5F),
                    loot("minecraft:netherite_scrap", 1, 3, 0.6F))),
    HEROBRINE_WARRIOR("herobrine_warrior", "Herobrine Warrior", "Herobrine Guerrero", 150, 18, 0.30, Body.STANDARD, 1.05F,
            0x7A1E1E, 0xD9D9D9, Twist.BERSERK, null, "herobrine_warrior", List.of(Ability.DIRT_BREAKER),
            List.of(),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 1, 0.5F), loot("minecraft:iron_block", 1, 2, 0.8F))),
    HEROBRINE_MAGE("herobrine_mage", "Herobrine Mage", "Herobrine Mago", 120, 8, 0.28, Body.ROBED, 1.0F,
            0x3B1E6B, 0x9EE6FF, Twist.FANG_RING, null, "herobrine_mage", List.of(Ability.FANGS),
            List.of(effect(MobEffects.WITHER, 100, 1)),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 1, 0.5F), loot("minecraft:lapis_block", 1, 3, 0.8F),
                    loot("minecraft:totem_of_undying", 1, 1, 0.2F))),
    HEROBRINE_BUILDER("herobrine_builder", "Herobrine Builder", "Herobrine Constructor", 100, 6, 0.28, Body.STANDARD, 1.0F,
            0x8A6A3A, 0xC8C8C8, Twist.WEB_TRAP, null, "herobrine_builder", List.of(Ability.STROLLER),
            List.of(),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 1, 0.5F), loot("minecraft:bricks", 8, 24, 1.0F),
                    loot("minecraft:cobweb", 2, 6, 0.6F))),
    HEROBRINE_SPY("herobrine_spy", "Herobrine Spy", "Herobrine Espía", 90, 10, 0.34, Body.SLENDER, 1.0F,
            0x1F1F1F, 0x6B6B6B, Twist.SHADOW_CLOAK, null, "herobrine_spy", List.of(Ability.SONIC),
            List.of(effect(MobEffects.BLINDNESS, 100, 0), effect(MobEffects.CONFUSION, 100, 0)),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 1, 0.5F), loot("minecraft:phantom_membrane", 2, 5, 0.8F))),
    HEROBRINE_STALKER("herobrine_stalker", "Herobrine Stalker", "Herobrine Acechador", 130, 14, 0.36, Body.SLENDER, 1.05F,
            0x0F2A2A, 0x5AE0C8, Twist.ENDER_STALK, null, "herobrine_stalker", List.of(Ability.SONIC),
            List.of(),
            List.of(loot("ultimatebosses:cursed_diamond", 1, 1, 0.5F), loot("minecraft:ender_eye", 2, 5, 0.8F))),
    SRNADIEN("srnadien", "SrNadien", "SrNadien", 300, 70, 0.28, Body.STANDARD, 1.1F,
            0xD9531E, 0x2A2A2A, Twist.WITHER_VOLLEY, "Mandale pomeca", "nadien", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.WITHER, 200, 0)),
            List.of(loot("minecraft:wither_skeleton_skull", 1, 1, 0.4F), loot("minecraft:blaze_rod", 2, 6, 0.8F))),
    JOANFO("joanfo", "JoanFo", "JoanFo", 300, 70, 0.28, Body.STANDARD, 1.05F,
            0x3BA55C, 0xF2D33B, Twist.LUCKY_ROULETTE, "Vale tio", "joanfo", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.LUCK, 200, 0)),
            List.of(loot("minecraft:golden_apple", 2, 4, 1.0F), loot("minecraft:rabbit_foot", 1, 3, 0.8F))),
    GOTEN("goten", "Goten", "Goten", 300, 70, 0.28, Body.STANDARD, 1.05F,
            0x2F6B8A, 0x7BC96F, Twist.STEW_FEAST, "Alto guiso", "goten", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.POISON, 200, 0)),
            List.of(loot("minecraft:suspicious_stew", 1, 3, 1.0F), loot("minecraft:dried_kelp_block", 2, 5, 0.8F))),
    TROE("troe", "Troe", "Troe", 300, 70, 0.28, Body.STANDARD, 1.05F,
            0x5A4A8A, 0xC8A85A, Twist.SLOW_FIELD, "Pucha", "troe", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.MOVEMENT_SLOWDOWN, 200, 0)),
            List.of(loot("minecraft:amethyst_shard", 4, 10, 1.0F), loot("minecraft:clock", 1, 1, 0.5F))),
    MUSHASHI("mushashi", "Mushashi", "Mushashi", 300, 70, 0.28, Body.STANDARD, 1.1F,
            0xC9A93B, 0x6B4A2A, Twist.HAYMAKER, "Que matas bobo", "mushashi", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.UNLUCK, 200, 0)),
            List.of(loot("minecraft:hay_block", 4, 10, 1.0F), loot("minecraft:golden_carrot", 3, 8, 0.8F))),
    ARRIVEDBOG("arrivedbog", "ArrivedBog", "ArrivedBog", 300, 70, 0.28, Body.STANDARD, 1.05F,
            0x3F7A2A, 0xE0D6A0, Twist.CACTUS_THORNS, "Al cabo que ni queria ganar el mundial", "arrived", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.HUNGER, 200, 0)),
            List.of(loot("minecraft:cactus", 8, 16, 1.0F), loot("minecraft:green_dye", 4, 8, 0.6F))),
    MATHEU("matheu", "Matheu", "Matheu", 300, 70, 0.28, Body.STANDARD, 1.05F,
            0x2A6B7A, 0x9AD9D0, Twist.ELDER_CURSE, "Soy peruana", "matheu", List.of(Ability.CULT_KIT),
            List.of(effect(MobEffects.DIG_SLOWDOWN, 200, 0)),
            List.of(loot("minecraft:prismarine_shard", 6, 14, 1.0F), loot("minecraft:heart_of_the_sea", 1, 1, 0.25F),
                    loot("minecraft:nautilus_shell", 1, 3, 0.6F)));

    /** The body shape of the mutant model. */
    public enum Body {
        /** Hunched brute with huge arms, like the Mutant Zombie. */
        STANDARD,
        /** Thinner and taller with long arms, for the sneaky Herobrines. */
        SLENDER,
        /** Brute with a long robe over the legs, for mages and cult leaders. */
        ROBED
    }

    /** The UB abilities the mutant keeps from its base boss (it reuses UB's own AI goals). */
    public enum Ability {
        SONIC, CULT_KIT, FANGS, MINIONS, ARROW_IMMUNE, DIRT_BREAKER, STROLLER
    }

    /** The extra mutant ability of each boss. Active twists run as a cast move with their own cooldown. */
    public enum Twist {
        TOXIC_CLOUDS(true, 240, 0, 16),
        DARKNESS_ROAR(false, 0, 0, 0),
        THUNDER_DEAL(true, 200, 0, 24),
        FROST_GRIP(false, 0, 0, 0),
        MIRROR_WARD(false, 0, 0, 0),
        DREAD_BLINK(true, 260, 4, 32),
        BERSERK(false, 0, 0, 0),
        FANG_RING(true, 160, 0, 6),
        WEB_TRAP(true, 220, 0, 14),
        SHADOW_CLOAK(true, 300, 0, 20),
        ENDER_STALK(true, 120, 9, 48),
        WITHER_VOLLEY(true, 140, 4, 24),
        LUCKY_ROULETTE(false, 0, 0, 0),
        STEW_FEAST(true, 400, 0, 64),
        SLOW_FIELD(true, 300, 0, 12),
        HAYMAKER(true, 160, 5, 16),
        CACTUS_THORNS(false, 0, 0, 0),
        ELDER_CURSE(true, 600, 0, 32);

        private final boolean active;
        private final int cooldown;
        private final double minRange;
        private final double maxRange;

        Twist(boolean active, int cooldown, double minRange, double maxRange) {
            this.active = active;
            this.cooldown = cooldown;
            this.minRange = minRange;
            this.maxRange = maxRange;
        }

        public boolean active() {
            return active;
        }

        public int cooldown() {
            return cooldown;
        }

        public double minRange() {
            return minRange;
        }

        public double maxRange() {
            return maxRange;
        }
    }

    /** An effect the boss applies on hit (the mutant applies it one level higher and for longer). */
    public record EffectSpec(Holder<MobEffect> effect, int duration, int amplifier) {
    }

    /** A loot entry of the mutant's loot table. */
    public record LootSpec(String item, int min, int max, float chance) {
    }

    /** Health and damage multipliers over the base boss. */
    public static final double HEALTH_MULTIPLIER = 2.5;
    public static final double DAMAGE_MULTIPLIER = 1.5;

    private final String baseId;
    private final String english;
    private final String spanish;
    private final double baseHealth;
    private final double baseDamage;
    private final double speed;
    private final Body body;
    private final float scale;
    private final int eggBackground;
    private final int eggHighlight;
    private final Twist twist;
    private final String deathMessage;
    private final String crystal;
    private final List<Ability> abilities;
    private final List<EffectSpec> effects;
    private final List<LootSpec> loot;

    MutantUBProfile(String baseId, String english, String spanish, double baseHealth, double baseDamage, double speed, Body body,
            float scale, int eggBackground, int eggHighlight, Twist twist, String deathMessage, String crystal, List<Ability> abilities,
            List<EffectSpec> effects, List<LootSpec> loot) {
        this.baseId = baseId;
        this.english = english;
        this.spanish = spanish;
        this.baseHealth = baseHealth;
        this.baseDamage = baseDamage;
        this.speed = speed;
        this.body = body;
        this.scale = scale;
        this.eggBackground = eggBackground;
        this.eggHighlight = eggHighlight;
        this.twist = twist;
        this.deathMessage = deathMessage;
        this.crystal = crystal;
        this.abilities = abilities;
        this.effects = effects;
        this.loot = loot;
    }

    private static EffectSpec effect(Holder<MobEffect> effect, int duration, int amplifier) {
        return new EffectSpec(effect, duration, amplifier);
    }

    private static LootSpec loot(String item, int min, int max, float chance) {
        return new LootSpec(item, min, max, chance);
    }

    /** The id of the base boss in the {@code ultimatebosses} namespace. */
    public String baseId() {
        return baseId;
    }

    /** The id of the mutant entity in the {@code umc} namespace. */
    public String mutantId() {
        return "mutant_" + baseId;
    }

    public String coreId() {
        return "mutant_" + baseId + "_core";
    }

    public String eggId() {
        return "mutant_" + baseId + "_spawn_egg";
    }

    /** The summon crystal of the base boss (UB names a few of them differently from the boss). */
    public String crystalId() {
        return "summon_crystal_" + crystal;
    }

    public String english() {
        return english;
    }

    public String spanish() {
        return spanish;
    }

    /** The UB default health, used when the UB config is not loaded yet. */
    public double baseHealth() {
        return baseHealth;
    }

    /** The UB default damage, used when the UB config is not loaded yet. */
    public double baseDamage() {
        return baseDamage;
    }

    public double speed() {
        return speed;
    }

    public Body body() {
        return body;
    }

    public float scale() {
        return scale;
    }

    public int eggBackground() {
        return eggBackground;
    }

    public int eggHighlight() {
        return eggHighlight;
    }

    public Twist twist() {
        return twist;
    }

    /** The UB death message of a community boss, or null for the other bosses. */
    public String deathMessage() {
        return deathMessage;
    }

    public boolean isCommunity() {
        return deathMessage != null;
    }

    public boolean has(Ability ability) {
        return abilities.contains(ability);
    }

    public List<EffectSpec> effects() {
        return effects;
    }

    public List<LootSpec> loot() {
        return loot;
    }
}

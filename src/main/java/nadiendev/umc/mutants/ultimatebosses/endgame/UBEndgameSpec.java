package nadiendev.umc.mutants.ultimatebosses.endgame;

import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;

/**
 * The unique end-game item crafted from the core of each mutant Ultimate Bosses boss. Pure data with no Ultimate Bosses
 * classes, so the datagen can read it without Ultimate Bosses installed.
 */
public enum UBEndgameSpec {

    CHILL(MutantUBProfile.CHILL, "chill_toxin_flask", false),
    MIGUEL(MutantUBProfile.MIGUEL, "horn_of_the_dark_roar", false),
    PIKACHU_EMPRESARIO(MutantUBProfile.PIKACHU_EMPRESARIO, "pikachu_attack_mace", true),
    CULT_LOVATO(MutantUBProfile.CULT_LOVATO, "frostsong_staff", true),
    CULT_OWNER(MutantUBProfile.CULT_OWNER, "mirror_ward_chestplate", false),
    HEROBRINE(MutantUBProfile.HEROBRINE, "crown_of_herobrine", false),
    HEROBRINE_WARRIOR(MutantUBProfile.HEROBRINE_WARRIOR, "berserker_greataxe", true),
    HEROBRINE_MAGE(MutantUBProfile.HEROBRINE_MAGE, "fang_ring_grimoire", false),
    HEROBRINE_BUILDER(MutantUBProfile.HEROBRINE_BUILDER, "builders_wrecking_hammer", true),
    HEROBRINE_SPY(MutantUBProfile.HEROBRINE_SPY, "shadow_cloak_of_the_spy", false),
    HEROBRINE_STALKER(MutantUBProfile.HEROBRINE_STALKER, "stalker_ender_fang", true),
    SRNADIEN(MutantUBProfile.SRNADIEN, "pomeca_wither_staff", true),
    JOANFO(MutantUBProfile.JOANFO, "lucky_roulette_charm", false),
    GOTEN(MutantUBProfile.GOTEN, "alto_guiso_pot", false),
    TROE(MutantUBProfile.TROE, "chrono_amethyst_clock", false),
    MUSHASHI(MutantUBProfile.MUSHASHI, "haymaker_scythe", true),
    ARRIVEDBOG(MutantUBProfile.ARRIVEDBOG, "cactus_thorn_leggings", false),
    MATHEU(MutantUBProfile.MATHEU, "elder_tide_spear", true);

    private final MutantUBProfile profile;
    private final String id;
    private final boolean handheld;

    UBEndgameSpec(MutantUBProfile profile, String id, boolean handheld) {
        this.profile = profile;
        this.id = id;
        this.handheld = handheld;
    }

    public MutantUBProfile profile() {
        return profile;
    }

    /** The item id in the {@code umc} namespace. */
    public String id() {
        return id;
    }

    /** Held like a tool or weapon (handheld item model) rather than like a plain item. */
    public boolean handheld() {
        return handheld;
    }

    /** The texture, under {@code umc:item/ultimatebosses/}. */
    public String texture() {
        return "item/ultimatebosses/" + id;
    }

    /** The armor material ids, also the names of their {@code textures/models/armor/<id>_layer_N.png}. */
    public static final String MIRROR_WARD_MATERIAL = "mutant_mirror_ward";
    public static final String HEROBRINE_MATERIAL = "mutant_herobrine_crown";
    public static final String CACTUS_THORN_MATERIAL = "mutant_cactus_thorn";
}

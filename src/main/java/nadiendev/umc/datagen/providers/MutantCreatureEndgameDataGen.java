package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.datagen.DataModule;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Endgame gear of the mutant creatures ({@code nadiendev.umc.mutants.endgame.creatures}): lang with the tooltips of the
 * powers, item models, recipes, the loot of the special drops and item tags. The ten mutants of this mod get their drop
 * from a global loot modifier ({@code neoforge:add_table} on their loot table, rolled only when killed by a player); the
 * five of Mutant Monsters get it from the drops event in code. Recipes and loot only load with Mutant Monsters, like the
 * rest of the mutants.
 */
public class MutantCreatureEndgameDataGen implements DataModule {

    /** Where the item model comes from. */
    private enum Model { GENERATED, HANDHELD, BOW }

    /**
     * One mutant: its special drop and the unique item made from it.
     *
     * @param mutant the entity id of the mutant ({@code umc:...} or {@code mutantmonsters:...})
     */
    private record Line(String mutant, String mutantEn, String mutantEs,
            String drop, String dropEn, String dropEs,
            String unique, String uniqueEn, String uniqueEs, Model model,
            String powerEn, String powerEs, String textEn, String textEs,
            String[] pattern, String... key) {
    }

    private static final List<Line> LINES = List.of(
            new Line("umc:mutant_wither_skeleton", "Mutant Wither Skeleton", "esqueleto wither mutante",
                    "mutant_wither_skeleton_blade", "Mutant Wither Skeleton Blade", "Hoja de esqueleto wither mutante",
                    "witherbane_cleaver", "Witherbane Cleaver", "Cuchilla Perdición Wither", Model.HANDHELD,
                    "Power: Withering Lunge", "Poder: Embestida marchita",
                    "Hits wither the target (Wither II). Blows from behind deal 50% more. Right click: lunge 6 blocks forward, slashing everything in the way for 10 damage. Cooldown: 6 s.",
                    "Los golpes aplican Wither II. Los golpes por la espalda hacen un 50% más. Clic derecho: embiste 6 bloques hacia delante y corta todo a su paso con 10 de daño. Enfriamiento: 6 s.",
                    new String[]{"KBK", "NSN", " T "},
                    "K", "minecraft:wither_skeleton_skull", "B", "umc:mutant_wither_skeleton_blade", "N", "minecraft:netherite_ingot",
                    "S", "minecraft:netherite_sword", "T", "minecraft:nether_star"),
            new Line("umc:mutant_blaze", "Mutant Blaze", "blaze mutante",
                    "mutant_blaze_core", "Mutant Blaze Core", "Núcleo de blaze mutante",
                    "inferno_gauntlet", "Inferno Gauntlet", "Guantelete del Infierno", Model.HANDHELD,
                    "Power: Fireball Volley", "Poder: Andanada de fuego",
                    "Right click: hurls a fan of three blaze fireballs. Cooldown: 1.2 s. Held in either hand it makes you immune to fire.",
                    "Clic derecho: lanza un abanico de tres bolas de fuego de blaze. Enfriamiento: 1,2 s. En cualquier mano te hace inmune al fuego.",
                    new String[]{"RCR", "NTN", "MNM"},
                    "R", "minecraft:blaze_rod", "C", "umc:mutant_blaze_core", "N", "minecraft:netherite_ingot",
                    "T", "minecraft:nether_star", "M", "minecraft:magma_block"),
            new Line("umc:mutant_shulker", "Mutant Shulker", "shulker mutante",
                    "mutant_shulker_pearl", "Mutant Shulker Pearl", "Perla de shulker mutante",
                    "phase_shell", "Phase Shell", "Caparazón de Fase", Model.GENERATED,
                    "Power: Blink", "Poder: Parpadeo",
                    "Right click: blink up to 16 blocks where you look (6 s cooldown). Sneak and right click: a pulse that lifts every foe within 7 blocks with Levitation II (15 s cooldown).",
                    "Clic derecho: te teletransporta hasta 16 bloques hacia donde miras (6 s de enfriamiento). Agachado y clic derecho: un pulso que eleva a los enemigos a 7 bloques con Levitación II (15 s de enfriamiento).",
                    new String[]{"SES", "DPD", "SES"},
                    "S", "minecraft:shulker_shell", "E", "minecraft:echo_shard", "D", "minecraft:dragon_breath",
                    "P", "umc:mutant_shulker_pearl"),
            new Line("umc:mutant_husk", "Mutant Husk", "zombi momificado mutante",
                    "mutant_husk_sandheart", "Mutant Husk Sandheart", "Corazón de arena de zombi momificado mutante",
                    "quicksand_scepter", "Quicksand Scepter", "Cetro de Arenas Movedizas", Model.HANDHELD,
                    "Power: Quicksand", "Poder: Arenas movedizas",
                    "Right click: the ground where you aim (up to 24 blocks) swallows every foe within 4.5 blocks: 6 damage, dragged down, Slowness IV and Weakness II for 6 s. Cooldown: 16 s.",
                    "Clic derecho: el suelo donde apuntas (hasta 24 bloques) se traga a los enemigos a 4,5 bloques: 6 de daño, los hunde, Lentitud IV y Debilidad II durante 6 s. Enfriamiento: 16 s.",
                    new String[]{"EHE", " B ", " N "},
                    "E", "minecraft:echo_shard", "H", "umc:mutant_husk_sandheart", "B", "minecraft:breeze_rod", "N", "minecraft:netherite_ingot"),
            new Line("umc:mutant_hoglin", "Mutant Hoglin", "hoglin mutante",
                    "mutant_hoglin_tusk", "Mutant Hoglin Tusk", "Colmillo de hoglin mutante",
                    "tusk_crusher", "Tusk Crusher", "Trituradora de Colmillo", Model.HANDHELD,
                    "Power: Goring Charge", "Poder: Embestida corneadora",
                    "Hits toss the target into the air. Right click: charge 8 blocks forward, goring everything in the way for 12 damage and launching it. Cooldown: 10 s.",
                    "Los golpes lanzan al objetivo por los aires. Clic derecho: carga 8 bloques hacia delante, cornea todo a su paso con 12 de daño y lo lanza. Enfriamiento: 10 s.",
                    new String[]{"NTN", "NAN", " C "},
                    "N", "minecraft:netherite_ingot", "T", "umc:mutant_hoglin_tusk", "A", "minecraft:netherite_axe", "C", "minecraft:heavy_core"),
            new Line("umc:mutant_frozen_zombie", "Mutant Frozen Zombie", "zombi congelado mutante",
                    "mutant_permafrost_core", "Mutant Permafrost Core", "Núcleo de permafrost mutante",
                    "frostbite_greatsword", "Frostbite Greatsword", "Mandoble Congelador", Model.HANDHELD,
                    "Power: Shatter", "Poder: Hacer añicos",
                    "Hits freeze the target. A target frozen solid takes 60% more from the next hit, which shatters the ice. Right click: a blizzard cone of 8 blocks that freezes and slows foes (5 damage). Cooldown: 14 s.",
                    "Los golpes congelan al objetivo. Un objetivo congelado del todo recibe un 60% más del siguiente golpe, que rompe el hielo. Clic derecho: un cono de ventisca de 8 bloques que congela y ralentiza (5 de daño). Enfriamiento: 14 s.",
                    new String[]{"IPI", "NSN", " T "},
                    "I", "minecraft:blue_ice", "P", "umc:mutant_permafrost_core", "N", "minecraft:netherite_ingot",
                    "S", "minecraft:netherite_sword", "T", "minecraft:nether_star"),
            new Line("umc:mutant_jungle_zombie", "Mutant Jungle Zombie", "zombi de la jungla mutante",
                    "mutant_overgrown_vine", "Mutant Overgrown Vine", "Enredadera crecida mutante",
                    "vinelash_whip", "Vinelash Whip", "Látigo de Enredadera", Model.HANDHELD,
                    "Power: Vine Grab", "Poder: Agarre de enredadera",
                    "Right click: lash a vine up to 24 blocks. A creature caught is dragged to your feet (4 damage); a block caught pulls you to it like a grappling hook. Cooldown: 2.5 s.",
                    "Clic derecho: lanza una enredadera hasta 24 bloques. Una criatura atrapada es arrastrada a tus pies (4 de daño); si atrapa un bloque te lleva hasta él como un gancho. Enfriamiento: 2,5 s.",
                    new String[]{" EV", "NLE", "NN "},
                    "E", "minecraft:echo_shard", "V", "umc:mutant_overgrown_vine", "N", "minecraft:netherite_ingot", "L", "minecraft:lead"),
            new Line("umc:mutant_iron_golem", "Mutant Iron Golem", "gólem de hierro mutante",
                    "mutant_titan_core", "Mutant Titan Core", "Núcleo titánico mutante",
                    "titan_chestplate", "Titan Chestplate", "Peto Titánico", Model.GENERATED,
                    "Power: Golem Smash", "Poder: Golpe de gólem",
                    "10 armor, 4 toughness, 40% knockback resistance and 2 extra hearts. A melee attacker has a 25% chance to be smashed back (6 damage, thrown into the air). Cooldown: 2 s.",
                    "10 de armadura, 4 de dureza, 40% de resistencia al empuje y 2 corazones más. Quien te golpee cuerpo a cuerpo tiene un 25% de ser aplastado (6 de daño, lanzado por los aires). Enfriamiento: 2 s.",
                    new String[]{"IBI", "NCN", "IHI"},
                    "I", "minecraft:iron_block", "B", "umc:mutant_titan_core", "N", "minecraft:netherite_ingot",
                    "C", "minecraft:netherite_chestplate", "H", "minecraft:heavy_core"),
            new Line("umc:mutant_wolf", "Mutant Wolf", "lobo mutante",
                    "mutant_alpha_fang", "Mutant Alpha Fang", "Colmillo alfa mutante",
                    "alpha_howl_horn", "Alpha Howl Horn", "Cuerno del Aullido Alfa", Model.GENERATED,
                    "Power: Pack Howl", "Poder: Aullido de la manada",
                    "Right click: howl. You, players and your pets within 16 blocks get Strength II and Speed II for 12 s; monsters get Weakness II, Slowness and Glowing for 8 s. Cooldown: 60 s.",
                    "Clic derecho: aúlla. Tú, los jugadores y tus mascotas a 16 bloques obtenéis Fuerza II y Velocidad II durante 12 s; los monstruos reciben Debilidad II, Lentitud y Brillo durante 8 s. Enfriamiento: 60 s.",
                    new String[]{"BFB", "NGN", "BTB"},
                    "B", "minecraft:bone_block", "F", "umc:mutant_alpha_fang", "N", "minecraft:netherite_ingot",
                    "G", "minecraft:goat_horn", "T", "minecraft:nether_star"),
            new Line("umc:mutant_axolotl", "Mutant Axolotl", "ajolote mutante",
                    "mutant_regenerative_gill", "Mutant Regenerative Gill", "Branquia regenerativa mutante",
                    "lifebloom_charm", "Lifebloom Charm", "Amuleto Florecevida", Model.GENERATED,
                    "Power: Play Dead", "Poder: Hacerse el muerto",
                    "Works anywhere in your inventory. In water: Water Breathing, Dolphin's Grace and Regeneration. Below 30% health you play dead: Regeneration III, Resistance II, invisibility, and the mobs hunting you lose track of you. Cooldown: 3 min.",
                    "Funciona desde cualquier lugar del inventario. En el agua: Respiración acuática, Gracia de delfín y Regeneración. Por debajo del 30% de vida te haces el muerto: Regeneración III, Resistencia II, invisibilidad y las criaturas que te persiguen te pierden. Enfriamiento: 3 min.",
                    new String[]{"PGP", "SHS", "PTP"},
                    "P", "minecraft:prismarine_crystals", "G", "umc:mutant_regenerative_gill", "S", "minecraft:nautilus_shell",
                    "H", "minecraft:heart_of_the_sea", "T", "minecraft:nether_star"),
            new Line("mutantmonsters:mutant_zombie", "Mutant Zombie", "zombi mutante",
                    "undying_mutant_heart", "Undying Mutant Heart", "Corazón mutante inmortal",
                    "revenant_totem", "Revenant Totem", "Tótem Resucitado", Model.GENERATED,
                    "Power: Rise Again", "Poder: Volver a levantarse",
                    "Works anywhere in your inventory. A lethal blow (not the void) brings you back with 4 hearts, Regeneration II, Absorption II, Fire Resistance and Strength. A vanilla totem in your hand is used first. Cooldown: 5 min, 6 revivals.",
                    "Funciona desde cualquier lugar del inventario. Un golpe mortal (no el vacío) te devuelve con 4 corazones, Regeneración II, Absorción II, Resistencia al fuego y Fuerza. Un tótem normal en la mano se usa antes. Enfriamiento: 5 min, 6 resurrecciones.",
                    new String[]{"GHG", "NTN", "GEG"},
                    "G", "minecraft:gold_block", "H", "umc:undying_mutant_heart", "N", "minecraft:netherite_ingot",
                    "T", "minecraft:totem_of_undying", "E", "minecraft:enchanted_golden_apple"),
            new Line("mutantmonsters:mutant_skeleton", "Mutant Skeleton", "esqueleto mutante",
                    "mutant_skeleton_marrow", "Mutant Skeleton Marrow", "Médula de esqueleto mutante",
                    "marrow_longbow", "Marrow Longbow", "Arco Largo de Médula", Model.BOW,
                    "Power: Volley", "Poder: Andanada",
                    "Arrows fly faster and hit 50% harder. A fully drawn shot looses three arrows at once, like the mutant skeleton (the two extra arrows cannot be picked up).",
                    "Las flechas vuelan más rápido y hacen un 50% más de daño. Un disparo tensado del todo suelta tres flechas a la vez, como el esqueleto mutante (las dos de más no se pueden recoger).",
                    new String[]{"ENS", "MWS", "ENS"},
                    "E", "minecraft:echo_shard", "N", "minecraft:netherite_ingot", "S", "minecraft:string",
                    "M", "umc:mutant_skeleton_marrow", "W", "minecraft:bow"),
            new Line("mutantmonsters:mutant_creeper", "Mutant Creeper", "creeper mutante",
                    "unstable_creeper_core", "Unstable Creeper Core", "Núcleo de creeper inestable",
                    "detonation_rod", "Detonation Rod", "Vara Detonadora", Model.HANDHELD,
                    "Power: Remote Blast", "Poder: Explosión a distancia",
                    "Right click: sets off a creeper blast where you aim, 3 to 32 blocks away. It breaks no blocks and spares you, other players and your pets. Cooldown: 10 s.",
                    "Clic derecho: provoca una explosión de creeper donde apuntas, entre 3 y 32 bloques. No rompe bloques y no daña ni a ti, ni a otros jugadores, ni a tus mascotas. Enfriamiento: 10 s.",
                    new String[]{"ECE", "TBT", " N "},
                    "E", "minecraft:end_crystal", "C", "umc:unstable_creeper_core", "T", "minecraft:tnt", "B", "minecraft:breeze_rod",
                    "N", "minecraft:netherite_ingot"),
            new Line("mutantmonsters:mutant_enderman", "Mutant Enderman", "enderman mutante",
                    "endersoul_core", "Endersoul Core", "Núcleo de alma de ender",
                    "endersoul_crown", "Endersoul Crown", "Corona de Alma de Ender", Model.GENERATED,
                    "Power: Phase Dodge", "Poder: Esquiva de fase",
                    "Endermen stay calm when you look at them. Attacks from creatures have a 30% chance to miss as you teleport away. Cooldown: 6 s.",
                    "Los endermen no se enfadan cuando los miras. Los ataques de criaturas tienen un 30% de fallar porque te teletransportas. Enfriamiento: 6 s.",
                    new String[]{"ECE", "NHN", "D D"},
                    "E", "minecraft:ender_eye", "C", "umc:endersoul_core", "N", "minecraft:netherite_ingot",
                    "H", "minecraft:netherite_helmet", "D", "minecraft:dragon_breath"),
            new Line("mutantmonsters:mutant_snow_golem", "Mutant Snow Golem", "gólem de nieve mutante",
                    "mutant_snowcore", "Mutant Snowcore", "Núcleo de nieve mutante",
                    "avalanche_cannon", "Avalanche Cannon", "Cañón de Avalancha", Model.HANDHELD,
                    "Power: Ice Chunk", "Poder: Trozo de hielo",
                    "Right click: fires a chunk of ice that shatters on impact, hurting (8 damage) and freezing everything close. Cooldown: 2 s. Held in either hand you cannot freeze.",
                    "Clic derecho: dispara un trozo de hielo que estalla al impactar, hiriendo (8 de daño) y congelando todo lo cercano. Enfriamiento: 2 s. En cualquier mano no te congelas.",
                    new String[]{"IHI", "NPN", "ITI"},
                    "I", "minecraft:blue_ice", "H", "umc:mutant_snowcore", "N", "minecraft:netherite_ingot",
                    "P", "minecraft:carved_pumpkin", "T", "minecraft:nether_star"));

    /** Longest tooltip line, in characters. */
    private static final int WRAP = 44;

    @Override
    public void addEnglish(LanguageProvider lang) {
        for (Line line : LINES) {
            lang.add(item(line.drop()), line.dropEn());
            lines(lang, item(line.drop()), "Dropped by the " + line.mutantEn(),
                    "0.1% chance to drop when a player kills it. Crafts the " + line.uniqueEn() + ".");
            lang.add(item(line.unique()), line.uniqueEn());
            lines(lang, item(line.unique()), line.powerEn(), line.textEn());
        }
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        for (Line line : LINES) {
            lang.add(item(line.drop()), line.dropEs());
            lines(lang, item(line.drop()), "Lo suelta el " + line.mutantEs(),
                    "0,1 % de probabilidad de que caiga cuando lo mata un jugador. Sirve para fabricar: " + line.uniqueEs() + ".");
            lang.add(item(line.unique()), line.uniqueEs());
            lines(lang, item(line.unique()), line.powerEs(), line.textEs());
        }
    }

    /** {@code <key>.desc.0} is the header, the body is wrapped in the following lines. */
    private static void lines(LanguageProvider lang, String key, String header, String body) {
        lang.add(key + ".desc.0", header);
        List<String> wrapped = wrap(body);
        for (int i = 0; i < wrapped.size(); i++) {
            lang.add(key + ".desc." + (i + 1), wrapped.get(i));
        }
    }

    private static List<String> wrap(String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > WRAP) {
                lines.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        if (lines.size() > 11) {
            throw new IllegalStateException("Tooltip too long (max 11 lines): " + text);
        }
        return lines;
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (Line line : LINES) {
            sink.assets("models/item/" + line.drop(), flat("minecraft:item/generated", line.drop()));
            switch (line.model()) {
                case GENERATED -> sink.assets("models/item/" + line.unique(), flat("minecraft:item/generated", line.unique()));
                case HANDHELD -> sink.assets("models/item/" + line.unique(), flat("minecraft:item/handheld", line.unique()));
                case BOW -> this.bow(sink, line.unique());
            }
            this.recipe(sink, line);
            if (line.mutant().startsWith(UltimateModCompats.MODID + ":")) {
                this.loot(sink, line);
            }
        }
        this.globalLootModifiers(sink);
    }

    private static JsonObject flat(String parent, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", UltimateModCompats.MODID + ":item/" + texture);
        model.add("textures", textures);
        return model;
    }

    /** The bow model with the vanilla pull overrides, and the three pulling models. */
    private void bow(UmcJsonSink sink, String id) {
        JsonObject model = flat("minecraft:item/bow", id);
        JsonArray overrides = new JsonArray();
        overrides.add(override(id + "_pulling_0", 0.0F));
        overrides.add(override(id + "_pulling_1", 0.65F));
        overrides.add(override(id + "_pulling_2", 0.9F));
        model.add("overrides", overrides);
        sink.assets("models/item/" + id, model);
        for (int i = 0; i < 3; i++) {
            sink.assets("models/item/" + id + "_pulling_" + i, flat("umc:item/" + id, id + "_pulling_" + i));
        }
    }

    private static JsonObject override(String model, float pull) {
        JsonObject predicate = new JsonObject();
        predicate.addProperty("pulling", 1);
        if (pull > 0.0F) {
            predicate.addProperty("pull", pull);
        }
        JsonObject override = new JsonObject();
        override.add("predicate", predicate);
        override.addProperty("model", UltimateModCompats.MODID + ":item/" + model);
        return override;
    }

    private void recipe(UmcJsonSink sink, Line line) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", mutantMonsters());
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonObject key = new JsonObject();
        for (int i = 0; i < line.key().length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", line.key()[i + 1]);
            key.add(line.key()[i], ingredient);
        }
        recipe.add("key", key);
        JsonArray pattern = new JsonArray();
        for (String row : line.pattern()) {
            pattern.add(row);
        }
        recipe.add("pattern", pattern);
        JsonObject result = new JsonObject();
        result.addProperty("count", 1);
        result.addProperty("id", UltimateModCompats.MODID + ":" + line.unique());
        recipe.add("result", result);
        sink.data("recipe/" + line.unique(), recipe);
    }

    /** {@code umc:endgame/creatures/<mutant>}: one special drop, 0.1% chance, only when a player took part in the kill. */
    private void loot(UmcJsonSink sink, Line line) {
        String mutant = line.mutant().substring(line.mutant().indexOf(':') + 1);
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", UltimateModCompats.MODID + ":" + line.drop());
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject killed = new JsonObject();
        killed.addProperty("condition", "minecraft:killed_by_player");
        JsonArray conditions = new JsonArray();
        conditions.add(killed);
        conditions.add(MutantBossesDataGen.specialChance());
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        pool.add("entries", entries);
        pool.add("conditions", conditions);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject table = new JsonObject();
        table.add("neoforge:conditions", mutantMonsters());
        table.addProperty("type", "minecraft:entity");
        table.add("pools", pools);
        table.addProperty("random_sequence", UltimateModCompats.MODID + ":endgame/creatures/" + mutant);
        sink.data("loot_table/endgame/creatures/" + mutant, table);

        JsonObject tableId = new JsonObject();
        tableId.addProperty("condition", "neoforge:loot_table_id");
        tableId.addProperty("loot_table_id", UltimateModCompats.MODID + ":entities/" + mutant);
        JsonArray modifierConditions = new JsonArray();
        modifierConditions.add(tableId);
        JsonObject modifier = new JsonObject();
        modifier.add("neoforge:conditions", mutantMonsters());
        modifier.addProperty("type", "neoforge:add_table");
        modifier.add("conditions", modifierConditions);
        modifier.addProperty("table", UltimateModCompats.MODID + ":endgame/creatures/" + mutant);
        sink.data("loot_modifiers/endgame/creatures/" + mutant, modifier);
    }

    /**
     * The list of global loot modifiers. NeoForge merges this file across mods, but inside this mod there can only be one:
     * if another module needs loot modifiers, its entries have to be added here (or this list moved to a shared place).
     */
    private void globalLootModifiers(UmcJsonSink sink) {
        JsonArray entries = new JsonArray();
        for (Line line : LINES) {
            if (line.mutant().startsWith(UltimateModCompats.MODID + ":")) {
                String mutant = line.mutant().substring(line.mutant().indexOf(':') + 1);
                entries.add(UltimateModCompats.MODID + ":endgame/creatures/" + mutant);
            }
        }
        JsonObject list = new JsonObject();
        list.addProperty("replace", false);
        list.add("entries", entries);
        sink.data("neoforge", "loot_modifiers/global_loot_modifiers", list);
    }

    /** Vanilla item tags, so the weapons, bow and armor take their enchantments and the charms Unbreaking and Mending. */
    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        Map<TagKey<Item>, String[]> map = new LinkedHashMap<>();
        map.put(ItemTags.SWORDS, new String[]{"witherbane_cleaver", "frostbite_greatsword"});
        map.put(ItemTags.AXES, new String[]{"tusk_crusher"});
        map.put(ItemTags.BOW_ENCHANTABLE, new String[]{"marrow_longbow"});
        map.put(ItemTags.CHEST_ARMOR, new String[]{"titan_chestplate"});
        map.put(ItemTags.HEAD_ARMOR, new String[]{"endersoul_crown"});
        map.put(ItemTags.DURABILITY_ENCHANTABLE, new String[]{"witherbane_cleaver", "frostbite_greatsword", "tusk_crusher",
                "marrow_longbow", "titan_chestplate", "endersoul_crown", "inferno_gauntlet", "phase_shell", "quicksand_scepter",
                "vinelash_whip", "alpha_howl_horn", "detonation_rod", "avalanche_cannon"});
        map.forEach((tag, ids) -> {
            for (String id : ids) {
                tags.apply(tag).addOptional(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, id));
            }
        });
    }

    private static JsonElement mutantMonsters() {
        JsonArray conditions = new JsonArray();
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:mod_loaded");
        condition.addProperty("modid", "mutantmonsters");
        conditions.add(condition);
        return conditions;
    }

    private static String item(String id) {
        return "item." + UltimateModCompats.MODID + "." + id;
    }
}

package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Map;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.datagen.DataModule;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Lang, item models, loot tables, recipes and tags of the mutant creatures. Everything except the lang only loads with
 * Mutant Monsters, the mutants do not exist without it.
 */
public class MutantCreaturesDataGen implements DataModule {

    private record Mutant(String id, String english, String spanish) {
    }

    private static final List<Mutant> MUTANTS = List.of(
            new Mutant("mutant_wither_skeleton", "Mutant Wither Skeleton", "Esqueleto wither mutante"),
            new Mutant("mutant_blaze", "Mutant Blaze", "Blaze mutante"),
            new Mutant("mutant_shulker", "Mutant Shulker", "Shulker mutante"),
            new Mutant("mutant_husk", "Mutant Husk", "Zombi momificado mutante"),
            new Mutant("mutant_hoglin", "Mutant Hoglin", "Hoglin mutante"),
            new Mutant("mutant_frozen_zombie", "Mutant Frozen Zombie", "Zombi congelado mutante"),
            new Mutant("mutant_jungle_zombie", "Mutant Jungle Zombie", "Zombi de la jungla mutante"),
            new Mutant("mutant_iron_golem", "Mutant Iron Golem", "Gólem de hierro mutante"),
            new Mutant("mutant_wolf", "Mutant Wolf", "Lobo mutante"),
            new Mutant("mutant_axolotl", "Mutant Axolotl", "Ajolote mutante"));

    /** The trophies of Mutant Monsters, any of which goes into the formulas like into Chemical X. */
    private static final String[] TROPHIES = {"mutantmonsters:endersoul_hand", "mutantmonsters:hulk_hammer",
            "mutantmonsters:creeper_shard", "mutantmonsters:mutant_skeleton_skull"};

    @Override
    public void addEnglish(LanguageProvider lang) {
        for (Mutant mutant : MUTANTS) {
            lang.add(entity(mutant.id()), mutant.english());
            lang.add(item(mutant.id() + "_spawn_egg"), mutant.english() + " Spawn Egg");
        }
        lang.add(entity("ice_chunk"), "Ice Chunk");
        lang.add(entity("mutant_wither_skeleton_part"), "Mutant Wither Skeleton Bone");
        lang.add(entity("formula_y"), "Formula Y");
        lang.add(item("formula_y"), "Formula Y");
        lang.add(item("formula_y") + ".desc", "Throw it: hostile mobs in the splash start to mutate. Unstable, one in four only bursts.");
        lang.add(item("compound_z"), "Compound Z");
        lang.add(item("compound_z") + ".desc", "Use it on a hostile mob to mutate it for sure. Drinking it gives a mutagenic rush.");
        lang.add(item("mythical_a"), "Mythical A");
        lang.add(item("mythical_a") + ".desc", "Use it on an iron golem, a wolf, an axolotl, a cat or an ocelot: its mutant will be your friend.");
        lang.add("item.umc.mutation.refused", "It is already mutating, or it belongs to someone else.");
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        for (Mutant mutant : MUTANTS) {
            lang.add(entity(mutant.id()), mutant.spanish());
            lang.add(item(mutant.id() + "_spawn_egg"), "Huevo generador de " + Character.toLowerCase(mutant.spanish().charAt(0)) + mutant.spanish().substring(1));
        }
        lang.add(entity("ice_chunk"), "Trozo de hielo");
        lang.add(entity("mutant_wither_skeleton_part"), "Hueso de esqueleto wither mutante");
        lang.add(entity("formula_y"), "Fórmula Y");
        lang.add(item("formula_y"), "Fórmula Y");
        lang.add(item("formula_y") + ".desc", "Lánzala: las criaturas hostiles salpicadas empiezan a mutar. Es inestable, una de cada cuatro solo estalla.");
        lang.add(item("compound_z"), "Compuesto Z");
        lang.add(item("compound_z") + ".desc", "Úsalo en una criatura hostil para mutarla sin fallo. Bebido da un subidón mutágeno.");
        lang.add(item("mythical_a"), "Mythical A");
        lang.add(item("mythical_a") + ".desc", "Úsalo en un gólem de hierro, un lobo, un ajolote, un gato o un ocelote: su mutante será tu amigo.");
        lang.add("item.umc.mutation.refused", "Ya está mutando, o pertenece a otra persona.");
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (String id : new String[]{"formula_y", "compound_z", "mythical_a"}) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", UltimateModCompats.MODID + ":item/" + id);
            model.add("textures", textures);
            sink.assets("models/item/" + id, model);
        }
        for (Mutant mutant : MUTANTS) {
            JsonObject egg = new JsonObject();
            egg.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + mutant.id() + "_spawn_egg", egg);
        }
        this.loot(sink);
        this.recipes(sink);
        this.tags(sink);
    }

    private void loot(UmcJsonSink sink) {
        table(sink, "mutant_wither_skeleton", counted("minecraft:bone", 3, 8), counted("minecraft:coal", 1, 4),
                chance("minecraft:wither_skeleton_skull", 0.25F), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_blaze", counted("minecraft:blaze_rod", 3, 8), counted("minecraft:blaze_powder", 2, 6),
                counted("minecraft:fire_charge", 0, 3), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_shulker", counted("minecraft:shulker_shell", 1, 3), counted("minecraft:chorus_fruit", 1, 4),
                chance("minecraft:ender_pearl", 0.5F), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_husk", counted("minecraft:rotten_flesh", 3, 8), counted("minecraft:sand", 2, 6),
                chance("minecraft:iron_ingot", 0.15F), chance("umc:compound_z", 0.05F));
        JsonObject pork = counted("minecraft:porkchop", 3, 7);
        JsonObject smelt = new JsonObject();
        smelt.addProperty("function", "minecraft:furnace_smelt");
        JsonObject onFire = new JsonObject();
        onFire.addProperty("condition", "minecraft:entity_properties");
        onFire.addProperty("entity", "this");
        JsonObject flags = new JsonObject();
        flags.addProperty("is_on_fire", true);
        JsonObject predicate = new JsonObject();
        predicate.add("flags", flags);
        onFire.add("predicate", predicate);
        JsonArray smeltWhen = new JsonArray();
        smeltWhen.add(onFire);
        smelt.add("conditions", smeltWhen);
        pork.getAsJsonArray("entries").get(0).getAsJsonObject().getAsJsonArray("functions").add(smelt);
        table(sink, "mutant_hoglin", pork, counted("minecraft:leather", 2, 5), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_frozen_zombie", counted("minecraft:rotten_flesh", 2, 6), counted("minecraft:ice", 2, 5),
                counted("minecraft:packed_ice", 0, 2), counted("minecraft:snowball", 2, 6), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_jungle_zombie", counted("minecraft:rotten_flesh", 2, 6), counted("minecraft:vine", 2, 6),
                counted("minecraft:cocoa_beans", 0, 3), chance("minecraft:jungle_sapling", 0.3F), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_iron_golem", counted("minecraft:iron_ingot", 6, 14), counted("minecraft:poppy", 1, 3),
                chance("minecraft:iron_block", 0.3F));
        table(sink, "mutant_wolf", counted("minecraft:leather", 1, 3), counted("minecraft:bone", 1, 4));
        table(sink, "mutant_axolotl", counted("minecraft:tropical_fish", 1, 3), counted("minecraft:clay_ball", 1, 4),
                chance("minecraft:prismarine_crystals", 0.3F));
    }

    private static void table(UmcJsonSink sink, String mutant, JsonObject... pools) {
        JsonObject table = new JsonObject();
        table.add("neoforge:conditions", mutantMonsters());
        table.addProperty("type", "minecraft:entity");
        JsonArray array = new JsonArray();
        for (JsonObject pool : pools) {
            array.add(pool);
        }
        table.add("pools", array);
        table.addProperty("random_sequence", UltimateModCompats.MODID + ":entities/" + mutant);
        sink.data("loot_table/entities/" + mutant, table);
    }

    /** A pool of {@code min} to {@code max} items, one more per level of looting. */
    private static JsonObject counted(String item, int min, int max) {
        JsonObject entry = itemEntry(item);
        JsonArray functions = new JsonArray();
        JsonObject count = new JsonObject();
        count.addProperty("function", "minecraft:set_count");
        count.add("count", uniform(min, max));
        functions.add(count);
        JsonObject looting = new JsonObject();
        looting.addProperty("function", "minecraft:enchanted_count_increase");
        looting.addProperty("enchantment", "minecraft:looting");
        looting.add("count", uniform(0, 1));
        functions.add(looting);
        entry.add("functions", functions);
        return pool(entry);
    }

    /** A pool that drops one {@code item} with the given chance. */
    private static JsonObject chance(String item, float probability) {
        JsonObject pool = pool(itemEntry(item));
        JsonArray conditions = new JsonArray();
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:random_chance");
        condition.addProperty("chance", probability);
        conditions.add(condition);
        pool.add("conditions", conditions);
        return pool;
    }

    private static JsonObject pool(JsonObject entry) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        pool.add("entries", entries);
        return pool;
    }

    private static JsonObject itemEntry(String item) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", item);
        return entry;
    }

    private static JsonObject uniform(float min, float max) {
        JsonObject uniform = new JsonObject();
        uniform.addProperty("type", "minecraft:uniform");
        uniform.addProperty("min", min);
        uniform.addProperty("max", max);
        return uniform;
    }

    /**
     * Shapeless recipes in the spirit of Chemical X: one Mutant Monsters trophy (any of them, like the Chemical X
     * brew) with bottles and reagents. Formula Y is the cheap, unstable splash; Compound Z the stable one; Mythical A
     * the gentle one for friendly mobs.
     */
    private void recipes(UmcJsonSink sink) {
        shapeless(sink, "formula_y", 4, "minecraft:gunpowder", "minecraft:fermented_spider_eye", "minecraft:nether_wart",
                "minecraft:glass_bottle", "minecraft:glass_bottle", "minecraft:glass_bottle", "minecraft:glass_bottle");
        shapeless(sink, "compound_z", 2, "minecraft:ghast_tear", "minecraft:blaze_powder", "minecraft:glowstone_dust",
                "minecraft:redstone", "minecraft:glass_bottle", "minecraft:glass_bottle");
        shapeless(sink, "mythical_a", 2, "minecraft:golden_apple", "minecraft:glistering_melon_slice", "minecraft:amethyst_shard",
                "minecraft:honey_bottle", "minecraft:glass_bottle");
    }

    private static void shapeless(UmcJsonSink sink, String result, int count, String... items) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", mutantMonsters());
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "misc");
        JsonArray ingredients = new JsonArray();
        JsonArray trophy = new JsonArray();
        for (String id : TROPHIES) {
            JsonObject option = new JsonObject();
            option.addProperty("item", id);
            trophy.add(option);
        }
        ingredients.add(trophy);
        for (String item : items) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", item);
            ingredients.add(ingredient);
        }
        recipe.add("ingredients", ingredients);
        JsonObject output = new JsonObject();
        output.addProperty("count", count);
        output.addProperty("id", UltimateModCompats.MODID + ":" + result);
        recipe.add("result", output);
        sink.data("recipe/" + result, recipe);
    }

    /** Tags: undead, zombies and skeletons for enchantments and potions, freeze and water immunity, and the mutants. */
    private void tags(UmcJsonSink sink) {
        Map<String, String[]> tags = Map.of(
                "minecraft:undead", new String[]{"mutant_wither_skeleton", "mutant_husk", "mutant_frozen_zombie", "mutant_jungle_zombie"},
                "minecraft:zombies", new String[]{"mutant_husk", "mutant_frozen_zombie", "mutant_jungle_zombie"},
                "minecraft:skeletons", new String[]{"mutant_wither_skeleton"},
                "minecraft:freeze_immune_entity_types", new String[]{"mutant_frozen_zombie"},
                "minecraft:fall_damage_immune", new String[]{"mutant_blaze", "mutant_iron_golem"},
                "minecraft:can_breathe_under_water", new String[]{"mutant_axolotl"},
                "minecraft:aquatic", new String[]{"mutant_axolotl"},
                "mutantmonsters:mutants", MUTANTS.stream().map(Mutant::id).toArray(String[]::new));
        tags.forEach((tag, ids) -> {
            JsonObject json = new JsonObject();
            json.addProperty("replace", false);
            JsonArray values = new JsonArray();
            for (String id : ids) {
                JsonObject value = new JsonObject();
                value.addProperty("id", UltimateModCompats.MODID + ":" + id);
                value.addProperty("required", false);
                values.add(value);
            }
            json.add("values", values);
            String[] parts = tag.split(":");
            sink.data(parts[0], "tags/entity_type/" + parts[1], json);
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

    private static String entity(String id) {
        return "entity." + UltimateModCompats.MODID + "." + id;
    }

    private static String item(String id) {
        return "item." + UltimateModCompats.MODID + "." + id;
    }
}

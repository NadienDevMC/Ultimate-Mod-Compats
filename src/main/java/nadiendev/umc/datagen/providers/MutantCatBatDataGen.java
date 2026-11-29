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
 * Mutant Cat and Mutant Bat ({@code nadiendev.umc.mutants.extra.catbat}): lang (names, eggs and the tooltips of the
 * endgame items), item models, the entity loot tables (the special drop is a pool of the entity's own table, rolled
 * only when a player kills it, so no global loot modifier is needed), the recipes of the unique items and the entity
 * and item tags. Loot and recipes load only with Mutant Monsters and GeckoLib, the two mutants need both.
 */
public class MutantCatBatDataGen implements DataModule {

    /** Longest tooltip line, in characters (same as the other endgame items). */
    private static final int WRAP = 44;

    private record Mutant(String id, String english, String spanish, String spanishLower,
            String drop, String dropEn, String dropEs,
            String unique, String uniqueEn, String uniqueEs,
            String powerEn, String powerEs, String textEn, String textEs) {
    }

    private static final Mutant CAT = new Mutant("mutant_cat", "Mutant Cat", "Gato mutante", "gato mutante",
            "mutant_cat_claw", "Mutant Cat Claw", "Garra de gato mutante",
            "prowler_claws", "Prowler Claws", "Garras del Acechador",
            "Power: Pounce", "Poder: Abalanzarse",
            "Right click: pounce forward like the Mutant Cat. Landing from the pounce slams every foe within 3.5 blocks for 12 damage"
                    + " and Slowness II. Cooldown: 5 s. While held you take no fall damage, creepers run from you and phantoms keep away.",
            "Clic derecho: te abalanzas hacia delante como el gato mutante. Al caer golpeas a los enemigos a 3,5 bloques con 12 de daño"
                    + " y Lentitud II. Enfriamiento: 5 s. En la mano no recibes daño por caída, los creepers huyen de ti y los phantoms se alejan.");
    private static final Mutant BAT = new Mutant("mutant_bat", "Mutant Bat", "Murciélago mutante", "murciélago mutante",
            "mutant_bat_wing", "Mutant Bat Wing", "Ala de murciélago mutante",
            "nightwing_scepter", "Nightwing Scepter", "Cetro Alanocturna",
            "Power: Sonic Screech", "Poder: Chillido sónico",
            "Right click: foes within 10 blocks take 8 magic damage, Blindness and Slowness II and are pushed back; you heal 2 per foe"
                    + " hit (max 10). Cooldown: 10 s. Sneak: Echolocation, everything within 48 blocks glows and you get Night Vision"
                    + " (30 s cooldown). While held, Darkness and Blindness never reach you.",
            "Clic derecho: los enemigos a 10 bloques reciben 8 de daño mágico, Ceguera y Lentitud II y salen despedidos; te curas 2 por"
                    + " enemigo (máx. 10). Enfriamiento: 10 s. Agachado: Ecolocalización, todo a 48 bloques brilla y ganas Visión"
                    + " nocturna (30 s). En la mano, la Oscuridad y la Ceguera no te afectan.");
    private static final List<Mutant> MUTANTS = List.of(CAT, BAT);

    @Override
    public void addEnglish(LanguageProvider lang) {
        for (Mutant mutant : MUTANTS) {
            lang.add(entity(mutant.id()), mutant.english());
            lang.add(item(mutant.id() + "_spawn_egg"), mutant.english() + " Spawn Egg");
            lang.add(item(mutant.drop()), mutant.dropEn());
            lines(lang, item(mutant.drop()), "Dropped by the " + mutant.english(),
                    "0.1% chance to drop when a player kills it. Crafts the " + mutant.uniqueEn() + ".");
            lang.add(item(mutant.unique()), mutant.uniqueEn());
            lines(lang, item(mutant.unique()), mutant.powerEn(), mutant.textEn());
        }
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        for (Mutant mutant : MUTANTS) {
            lang.add(entity(mutant.id()), mutant.spanish());
            lang.add(item(mutant.id() + "_spawn_egg"), "Huevo generador de " + mutant.spanishLower());
            lang.add(item(mutant.drop()), mutant.dropEs());
            lines(lang, item(mutant.drop()), "Lo suelta el " + mutant.spanishLower(),
                    "0,1 % de probabilidad de que caiga cuando lo mata un jugador. Sirve para fabricar: " + mutant.uniqueEs() + ".");
            lang.add(item(mutant.unique()), mutant.uniqueEs());
            lines(lang, item(mutant.unique()), mutant.powerEs(), mutant.textEs());
        }
    }

    /** {@code <key>.desc.0} is the header, the body is wrapped in the following lines (read by EndgamePowers.tooltip). */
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
        for (Mutant mutant : MUTANTS) {
            JsonObject egg = new JsonObject();
            egg.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + mutant.id() + "_spawn_egg", egg);
            sink.assets("models/item/" + mutant.drop(), flat("minecraft:item/generated", mutant.drop()));
            sink.assets("models/item/" + mutant.unique(), flat("minecraft:item/handheld", mutant.unique()));
        }
        this.loot(sink);
        this.recipes(sink);
        this.entityTags(sink);
    }

    private static JsonObject flat(String parent, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", UltimateModCompats.MODID + ":item/" + texture);
        model.add("textures", textures);
        return model;
    }

    /**
     * The Mutant Cat drops what cats bring as gifts (string, fish, phantom membranes); the Mutant Bat leather, membranes
     * and now and then an echo shard. Both drop their special item when a player kills them.
     */
    private void loot(UmcJsonSink sink) {
        table(sink, CAT, counted("minecraft:string", 2, 5), counted("minecraft:cod", 1, 3),
                chance("minecraft:phantom_membrane", 0.35F), chance("minecraft:rabbit_foot", 0.15F), special(CAT));
        table(sink, BAT, counted("minecraft:leather", 1, 3), counted("minecraft:phantom_membrane", 1, 2),
                chance("minecraft:echo_shard", 0.05F), chance("umc:compound_z", 0.05F), special(BAT));
    }

    private static void table(UmcJsonSink sink, Mutant mutant, JsonObject... pools) {
        JsonObject table = new JsonObject();
        table.add("neoforge:conditions", conditions());
        table.addProperty("type", "minecraft:entity");
        JsonArray array = new JsonArray();
        for (JsonObject pool : pools) {
            array.add(pool);
        }
        table.add("pools", array);
        table.addProperty("random_sequence", UltimateModCompats.MODID + ":entities/" + mutant.id());
        sink.data("loot_table/entities/" + mutant.id(), table);
    }

    /** The special drop: one, 0.1% chance, only when a player took part in the kill. */
    private static JsonObject special(Mutant mutant) {
        JsonObject pool = pool(itemEntry(UltimateModCompats.MODID + ":" + mutant.drop()));
        JsonArray conditions = new JsonArray();
        JsonObject killed = new JsonObject();
        killed.addProperty("condition", "minecraft:killed_by_player");
        conditions.add(killed);
        conditions.add(MutantBossesDataGen.specialChance());
        pool.add("conditions", conditions);
        return pool;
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

    /** The unique items: one special drop each, with netherite, a nether star and other rare materials. */
    private void recipes(UmcJsonSink sink) {
        shaped(sink, CAT.unique(), new String[]{"PCP", "NSN", "ETE"},
                "P", "minecraft:phantom_membrane", "C", "umc:" + CAT.drop(), "N", "minecraft:netherite_ingot",
                "S", "minecraft:netherite_sword", "E", "minecraft:echo_shard", "T", "minecraft:nether_star");
        shaped(sink, BAT.unique(), new String[]{"EWE", "NBN", " T "},
                "E", "minecraft:echo_shard", "W", "umc:" + BAT.drop(), "N", "minecraft:netherite_ingot",
                "B", "minecraft:breeze_rod", "T", "minecraft:nether_star");
    }

    private static void shaped(UmcJsonSink sink, String result, String[] rows, String... keys) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", conditions());
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonObject key = new JsonObject();
        for (int i = 0; i < keys.length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", keys[i + 1]);
            key.add(keys[i], ingredient);
        }
        recipe.add("key", key);
        JsonArray pattern = new JsonArray();
        for (String row : rows) {
            pattern.add(row);
        }
        recipe.add("pattern", pattern);
        JsonObject output = new JsonObject();
        output.addProperty("count", 1);
        output.addProperty("id", UltimateModCompats.MODID + ":" + result);
        recipe.add("result", output);
        sink.data("recipe/" + result, recipe);
    }

    /** Both are mutants for Mutant Monsters, and land on their feet (the bat flies). */
    private void entityTags(UmcJsonSink sink) {
        Map<String, String[]> tags = new LinkedHashMap<>();
        tags.put("mutantmonsters:mutants", new String[]{CAT.id(), BAT.id()});
        tags.put("minecraft:fall_damage_immune", new String[]{BAT.id()});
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

    /** The claws are a sword (sword enchantments), both items take Unbreaking and Mending. */
    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        Map<TagKey<Item>, String[]> map = new LinkedHashMap<>();
        map.put(ItemTags.SWORDS, new String[]{CAT.unique()});
        map.put(ItemTags.DURABILITY_ENCHANTABLE, new String[]{CAT.unique(), BAT.unique()});
        map.forEach((tag, ids) -> {
            for (String id : ids) {
                tags.apply(tag).addOptional(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, id));
            }
        });
    }

    /** Mutant Monsters (the mutants need it) and GeckoLib (their models need it). */
    private static JsonElement conditions() {
        JsonArray conditions = new JsonArray();
        for (String mod : new String[]{"mutantmonsters", "geckolib"}) {
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "neoforge:mod_loaded");
            condition.addProperty("modid", mod);
            conditions.add(condition);
        }
        return conditions;
    }

    private static String entity(String id) {
        return "entity." + UltimateModCompats.MODID + "." + id;
    }

    private static String item(String id) {
        return "item." + UltimateModCompats.MODID + "." + id;
    }
}

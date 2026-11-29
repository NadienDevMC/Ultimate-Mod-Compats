package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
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
 * Mutant Ravager and Mutant Warden ({@code nadiendev.umc.mutants.extra.ravagerwarden}): lang, item models, loot tables
 * (the special drop is a pool of the entity's own table, only when a player kills it), recipes and tags. Like the other
 * mutants, loot and recipes only load with Mutant Monsters.
 */
public class MutantRavagerWardenDataGen implements DataModule {

    /** Longest tooltip line, in characters (same as the other endgame items). */
    private static final int WRAP = 44;

    private record Mutant(String id, String english, String spanish, String drop, String dropEn, String dropEs,
            String unique, String uniqueEn, String uniqueEs, boolean handheld, String powerEn, String powerEs, String textEn,
            String textEs, String[] pattern, String... key) {
    }

    private static final List<Mutant> MUTANTS = List.of(
            new Mutant("mutant_ravager", "Mutant Ravager", "Devastador mutante",
                    "mutant_ravager_horn", "Mutant Ravager Horn", "Cuerno de devastador mutante",
                    "devastator_maul", "Devastator Maul", "Mazo Devastador", true,
                    "Power: War Roar", "Poder: Rugido de guerra",
                    "Heavy blows that knock shields out of the target's hands. Right click: the ravager's war roar. Foes within 7 blocks take 8 damage, are thrown back and stunned (Slowness IV for 3 s, Weakness for 5 s). Stunned foes take 30% more from the maul. Cooldown: 15 s.",
                    "Golpes pesados que hacen soltar el escudo al objetivo. Clic derecho: el rugido de guerra del devastador. Los enemigos a 7 bloques reciben 8 de daño, salen despedidos y quedan aturdidos (Lentitud IV 3 s, Debilidad 5 s). Los aturdidos reciben un 30% más del mazo. Enfriamiento: 15 s.",
                    new String[]{"NHN", "DCD", " B "},
                    "N", "minecraft:netherite_ingot", "H", "umc:mutant_ravager_horn", "D", "minecraft:diamond_block",
                    "C", "minecraft:heavy_core", "B", "minecraft:breeze_rod"),
            new Mutant("mutant_warden", "Mutant Warden", "Warden mutante",
                    "mutant_warden_heart", "Mutant Warden Heart", "Corazón de warden mutante",
                    "echo_resonator", "Echo Resonator", "Resonador de Eco", true,
                    "Power: Resonant Boom", "Poder: Estallido resonante",
                    "Hold right click for 1 s to charge it, release to fire a sonic boom 24 blocks ahead (walls stop it). It pierces every foe on the line: 16 damage that ignores armor, and pushes them back. Cooldown: 8 s. Held in either hand, Darkness cannot touch you.",
                    "Mantén clic derecho 1 s para cargarlo y suelta para lanzar un estallido sónico de 24 bloques (las paredes lo detienen). Atraviesa a todos los enemigos de la línea: 16 de daño que ignora la armadura, y los empuja. Enfriamiento: 8 s. En cualquier mano, la Oscuridad no te afecta.",
                    new String[]{"ECE", "NHN", "ETE"},
                    "E", "minecraft:echo_shard", "C", "minecraft:sculk_catalyst", "N", "minecraft:netherite_ingot",
                    "H", "umc:mutant_warden_heart", "T", "minecraft:nether_star"));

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
            String lower = Character.toLowerCase(mutant.spanish().charAt(0)) + mutant.spanish().substring(1);
            lang.add(entity(mutant.id()), mutant.spanish());
            lang.add(item(mutant.id() + "_spawn_egg"), "Huevo generador de " + lower);
            lang.add(item(mutant.drop()), mutant.dropEs());
            lines(lang, item(mutant.drop()), "Lo suelta el " + lower,
                    "0,1 % de probabilidad de que caiga cuando lo mata un jugador. Sirve para fabricar: " + mutant.uniqueEs() + ".");
            lang.add(item(mutant.unique()), mutant.uniqueEs());
            lines(lang, item(mutant.unique()), mutant.powerEs(), mutant.textEs());
        }
    }

    /** {@code <key>.desc.0} is the header, the body is wrapped in the following lines (read by EndgamePowers#tooltip). */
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
            sink.assets("models/item/" + mutant.unique(), flat(mutant.handheld() ? "minecraft:item/handheld" : "minecraft:item/generated", mutant.unique()));
            this.recipe(sink, mutant);
        }
        table(sink, "mutant_ravager", "mutant_ravager_horn",
                counted("minecraft:leather", 4, 9), counted("minecraft:emerald", 1, 4), chance("minecraft:saddle", 1.0F),
                chance("minecraft:totem_of_undying", 0.15F), chance("umc:compound_z", 0.05F));
        table(sink, "mutant_warden", "mutant_warden_heart",
                chance("minecraft:sculk_catalyst", 1.0F), counted("minecraft:echo_shard", 1, 3), counted("minecraft:sculk", 4, 10),
                chance("minecraft:disc_fragment_5", 0.35F), chance("umc:compound_z", 0.05F));
        this.tags(sink);
    }

    private static JsonObject flat(String parent, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", UltimateModCompats.MODID + ":item/" + texture);
        model.add("textures", textures);
        return model;
    }

    private void recipe(UmcJsonSink sink, Mutant mutant) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", mutantMonsters());
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonObject key = new JsonObject();
        for (int i = 0; i < mutant.key().length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", mutant.key()[i + 1]);
            key.add(mutant.key()[i], ingredient);
        }
        recipe.add("key", key);
        JsonArray pattern = new JsonArray();
        for (String row : mutant.pattern()) {
            pattern.add(row);
        }
        recipe.add("pattern", pattern);
        JsonObject result = new JsonObject();
        result.addProperty("count", 1);
        result.addProperty("id", UltimateModCompats.MODID + ":" + mutant.unique());
        recipe.add("result", result);
        sink.data("recipe/" + mutant.unique(), recipe);
    }

    /** The mutant's loot table: its pools, plus the special drop (0.1% chance), only when a player took part in the kill. */
    private static void table(UmcJsonSink sink, String mutant, String drop, JsonObject... pools) {
        JsonObject table = new JsonObject();
        table.add("neoforge:conditions", mutantMonsters());
        table.addProperty("type", "minecraft:entity");
        JsonArray array = new JsonArray();
        for (JsonObject pool : pools) {
            array.add(pool);
        }
        JsonObject special = pool(itemEntry(UltimateModCompats.MODID + ":" + drop));
        JsonArray conditions = new JsonArray();
        JsonObject killed = new JsonObject();
        killed.addProperty("condition", "minecraft:killed_by_player");
        conditions.add(killed);
        conditions.add(MutantBossesDataGen.specialChance());
        special.add("conditions", conditions);
        array.add(special);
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
        JsonObject uniform = new JsonObject();
        uniform.addProperty("type", "minecraft:uniform");
        uniform.addProperty("min", (float) min);
        uniform.addProperty("max", (float) max);
        count.add("count", uniform);
        functions.add(count);
        JsonObject looting = new JsonObject();
        looting.addProperty("function", "minecraft:enchanted_count_increase");
        looting.addProperty("enchantment", "minecraft:looting");
        JsonObject bonus = new JsonObject();
        bonus.addProperty("type", "minecraft:uniform");
        bonus.addProperty("min", 0.0F);
        bonus.addProperty("max", 1.0F);
        looting.add("count", bonus);
        functions.add(looting);
        entry.add("functions", functions);
        return pool(entry);
    }

    /** A pool that drops one {@code item} with the given chance (always at 1). */
    private static JsonObject chance(String item, float probability) {
        JsonObject pool = pool(itemEntry(item));
        if (probability < 1.0F) {
            JsonArray conditions = new JsonArray();
            JsonObject condition = new JsonObject();
            condition.addProperty("condition", "minecraft:random_chance");
            condition.addProperty("chance", probability);
            conditions.add(condition);
            pool.add("conditions", conditions);
        }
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

    /** Entity tags: both are Mutant Monsters mutants; the ravager is a raider (raids, bells and villagers know it). */
    private void tags(UmcJsonSink sink) {
        entityTag(sink, "mutantmonsters", "mutants", "mutant_ravager", "mutant_warden");
        entityTag(sink, "minecraft", "raiders", "mutant_ravager");
    }

    private static void entityTag(UmcJsonSink sink, String namespace, String tag, String... ids) {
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
        sink.data(namespace, "tags/entity_type/" + tag, json);
    }

    /** Vanilla item tags, so the maul takes sword enchantments and both take Unbreaking and Mending. */
    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        tags.apply(ItemTags.SWORDS).addOptional(id("devastator_maul"));
        tags.apply(ItemTags.DURABILITY_ENCHANTABLE).addOptional(id("devastator_maul"));
        tags.apply(ItemTags.DURABILITY_ENCHANTABLE).addOptional(id("echo_resonator"));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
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

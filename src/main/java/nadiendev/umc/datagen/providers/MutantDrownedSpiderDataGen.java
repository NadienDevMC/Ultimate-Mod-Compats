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
 * Data of the Mutant Drowned and the Mutant Spider ({@code nadiendev.umc.mutants.extra.drownedspider}): lang (en_us and
 * es_es, with the tooltips of the endgame items), item models, the decaying web block state and model, the loot tables
 * (the special drop is in each mutant's own table, rolled only when a player kills it), the recipes of the unique items
 * and the entity and item tags. Recipes and loot tables only load with Mutant Monsters, like the rest of the mutants.
 * The GeckoLib model, animations and entity textures are not generated here: they come from
 * {@code tools/modelos/bbmodel_to_geckolib_drowned_spider.js}.
 */
public class MutantDrownedSpiderDataGen implements DataModule {

    /** Longest tooltip line, in characters. */
    private static final int WRAP = 44;

    private static final String GLAIVE_EN = "10 damage. Melee hits on a target in water or rain deal 40% more. Right click: a Riptide dash where you look that "
            + "works anywhere, striking everything you spin through. Cooldown: 5 s (2.5 s in water or rain). In the main hand it gives Conduit Power "
            + "in water.";
    private static final String GLAIVE_ES = "10 de daño. Los golpes a un objetivo en el agua o bajo la lluvia hacen un 40% más. Clic derecho: un impulso de "
            + "Corriente hacia donde miras que funciona en cualquier sitio y golpea todo lo que atraviesas girando. Enfriamiento: 5 s (2,5 s en el "
            + "agua o bajo la lluvia). En la mano principal da Poder del conducto en el agua.";
    private static final String SPINNERET_EN = "Right click: shoots a ball of web (7 damage, Slowness IV and Poison II) that spins a short-lived cobweb on "
            + "what it hits; it never hurts players or pets. Cooldown: 2 s. Held in either hand you climb walls like a spider (sneak to cling).";
    private static final String SPINNERET_ES = "Clic derecho: dispara una bola de telaraña (7 de daño, Lentitud IV y Veneno II) que teje una telaraña "
            + "efímera sobre lo que toca; nunca daña a jugadores ni mascotas. Enfriamiento: 2 s. En cualquier mano trepas por las paredes como una "
            + "araña (agáchate para quedarte pegado).";

    @Override
    public void addEnglish(LanguageProvider lang) {
        lang.add(entity("mutant_drowned"), "Mutant Drowned");
        lang.add(entity("mutant_spider"), "Mutant Spider");
        lang.add(entity("mutant_trident"), "Mutant Trident");
        lang.add(entity("web_shot"), "Web Shot");
        lang.add(item("mutant_drowned_spawn_egg"), "Mutant Drowned Spawn Egg");
        lang.add(item("mutant_spider_spawn_egg"), "Mutant Spider Spawn Egg");
        lang.add("block." + UltimateModCompats.MODID + ".decaying_web", "Decaying Web");
        lang.add(item("mutant_tidal_core"), "Mutant Tidal Core");
        lines(lang, item("mutant_tidal_core"), "Dropped by the Mutant Drowned",
                "0.1% chance to drop when a player kills it. Crafts the Riptide Glaive.");
        lang.add(item("riptide_glaive"), "Riptide Glaive");
        lines(lang, item("riptide_glaive"), "Power: Tidal Dash", GLAIVE_EN);
        lang.add(item("mutant_venom_sac"), "Mutant Venom Sac");
        lines(lang, item("mutant_venom_sac"), "Dropped by the Mutant Spider",
                "0.1% chance to drop when a player kills it. Crafts the Broodweaver Spinneret.");
        lang.add(item("broodweaver_spinneret"), "Broodweaver Spinneret");
        lines(lang, item("broodweaver_spinneret"), "Power: Web Shot", SPINNERET_EN);
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        lang.add(entity("mutant_drowned"), "Ahogado mutante");
        lang.add(entity("mutant_spider"), "Araña mutante");
        lang.add(entity("mutant_trident"), "Tridente mutante");
        lang.add(entity("web_shot"), "Disparo de telaraña");
        lang.add(item("mutant_drowned_spawn_egg"), "Huevo generador de ahogado mutante");
        lang.add(item("mutant_spider_spawn_egg"), "Huevo generador de araña mutante");
        lang.add("block." + UltimateModCompats.MODID + ".decaying_web", "Telaraña efímera");
        lang.add(item("mutant_tidal_core"), "Núcleo de marea mutante");
        lines(lang, item("mutant_tidal_core"), "Lo suelta el ahogado mutante",
                "0,1 % de probabilidad de que caiga cuando lo mata un jugador. Sirve para fabricar: Guja de la Corriente.");
        lang.add(item("riptide_glaive"), "Guja de la Corriente");
        lines(lang, item("riptide_glaive"), "Poder: Embestida de marea", GLAIVE_ES);
        lang.add(item("mutant_venom_sac"), "Saco de veneno mutante");
        lines(lang, item("mutant_venom_sac"), "Lo suelta la araña mutante",
                "0,1 % de probabilidad de que caiga cuando la mata un jugador. Sirve para fabricar: Hilera de la Tejedora.");
        lang.add(item("broodweaver_spinneret"), "Hilera de la Tejedora");
        lines(lang, item("broodweaver_spinneret"), "Poder: Disparo de telaraña", SPINNERET_ES);
    }

    /** {@code <key>.desc.0} is the header, the body is wrapped in the following lines. */
    private static void lines(LanguageProvider lang, String key, String header, String body) {
        lang.add(key + ".desc.0", header);
        List<String> wrapped = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : body.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > WRAP) {
                wrapped.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(word);
        }
        if (line.length() > 0) {
            wrapped.add(line.toString());
        }
        if (wrapped.size() > 11) {
            throw new IllegalStateException("Tooltip too long (max 11 lines): " + body);
        }
        for (int i = 0; i < wrapped.size(); i++) {
            lang.add(key + ".desc." + (i + 1), wrapped.get(i));
        }
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (String egg : new String[]{"mutant_drowned_spawn_egg", "mutant_spider_spawn_egg"}) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + egg, model);
        }
        sink.assets("models/item/mutant_tidal_core", flat("minecraft:item/generated", "mutant_tidal_core"));
        sink.assets("models/item/mutant_venom_sac", flat("minecraft:item/generated", "mutant_venom_sac"));
        sink.assets("models/item/riptide_glaive", flat("minecraft:item/handheld", "riptide_glaive"));
        sink.assets("models/item/broodweaver_spinneret", flat("minecraft:item/generated", "broodweaver_spinneret"));
        this.decayingWeb(sink);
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

    /** The decaying web looks exactly like a cobweb. */
    private void decayingWeb(UmcJsonSink sink) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", UltimateModCompats.MODID + ":block/decaying_web");
        JsonObject variants = new JsonObject();
        variants.add("", variant);
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        sink.assets("blockstates/decaying_web", state);
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross");
        model.addProperty("render_type", "minecraft:cutout");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", "minecraft:block/cobweb");
        textures.addProperty("particle", "minecraft:block/cobweb");
        model.add("textures", textures);
        sink.assets("models/block/decaying_web", model);
    }

    // -- Loot ----------------------------------------------------------------------------------------------------------

    private void loot(UmcJsonSink sink) {
        table(sink, "mutant_drowned",
                counted("minecraft:rotten_flesh", 3, 8),
                counted("minecraft:copper_ingot", 1, 4),
                counted("minecraft:prismarine_shard", 0, 3),
                chance("minecraft:nautilus_shell", 0.15F, false),
                // The trident itself is a rare prize.
                chance("minecraft:trident", 0.03F, true),
                chance("umc:compound_z", 0.05F, false),
                special("umc:mutant_tidal_core"));
        table(sink, "mutant_spider",
                counted("minecraft:string", 4, 10),
                counted("minecraft:spider_eye", 1, 3),
                chance("minecraft:fermented_spider_eye", 0.25F, false),
                chance("umc:compound_z", 0.05F, false),
                special("umc:mutant_venom_sac"));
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

    /** {@code min} to {@code max} items, one more per level of Looting. */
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
        return pool(entry, new JsonArray());
    }

    /** One {@code item} with the given chance, optionally only when a player kills the mutant. */
    private static JsonObject chance(String item, float probability, boolean byPlayer) {
        JsonArray conditions = new JsonArray();
        if (byPlayer) {
            conditions.add(killedByPlayer());
        }
        JsonObject random = new JsonObject();
        random.addProperty("condition", "minecraft:random_chance");
        random.addProperty("chance", probability);
        conditions.add(random);
        return pool(itemEntry(item), conditions);
    }

    /** The special endgame drop: one, 0.1% chance, only when a player kills the mutant. */
    private static JsonObject special(String item) {
        JsonArray conditions = new JsonArray();
        conditions.add(killedByPlayer());
        conditions.add(MutantBossesDataGen.specialChance());
        return pool(itemEntry(item), conditions);
    }

    private static JsonObject killedByPlayer() {
        JsonObject condition = new JsonObject();
        condition.addProperty("condition", "minecraft:killed_by_player");
        return condition;
    }

    private static JsonObject pool(JsonObject entry, JsonArray conditions) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        pool.add("entries", entries);
        if (!conditions.isEmpty()) {
            pool.add("conditions", conditions);
        }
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

    // -- Recipes -------------------------------------------------------------------------------------------------------

    private void recipes(UmcJsonSink sink) {
        shaped(sink, "riptide_glaive", new String[]{"SCS", "NTN", "SHS"},
                "S", "minecraft:nautilus_shell", "C", "umc:mutant_tidal_core", "N", "minecraft:netherite_ingot",
                "T", "minecraft:trident", "H", "minecraft:heart_of_the_sea");
        shaped(sink, "broodweaver_spinneret", new String[]{"WVW", "NEN", "WTW"},
                "W", "minecraft:cobweb", "V", "umc:mutant_venom_sac", "N", "minecraft:netherite_ingot",
                "E", "minecraft:echo_shard", "T", "minecraft:nether_star");
    }

    private static void shaped(UmcJsonSink sink, String result, String[] pattern, String... key) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", mutantMonsters());
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonObject keys = new JsonObject();
        for (int i = 0; i < key.length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", key[i + 1]);
            keys.add(key[i], ingredient);
        }
        recipe.add("key", keys);
        JsonArray rows = new JsonArray();
        for (String row : pattern) {
            rows.add(row);
        }
        recipe.add("pattern", rows);
        JsonObject output = new JsonObject();
        output.addProperty("count", 1);
        output.addProperty("id", UltimateModCompats.MODID + ":" + result);
        recipe.add("result", output);
        sink.data("recipe/" + result, recipe);
    }

    // -- Tags ----------------------------------------------------------------------------------------------------------

    /** The drowned is an undead zombie that breathes water; the spider is an arthropod (Bane of Arthropods). */
    private void entityTags(UmcJsonSink sink) {
        Map<String, String[]> tags = new LinkedHashMap<>();
        tags.put("minecraft:undead", new String[]{"mutant_drowned"});
        tags.put("minecraft:zombies", new String[]{"mutant_drowned"});
        tags.put("minecraft:can_breathe_under_water", new String[]{"mutant_drowned"});
        tags.put("minecraft:arthropod", new String[]{"mutant_spider"});
        tags.put("mutantmonsters:mutants", new String[]{"mutant_drowned", "mutant_spider"});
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

    /** The glaive takes sword enchantments; both items take Unbreaking and Mending. */
    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        Map<TagKey<Item>, String[]> map = new LinkedHashMap<>();
        map.put(ItemTags.SWORDS, new String[]{"riptide_glaive"});
        map.put(ItemTags.DURABILITY_ENCHANTABLE, new String[]{"riptide_glaive", "broodweaver_spinneret"});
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

    private static String entity(String id) {
        return "entity." + UltimateModCompats.MODID + "." + id;
    }

    private static String item(String id) {
        return "item." + UltimateModCompats.MODID + "." + id;
    }
}

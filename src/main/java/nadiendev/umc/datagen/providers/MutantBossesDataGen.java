package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.function.Function;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.datagen.DataModule;
import nadiendev.umc.mutants.bosses.BossRegistry;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Data of the Mutant Wither and the Mutant Ender Dragon: names, item models, loot tables, recipes and tags. */
public class MutantBossesDataGen implements DataModule {

    @Override
    public void addEnglish(LanguageProvider lang) {
        lang.add("entity.umc.mutant_wither", "The Void Colossus");
        lang.add("entity.umc.mutant_ender_dragon", "The End Hydra");
        lang.add("entity.umc.mutant_ender_dragon.head.0", "End Hydra - Left Head");
        lang.add("entity.umc.mutant_ender_dragon.head.1", "End Hydra - Middle Head");
        lang.add("entity.umc.mutant_ender_dragon.head.2", "End Hydra - Right Head");
        item(lang, "withered_storm_core", "Withered Storm Core", "Special drop of the Void Colossus. Forges the Gravity Staff.");
        item(lang, "gravity_staff", "Gravity Staff", "Hold use to lift the creatures you look at, release to hurl them. Sneak and use to blast everything within 8 blocks away.");
        item(lang, "mutant_star", "Mutant Star", "Beacon payment. Carried, it gives you and nearby players Strength, Resistance, Haste and Regeneration.");
        item(lang, "end_hydra_scale", "End Hydra Scales", "Cracked scales still humming with magenta energy.");
        item(lang, "three_headed_draconic_heart", "Three-Headed Draconic Heart", "Special drop of the End Hydra. Forges the End Hydra Chestplate.");
        lang.add("item.umc.end_hydra_helmet", "End Hydra Helmet");
        lang.add("item.umc.end_hydra_chestplate", "End Hydra Chestplate");
        lang.add("item.umc.end_hydra_leggings", "End Hydra Leggings");
        lang.add("item.umc.end_hydra_boots", "End Hydra Boots");
        lang.add("item.umc.end_hydra_armor.desc", "Full set (the chestplate needs the Draconic Heart): cheats death once, restoring half of your health with Regeneration III, Resistance III and Fire Resistance (5 minute cooldown).");
        lang.add("item.umc.mutant_wither_spawn_egg", "Mutant Wither Spawn Egg");
        lang.add("item.umc.mutant_ender_dragon_spawn_egg", "Mutant Ender Dragon Spawn Egg");
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        lang.add("entity.umc.mutant_wither", "El Coloso del Vacío");
        lang.add("entity.umc.mutant_ender_dragon", "La Hidra del End");
        lang.add("entity.umc.mutant_ender_dragon.head.0", "Hidra del End - Cabeza izquierda");
        lang.add("entity.umc.mutant_ender_dragon.head.1", "Hidra del End - Cabeza central");
        lang.add("entity.umc.mutant_ender_dragon.head.2", "Hidra del End - Cabeza derecha");
        item(lang, "withered_storm_core", "Núcleo de Tormenta Marchita", "Botín especial del Coloso del Vacío. Forja el Bastón de Gravedad.");
        item(lang, "gravity_staff", "Bastón de Gravedad", "Mantén usar para levantar a las criaturas que miras y suelta para lanzarlas. Agáchate y usa para repeler todo en 8 bloques.");
        item(lang, "mutant_star", "Estrella Mutante", "Pago de faro. Llevada encima te da a ti y a los jugadores cercanos Fuerza, Resistencia, Prisa y Regeneración.");
        item(lang, "end_hydra_scale", "Escamas de Hidra del End", "Escamas agrietadas que aún vibran con energía magenta.");
        item(lang, "three_headed_draconic_heart", "Corazón Dracónico de Tres Cabezas", "Botín especial de la Hidra del End. Forja el Peto de Hidra del End.");
        lang.add("item.umc.end_hydra_helmet", "Casco de Hidra del End");
        lang.add("item.umc.end_hydra_chestplate", "Peto de Hidra del End");
        lang.add("item.umc.end_hydra_leggings", "Grebas de Hidra del End");
        lang.add("item.umc.end_hydra_boots", "Botas de Hidra del End");
        lang.add("item.umc.end_hydra_armor.desc", "Set completo (el peto necesita el Corazón Dracónico): te salva de la muerte una vez y te devuelve la mitad de la vida con Regeneración III, Resistencia III y Resistencia al fuego (5 minutos de espera).");
        lang.add("item.umc.mutant_wither_spawn_egg", "Huevo generador de Wither Mutante");
        lang.add("item.umc.mutant_ender_dragon_spawn_egg", "Huevo generador de Dragón del End Mutante");
    }

    @Override
    public void recipes(RecipeOutput output) {
        RecipeOutput out = output.withConditions(new ModLoadedCondition("mutantmonsters"));
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, BossRegistry.GRAVITY_STAFF.get())
                .pattern(" EC").pattern(" NE").pattern("I  ")
                .define('C', BossRegistry.WITHERED_STORM_CORE.get()).define('E', Items.ECHO_SHARD).define('N', Items.NETHER_STAR)
                .define('I', Items.NETHERITE_INGOT)
                .unlockedBy("has_core", has(BossRegistry.WITHERED_STORM_CORE.get()))
                .save(out, recipeId("gravity_staff"));
        // The Withered Storm Core only forges the Gravity Staff: the Mutant Star is made from a beacon instead.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, BossRegistry.MUTANT_STAR.get())
                .pattern(" S ").pattern("NBN").pattern(" S ")
                .define('B', Items.BEACON).define('N', Items.NETHER_STAR).define('S', BossRegistry.END_HYDRA_SCALE.get())
                .unlockedBy("has_scale", has(BossRegistry.END_HYDRA_SCALE.get()))
                .save(out, recipeId("mutant_star"));
        armor(out, BossRegistry.END_HYDRA_HELMET.get(), "SSS", "S S", null);
        armor(out, BossRegistry.END_HYDRA_LEGGINGS.get(), "SSS", "S S", "S S");
        armor(out, BossRegistry.END_HYDRA_BOOTS.get(), "S S", "S S", null);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, BossRegistry.END_HYDRA_CHESTPLATE.get())
                .pattern("SDS").pattern("SHS").pattern("SNS")
                .define('S', BossRegistry.END_HYDRA_SCALE.get()).define('H', BossRegistry.THREE_HEADED_DRACONIC_HEART.get())
                .define('D', Items.DRAGON_BREATH).define('N', Items.NETHERITE_CHESTPLATE)
                .unlockedBy("has_heart", has(BossRegistry.THREE_HEADED_DRACONIC_HEART.get()))
                .save(out, recipeId("end_hydra_chestplate"));
    }

    private static void armor(RecipeOutput out, Item result, String a, String b, String c) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result).pattern(a).pattern(b);
        if (c != null) {
            builder.pattern(c);
        }
        builder.define('S', BossRegistry.END_HYDRA_SCALE.get())
                .unlockedBy("has_scale", has(BossRegistry.END_HYDRA_SCALE.get()))
                .save(out, recipeId(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(result).getPath()));
    }

    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        tags.apply(ItemTags.BEACON_PAYMENT_ITEMS).addOptional(umc("mutant_star"));
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (String id : new String[]{"withered_storm_core", "mutant_star", "end_hydra_scale", "three_headed_draconic_heart",
                "end_hydra_helmet", "end_hydra_chestplate", "end_hydra_leggings", "end_hydra_boots"}) {
            sink.assets("models/item/" + id, itemModel("minecraft:item/generated", id));
        }
        sink.assets("models/item/gravity_staff", itemModel("minecraft:item/handheld", "gravity_staff"));
        for (String egg : new String[]{"mutant_wither_spawn_egg", "mutant_ender_dragon_spawn_egg"}) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + egg, model);
        }
        sink.data("loot_table/entities/mutant_wither", lootTable(conditions("mutantmonsters"),
                special("umc:withered_storm_core"),
                pool(item("minecraft:nether_star", 1, 2), 1.0F),
                pool(item("minecraft:wither_skeleton_skull", 1, 3), 0.6F),
                pool(item("minecraft:obsidian", 4, 12), 1.0F)));
        sink.data("loot_table/entities/mutant_ender_dragon", lootTable(conditions("mutantmonsters"),
                pool(item("umc:end_hydra_scale", 8, 14), 1.0F),
                special("umc:three_headed_draconic_heart"),
                pool(item("minecraft:dragon_breath", 2, 6), 1.0F)));
    }

    // Helpers shared with the Twilight Forest module.

    static ResourceLocation umc(String path) {
        return ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, path);
    }

    static ResourceLocation recipeId(String path) {
        return umc("mutant_bosses/" + path);
    }

    static net.minecraft.advancements.Criterion<?> has(ItemLike item) {
        return net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    static void item(LanguageProvider lang, String id, String name, String desc) {
        lang.add("item.umc." + id, name);
        lang.add("item.umc." + id + ".desc", desc);
    }

    static JsonObject itemModel(String parent, String texture) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", UltimateModCompats.MODID + ":item/" + texture);
        model.add("textures", textures);
        return model;
    }

    /** {@code neoforge:conditions} that need every one of {@code mods}. */
    static JsonArray conditions(String... mods) {
        JsonArray array = new JsonArray();
        for (String mod : mods) {
            JsonObject condition = new JsonObject();
            condition.addProperty("type", "neoforge:mod_loaded");
            condition.addProperty("modid", mod);
            array.add(condition);
        }
        return array;
    }

    static JsonObject lootTable(JsonArray conditions, JsonObject... pools) {
        JsonObject table = new JsonObject();
        table.add("neoforge:conditions", conditions);
        table.addProperty("type", "minecraft:entity");
        JsonArray array = new JsonArray();
        for (JsonObject pool : pools) {
            array.add(pool);
        }
        table.add("pools", array);
        return table;
    }

    /** One roll of {@code entry}, kept with {@code chance} (1 for always). */
    static JsonObject pool(JsonObject entry, float chance) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        JsonArray entries = new JsonArray();
        entries.add(entry);
        pool.add("entries", entries);
        if (chance < 1.0F) {
            JsonArray conditions = new JsonArray();
            JsonObject random = new JsonObject();
            random.addProperty("condition", "minecraft:random_chance");
            random.addProperty("chance", chance);
            conditions.add(random);
            pool.add("conditions", conditions);
        }
        return pool;
    }

    /** The special drop of a mutant boss: one {@code id}, 0.1% chance, only when a player made the kill. */
    static JsonObject special(String id) {
        JsonObject pool = pool(item(id, 1, 1), 1.0F);
        JsonArray conditions = new JsonArray();
        JsonObject killed = new JsonObject();
        killed.addProperty("condition", "minecraft:killed_by_player");
        conditions.add(killed);
        conditions.add(specialChance());
        pool.add("conditions", conditions);
        return pool;
    }

    /** The {@code random_chance} condition of every mutant special drop ({@code MutantsRegistry.SPECIAL_DROP_CHANCE}). */
    static JsonObject specialChance() {
        JsonObject random = new JsonObject();
        random.addProperty("condition", "minecraft:random_chance");
        random.addProperty("chance", nadiendev.umc.mutants.MutantsRegistry.SPECIAL_DROP_CHANCE);
        return random;
    }

    static JsonObject item(String id, int min, int max) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", id);
        if (min != 1 || max != 1) {
            JsonObject count = new JsonObject();
            count.addProperty("type", "minecraft:uniform");
            count.addProperty("min", min);
            count.addProperty("max", max);
            JsonObject function = new JsonObject();
            function.addProperty("function", "minecraft:set_count");
            function.add("count", count);
            JsonArray functions = new JsonArray();
            functions.add(function);
            entry.add("functions", functions);
        }
        return entry;
    }

    /** An entry that rolls another loot table, used to keep the loot (and progression items) of the original boss. */
    static JsonObject table(String id) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:loot_table");
        entry.addProperty("value", id);
        return entry;
    }
}

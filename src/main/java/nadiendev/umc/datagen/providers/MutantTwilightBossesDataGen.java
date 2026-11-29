package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.function.Function;
import nadiendev.umc.datagen.DataModule;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Data of the Twilight Forest mutant bosses. Everything is written as plain JSON gated on Mutant Monsters and Twilight
 * Forest, so this module never loads a Twilight Forest class and works whether or not it is present during datagen.
 */
public class MutantTwilightBossesDataGen implements DataModule {

    private static final String[] GENERATED = {"titanic_serpent_scale", "archnecromancer_phylactery", "abyssal_minotaur_horn",
            "primordial_hydra_fang", "everfrost_heart", "leviathan_tear", "heart_of_the_storm", "crown_of_eternal_winter", "thunder_god_chestplate", "mutant_hydra_meat"};
    private static final String[] HANDHELD = {"mutant_naga_fang", "scepter_of_the_mutant_legion", "minoshroom_seismic_axe", "nine_maw_bow",
            "carminite_cannon"};
    private static final String[] EGGS = {"mutant_naga", "mutant_lich", "mutant_minoshroom", "mutant_hydra", "mutant_ur_ghast", "mutant_snow_queen", "mutant_thor"};

    @Override
    public void addEnglish(LanguageProvider lang) {
        lang.add("entity.umc.mutant_naga", "The Titanic Serpent");
        lang.add("entity.umc.mutant_lich", "The Archnecromancer");
        lang.add("entity.umc.mutant_minoshroom", "The Abyssal Minotaur");
        lang.add("entity.umc.mutant_hydra", "The Primordial Hydra");
        lang.add("entity.umc.mutant_hydra.head", "Primordial Hydra - Head %s");
        lang.add("entity.umc.mutant_ur_ghast", "The Crimson Leviathan");
        lang.add("entity.umc.mutant_snow_queen", "The Glacial Empress");
        lang.add("entity.umc.mutant_thor", "Lord of the Storm");
        lang.add("entity.umc.glacial_clone", "Ice Clone");
        lang.add("entity.umc.necro_orb", "Runic Soul Orb");
        lang.add("entity.umc.carminite_grenade", "Carminite Grenade");
        lang.add("entity.umc.thrown_mjolnir", "Thor's Mace");
        lang.add("entity.umc.lesser_mutant_zombie", "Lesser Mutant Zombie");
        lang.add("entity.umc.mutant_bodyguard", "Mutated Undead Bodyguard");
        lang.add("effect.umc.paralysis", "Paralysis");
        MutantBossesDataGen.item(lang, "titanic_serpent_scale", "Titanic Serpent Scale", "Special drop of the Titanic Serpent. Forges the Mutant Naga Fang.");
        MutantBossesDataGen.item(lang, "archnecromancer_phylactery", "Archnecromancer's Phylactery", "Special drop of the Archnecromancer. Forges the Scepter of the Mutant Legion.");
        MutantBossesDataGen.item(lang, "abyssal_minotaur_horn", "Abyssal Minotaur Horn", "Special drop of the Abyssal Minotaur. Forges the Minoshroom Seismic Axe.");
        MutantBossesDataGen.item(lang, "primordial_hydra_fang", "Primordial Hydra Fang", "Special drop of the Primordial Hydra. Forges the Nine-Maw Bow.");
        MutantBossesDataGen.item(lang, "everfrost_heart", "Everfrost Heart", "Special drop of the Glacial Empress. Forges the Crown of Eternal Winter.");
        MutantBossesDataGen.item(lang, "mutant_naga_fang", "Mutant Naga Fang", "Longsword: each hit in a row (2 s window, up to 8) deals +1.5 damage and swings 12% faster.");
        MutantBossesDataGen.item(lang, "scepter_of_the_mutant_legion", "Scepter of the Mutant Legion", "Hold use for a 20-block beam that drains 3 health and heals you. Sneak and use to raise two mutated undead bodyguards (30 s cooldown).");
        MutantBossesDataGen.item(lang, "minoshroom_seismic_axe", "Minoshroom Seismic Axe", "Use on the ground: a shockwave deals 9 damage and launches enemies within 6 blocks (3 s cooldown). Sneak to strip logs.");
        MutantBossesDataGen.item(lang, "mutant_hydra_meat", "Mutant Hydra Meat", "Never runs out: every bite feeds you and gives Regeneration III, then it grows back for a minute.");
        MutantBossesDataGen.item(lang, "nine_maw_bow", "Nine-Maw Bow", "Needs no arrows. Fires a fan of five to nine burning arrows, more the longer it is drawn.");
        MutantBossesDataGen.item(lang, "leviathan_tear", "Leviathan Tear", "Special drop of the Crimson Leviathan. Forges the Carminite Cannon.");
        MutantBossesDataGen.item(lang, "carminite_cannon", "Carminite Cannon", "Fires red energy grenades that burst without breaking blocks.");
        MutantBossesDataGen.item(lang, "crown_of_eternal_winter", "Crown of Eternal Winter", "Frost walker, immunity to cold and frost, and your hits slow and freeze your enemies.");
        MutantBossesDataGen.item(lang, "thor_mace", "Thor's Mace", "Hold use and release to throw it: it comes back and chains lightning.");
        MutantBossesDataGen.item(lang, "heart_of_the_storm", "Heart of the Storm", "Special drop of the Lord of the Storm. Forges Thor's Mace.");
        MutantBossesDataGen.item(lang, "thunder_god_chestplate", "Thunder God Chestplate", "Immunity to lightning.");
        lang.add("block.umc.mutant_thor_trophy", "Mutant Thor Trophy");
        for (String egg : EGGS) {
            lang.add("item.umc." + egg + "_spawn_egg", eggName(egg) + " Spawn Egg");
        }
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        lang.add("entity.umc.mutant_naga", "La Serpiente Titánica");
        lang.add("entity.umc.mutant_lich", "El Archinigromante");
        lang.add("entity.umc.mutant_minoshroom", "El Minotauro Abisal");
        lang.add("entity.umc.mutant_hydra", "La Hidra Primordial");
        lang.add("entity.umc.mutant_hydra.head", "Hidra Primordial - Cabeza %s");
        lang.add("entity.umc.mutant_ur_ghast", "El Leviatán Carmesí");
        lang.add("entity.umc.mutant_snow_queen", "La Emperatriz Glacial");
        lang.add("entity.umc.mutant_thor", "Señor de la Tormenta");
        lang.add("entity.umc.glacial_clone", "Clon de Hielo");
        lang.add("entity.umc.necro_orb", "Orbe de Alma Rúnico");
        lang.add("entity.umc.carminite_grenade", "Granada de Carminita");
        lang.add("entity.umc.thrown_mjolnir", "Maza de Thor");
        lang.add("entity.umc.lesser_mutant_zombie", "Zombi Mutante Menor");
        lang.add("entity.umc.mutant_bodyguard", "Guardaespaldas No Muerto Mutado");
        lang.add("effect.umc.paralysis", "Parálisis");
        MutantBossesDataGen.item(lang, "titanic_serpent_scale", "Escama de la Serpiente Titánica", "Botín especial de la Serpiente Titánica. Forja el Colmillo de Naga Mutante.");
        MutantBossesDataGen.item(lang, "archnecromancer_phylactery", "Filacteria del Archinigromante", "Botín especial del Archinigromante. Forja el Cetro de la Legión Mutante.");
        MutantBossesDataGen.item(lang, "abyssal_minotaur_horn", "Cuerno del Minotauro Abisal", "Botín especial del Minotauro Abisal. Forja el Hacha Sísmica del Minoshroom.");
        MutantBossesDataGen.item(lang, "primordial_hydra_fang", "Colmillo de la Hidra Primordial", "Botín especial de la Hidra Primordial. Forja el Arco de las Nueve Fauces.");
        MutantBossesDataGen.item(lang, "everfrost_heart", "Corazón de Escarcha Eterna", "Botín especial de la Emperatriz Glacial. Forja la Corona del Invierno Eterno.");
        MutantBossesDataGen.item(lang, "mutant_naga_fang", "Colmillo de Naga Mutante", "Espada larga: cada golpe seguido (2 s entre golpes, hasta 8) hace +1,5 de daño y pega un 12% más rápido.");
        MutantBossesDataGen.item(lang, "scepter_of_the_mutant_legion", "Cetro de la Legión Mutante", "Mantén usar para un rayo de 20 bloques que quita 3 de vida y te cura. Agáchate y usa para alzar dos guardaespaldas no muertos mutados (30 s de espera).");
        MutantBossesDataGen.item(lang, "minoshroom_seismic_axe", "Hacha Sísmica del Minoshroom", "Úsala en el suelo: una onda expansiva hace 9 de daño y lanza a los enemigos en 6 bloques (3 s de espera). Agáchate para descortezar troncos.");
        MutantBossesDataGen.item(lang, "mutant_hydra_meat", "Carne de Hidra Mutante", "Nunca se acaba: cada bocado alimenta y da Regeneración III; luego tarda un minuto en volver a crecer.");
        MutantBossesDataGen.item(lang, "nine_maw_bow", "Arco de las Nueve Fauces", "No necesita flechas. Dispara un abanico de cinco a nueve flechas ardientes, más cuanto más se tensa.");
        MutantBossesDataGen.item(lang, "leviathan_tear", "Lágrima de Leviatán", "Botín especial del Leviatán Carmesí. Forja el Cañón de Carminita.");
        MutantBossesDataGen.item(lang, "carminite_cannon", "Cañón de Carminita", "Dispara granadas de energía roja que estallan sin romper bloques.");
        MutantBossesDataGen.item(lang, "crown_of_eternal_winter", "Corona del Invierno Eterno", "Paso helado, inmunidad al frío y la escarcha, y tus golpes ralentizan y congelan a los enemigos.");
        MutantBossesDataGen.item(lang, "thor_mace", "Maza de Thor", "Mantén usar y suelta para lanzarlo: vuelve y encadena rayos.");
        MutantBossesDataGen.item(lang, "heart_of_the_storm", "Corazón de la Tormenta", "Botín especial del Señor de la Tormenta. Forja la Maza de Thor.");
        MutantBossesDataGen.item(lang, "thunder_god_chestplate", "Peto del Dios del Trueno", "Inmunidad a los rayos.");
        lang.add("block.umc.mutant_thor_trophy", "Trofeo de Thor Mutante");
        String[] names = {"Naga Mutante", "Lich Mutante", "Minoshroom Mutante", "Hidra Mutante", "Ur-Ghast Mutante", "Reina de las Nieves Mutante", "Thor Mutante"};
        for (int i = 0; i < EGGS.length; i++) {
            lang.add("item.umc." + EGGS[i] + "_spawn_egg", "Huevo generador de " + names[i]);
        }
    }

    private static String eggName(String id) {
        return switch (id) {
            case "mutant_naga" -> "Mutant Naga";
            case "mutant_lich" -> "Mutant Lich";
            case "mutant_minoshroom" -> "Mutant Minoshroom";
            case "mutant_hydra" -> "Mutant Hydra";
            case "mutant_ur_ghast" -> "Mutant Ur-Ghast";
            case "mutant_snow_queen" -> "Mutant Snow Queen";
            default -> "Mutant Thor";
        };
    }

    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        tags.apply(ItemTags.FREEZE_IMMUNE_WEARABLES).addOptional(MutantBossesDataGen.umc("crown_of_eternal_winter"));
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (String id : GENERATED) {
            sink.assets("models/item/" + id, MutantBossesDataGen.itemModel("minecraft:item/generated", id));
        }
        for (String id : HANDHELD) {
            sink.assets("models/item/" + id, MutantBossesDataGen.itemModel("minecraft:item/handheld", id));
        }
        sink.assets("models/item/thor_mace", MjolnirModels.itemModel("umc:item/thor_mace"));
        for (String egg : EGGS) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + egg + "_spawn_egg", model);
        }
        this.trophy(sink);
        JsonArray both = MutantBossesDataGen.conditions("mutantmonsters", "twilightforest");
        // Each mutant drops one special item (only to a player) and keeps the loot of the original boss (trophy included).
        loot(sink, "mutant_naga", both, MutantBossesDataGen.special("umc:titanic_serpent_scale"),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/naga"), 1.0F));
        loot(sink, "mutant_lich", both, MutantBossesDataGen.special("umc:archnecromancer_phylactery"),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/lich"), 1.0F));
        loot(sink, "mutant_minoshroom", both, MutantBossesDataGen.special("umc:abyssal_minotaur_horn"),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/minoshroom"), 1.0F));
        loot(sink, "mutant_hydra", both, MutantBossesDataGen.special("umc:primordial_hydra_fang"),
                MutantBossesDataGen.pool(MutantBossesDataGen.item("umc:mutant_hydra_meat", 1, 1), 0.25F),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/hydra"), 1.0F));
        loot(sink, "mutant_ur_ghast", both, MutantBossesDataGen.special("umc:leviathan_tear"),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/ur_ghast"), 1.0F));
        loot(sink, "mutant_snow_queen", both, MutantBossesDataGen.special("umc:everfrost_heart"),
                MutantBossesDataGen.pool(MutantBossesDataGen.table("twilightforest:entities/snow_queen"), 1.0F));
        loot(sink, "mutant_thor", both, MutantBossesDataGen.special("umc:heart_of_the_storm"),
                MutantBossesDataGen.pool(MutantBossesDataGen.item("umc:mutant_thor_trophy", 1, 1), 1.0F),
                MutantBossesDataGen.pool(MutantBossesDataGen.item("minecraft:netherite_ingot", 2, 4), 1.0F));
        JsonObject blockLoot = MutantBossesDataGen.lootTable(both, MutantBossesDataGen.pool(MutantBossesDataGen.item("umc:mutant_thor_trophy", 1, 1), 1.0F));
        blockLoot.addProperty("type", "minecraft:block");
        sink.data("loot_table/blocks/mutant_thor_trophy", blockLoot);

        // The unique item of each mutant: its special drop + the trophy of the original boss + end-game materials.
        recipe(sink, "mutant_naga_fang", both, new String[]{" T ", "NFN", " R "}, "umc:mutant_naga_fang",
                'T', "umc:titanic_serpent_scale", 'N', "twilightforest:naga_scale", 'F', "minecraft:netherite_sword", 'R', "twilightforest:naga_trophy");
        recipe(sink, "scepter_of_the_mutant_legion", both, new String[]{"LPZ", " S ", " R "}, "umc:scepter_of_the_mutant_legion",
                'L', "twilightforest:lifedrain_scepter", 'P', "umc:archnecromancer_phylactery", 'Z', "twilightforest:zombie_scepter",
                'S', "minecraft:nether_star", 'R', "twilightforest:lich_trophy");
        recipe(sink, "minoshroom_seismic_axe", both, new String[]{"IHI", " A ", " R "}, "umc:minoshroom_seismic_axe",
                'I', "minecraft:netherite_ingot", 'H', "umc:abyssal_minotaur_horn", 'A', "twilightforest:diamond_minotaur_axe",
                'R', "twilightforest:minoshroom_trophy");
        recipe(sink, "nine_maw_bow", both, new String[]{"BFB", "NWN", "BRB"}, "umc:nine_maw_bow",
                'B', "twilightforest:fiery_blood", 'F', "umc:primordial_hydra_fang", 'N', "minecraft:netherite_ingot", 'W', "minecraft:bow",
                'R', "twilightforest:hydra_trophy");
        recipe(sink, "carminite_cannon", both, new String[]{"CTC", "NFN", " R "}, "umc:carminite_cannon",
                'C', "twilightforest:carminite", 'T', "umc:leviathan_tear", 'N', "minecraft:netherite_ingot", 'F', "twilightforest:fiery_tears",
                'R', "twilightforest:ur_ghast_trophy");
        recipe(sink, "crown_of_eternal_winter", both, new String[]{"BEB", "IHI", " R "}, "umc:crown_of_eternal_winter",
                'B', "minecraft:blue_ice", 'E', "umc:everfrost_heart", 'I', "twilightforest:ice_bomb", 'H', "minecraft:netherite_helmet",
                'R', "twilightforest:snow_queen_trophy");
        recipe(sink, "thor_mace", both, new String[]{"IHI", "ISI", " R "}, "umc:thor_mace",
                'I', "minecraft:netherite_ingot", 'H', "umc:heart_of_the_storm", 'S', "minecraft:nether_star", 'R', "minecraft:lightning_rod");
        // No longer made from the Heart of the Storm (that forges the Mjölnir only).
        recipe(sink, "thunder_god_chestplate", both, new String[]{"R R", "RSR", "RCR"}, "umc:thunder_god_chestplate",
                'R', "minecraft:lightning_rod", 'S', "minecraft:nether_star", 'C', "minecraft:netherite_chestplate");
    }

    private static void loot(UmcJsonSink sink, String entity, JsonArray conditions, JsonObject... pools) {
        sink.data("loot_table/entities/" + entity, MutantBossesDataGen.lootTable(conditions, pools));
    }

    /** A shaped recipe; {@code keys} alternates key characters and item ids. */
    private static void recipe(UmcJsonSink sink, String id, JsonArray conditions, String[] pattern, String result, Object... keys) {
        JsonObject recipe = new JsonObject();
        recipe.add("neoforge:conditions", conditions);
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonArray rows = new JsonArray();
        for (String row : pattern) {
            rows.add(row);
        }
        recipe.add("pattern", rows);
        JsonObject key = new JsonObject();
        for (int i = 0; i < keys.length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", (String) keys[i + 1]);
            key.add(String.valueOf(keys[i]), ingredient);
        }
        recipe.add("key", key);
        JsonObject out = new JsonObject();
        out.addProperty("id", result);
        out.addProperty("count", 1);
        recipe.add("result", out);
        sink.data("recipe/mutant_bosses/" + id, recipe);
    }

    /** The trophy block: a blockstate turning with its facing, a head-shaped model and its item model. */
    private void trophy(UmcJsonSink sink) {
        JsonObject variants = new JsonObject();
        String[] facings = {"north", "east", "south", "west"};
        for (int i = 0; i < 4; i++) {
            JsonObject variant = new JsonObject();
            variant.addProperty("model", "umc:block/mutant_thor_trophy");
            if (i > 0) {
                variant.addProperty("y", i * 90);
            }
            variants.add("facing=" + facings[i], variant);
        }
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        sink.assets("blockstates/mutant_thor_trophy", state);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/block");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", "umc:block/mutant_thor_trophy");
        textures.addProperty("particle", "umc:block/mutant_thor_trophy");
        model.add("textures", textures);
        JsonArray elements = new JsonArray();
        elements.add(cube(4, 0, 4, 12, 8, 12));
        elements.add(cube(4, 0, 2, 12, 4, 4));
        elements.add(cube(5, 8, 5, 11, 10, 11));
        elements.add(cube(1, 6, 7, 4, 8, 9));
        elements.add(cube(12, 6, 7, 15, 8, 9));
        elements.add(cube(1, 8, 7, 3, 12, 9));
        elements.add(cube(13, 8, 7, 15, 12, 9));
        model.add("elements", elements);
        sink.assets("models/block/mutant_thor_trophy", model);

        JsonObject item = new JsonObject();
        item.addProperty("parent", "umc:block/mutant_thor_trophy");
        sink.assets("models/item/mutant_thor_trophy", item);
    }

    private static JsonObject cube(float x1, float y1, float z1, float x2, float y2, float z2) {
        JsonObject element = new JsonObject();
        JsonArray from = new JsonArray();
        from.add(x1);
        from.add(y1);
        from.add(z1);
        JsonArray to = new JsonArray();
        to.add(x2);
        to.add(y2);
        to.add(z2);
        element.add("from", from);
        element.add("to", to);
        JsonObject faces = new JsonObject();
        for (String face : new String[]{"north", "south", "east", "west", "up", "down"}) {
            JsonObject f = new JsonObject();
            JsonArray uv = new JsonArray();
            boolean side = face.equals("north") || face.equals("south");
            boolean ew = face.equals("east") || face.equals("west");
            float u1 = side ? x1 : ew ? z1 : x1;
            float u2 = side ? x2 : ew ? z2 : x2;
            float v1 = side || ew ? 16 - y2 : z1;
            float v2 = side || ew ? 16 - y1 : z2;
            uv.add(u1);
            uv.add(v1);
            uv.add(u2);
            uv.add(v2);
            f.add("uv", uv);
            f.addProperty("texture", "#all");
            faces.add(face, f);
        }
        element.add("faces", faces);
        return element;
    }

}

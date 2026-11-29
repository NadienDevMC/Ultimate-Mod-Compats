package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.function.Function;
import nadiendev.umc.UltimateModCompats;
import nadiendev.umc.mutants.ultimatebosses.endgame.UBEndgameSpec;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import nadiendev.umc.datagen.DataModule;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile;
import nadiendev.umc.mutants.ultimatebosses.MutantUBProfile.LootSpec;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Names, item models and loot tables of the mutant Ultimate Bosses bosses. Only plain ids are used here, so it runs
 * without Ultimate Bosses; the loot tables only load with Ultimate Bosses and Mutant Monsters installed.
 */
public class MutantUltimateBossesDataGen implements DataModule {

    @Override
    public void addEnglish(LanguageProvider lang) {
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            String name = "Mutant " + profile.english();
            lang.add(entityKey(profile), name);
            lang.add(itemKey(profile.eggId()), name + " Spawn Egg");
            lang.add(itemKey(profile.coreId()), name + " Core");
        }
        for (Endgame item : Endgame.values()) {
            lang.add(itemKey(item.spec.id()), item.english);
            lang.add(itemKey(item.spec.id()) + ".desc", item.englishDesc);
            lang.add(itemKey(item.spec.id()) + ".desc2", item.englishDesc2);
        }
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            String name = profile.spanish() + " mutante";
            lang.add(entityKey(profile), name);
            lang.add(itemKey(profile.eggId()), "Huevo generador de " + name);
            lang.add(itemKey(profile.coreId()), "Núcleo de " + name);
        }
        for (Endgame item : Endgame.values()) {
            lang.add(itemKey(item.spec.id()), item.spanish);
            lang.add(itemKey(item.spec.id()) + ".desc", item.spanishDesc);
            lang.add(itemKey(item.spec.id()) + ".desc2", item.spanishDesc2);
        }
    }

    @Override
    public void itemTags(Function<TagKey<Item>, IntrinsicTagAppender<Item>> tags) {
        for (Endgame item : Endgame.values()) {
            for (TagKey<Item> tag : item.tags) {
                tags.apply(tag).addOptional(ResourceLocation.fromNamespaceAndPath(UltimateModCompats.MODID, item.spec.id()));
            }
        }
    }

    @Override
    public void json(UmcJsonSink sink) {
        for (MutantUBProfile profile : MutantUBProfile.values()) {
            JsonObject egg = new JsonObject();
            egg.addProperty("parent", "minecraft:item/template_spawn_egg");
            sink.assets("models/item/" + profile.eggId(), egg);

            JsonObject core = new JsonObject();
            core.addProperty("parent", "minecraft:item/generated");
            JsonObject layers = new JsonObject();
            layers.addProperty("layer0", UltimateModCompats.MODID + ":item/ultimatebosses/" + profile.coreId());
            core.add("textures", layers);
            sink.assets("models/item/" + profile.coreId(), core);

            sink.data("loot_table/entities/" + profile.mutantId(), lootTable(profile));
        }
        for (Endgame item : Endgame.values()) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", item.spec.handheld() ? "minecraft:item/handheld" : "minecraft:item/generated");
            JsonObject layers = new JsonObject();
            layers.addProperty("layer0", UltimateModCompats.MODID + ":" + item.spec.texture());
            model.add("textures", layers);
            // Pikachu's Attack Mace (Pikachu Empresario) is the user's 3D Mjolnir from Blockbench, the same model as Thor's Mutant Mjolnir.
            sink.assets("models/item/" + item.spec.id(), item == Endgame.PIKACHU_EMPRESARIO
                    ? MjolnirModels.itemModel(UltimateModCompats.MODID + ":" + item.spec.texture()) : model);
            if (item != Endgame.PIKACHU_EMPRESARIO) {
                // Pikachu's Attack Mace (Pikachu Empresario) is not crafted: the Wandering Trader sells it (UBWanderingTrades).
                sink.data("recipe/mutant_ultimatebosses/" + item.spec.id(), recipe(item));
            }
        }
    }

    /** The shaped recipe of an end-game item: its boss' core in the middle, with netherite and rare materials. */
    private static JsonObject recipe(Endgame item) {
        JsonObject recipe = new JsonObject();
        JsonArray conditions = new JsonArray();
        conditions.add(modLoaded("ultimatebosses"));
        conditions.add(modLoaded("mutantmonsters"));
        JsonObject exists = new JsonObject();
        exists.addProperty("type", "neoforge:item_exists");
        exists.addProperty("item", UltimateModCompats.MODID + ":" + item.spec.id());
        conditions.add(exists);
        recipe.add("neoforge:conditions", conditions);
        recipe.addProperty("type", "minecraft:crafting_shaped");
        recipe.addProperty("category", "equipment");
        JsonArray rows = new JsonArray();
        for (String row : item.pattern) {
            rows.add(row);
        }
        recipe.add("pattern", rows);
        JsonObject key = new JsonObject();
        JsonObject core = new JsonObject();
        core.addProperty("item", UltimateModCompats.MODID + ":" + item.spec.profile().coreId());
        key.add("C", core);
        for (int i = 0; i < item.keys.length; i += 2) {
            JsonObject ingredient = new JsonObject();
            ingredient.addProperty("item", item.keys[i + 1]);
            key.add(item.keys[i], ingredient);
        }
        recipe.add("key", key);
        JsonObject result = new JsonObject();
        result.addProperty("id", UltimateModCompats.MODID + ":" + item.spec.id());
        result.addProperty("count", 1);
        recipe.add("result", result);
        return recipe;
    }

    private static final String NETHERITE = "minecraft:netherite_ingot";
    private static final String STAR = "minecraft:nether_star";
    private static final String BREATH = "minecraft:dragon_breath";
    private static final String ECHO = "minecraft:echo_shard";
    private static final String CURSED = "ultimatebosses:cursed_diamond";

    /**
     * Names, tooltips (power and cooldown), recipe and tags of the end-game item of each boss. In the recipe {@code C} is
     * always the boss' core; {@code keys} alternates the other key letters and item ids.
     */
    private enum Endgame {
        CHILL(UBEndgameSpec.CHILL, "Chill Toxin Flask", "Use: drops a toxic cloud (Poison II, Slowness II) where you look.",
                "While held you are immune to poison. Cooldown 12 s.",
                "Frasco de Toxina Chill", "Usar: suelta una nube tóxica (Veneno II, Lentitud II) donde miras.",
                "Mientras lo sostienes eres inmune al veneno. Enfriamiento 12 s.",
                new String[]{"FDF", "NCN", "FSF"}, new String[]{"F", "minecraft:fermented_spider_eye", "D", BREATH, "N", NETHERITE, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        MIGUEL(UBEndgameSpec.MIGUEL, "Horn of the Dark Roar", "Use: roars at enemies within 10 blocks: Darkness, Blindness, Nausea, Weakness.",
                "Knocks them back. Cooldown 30 s.",
                "Cuerno del Rugido Oscuro", "Usar: ruge a los enemigos a 10 bloques: Oscuridad, Ceguera, Náusea, Debilidad.",
                "Los empuja hacia atrás. Enfriamiento 30 s.",
                new String[]{"EGE", "NCN", "ESE"}, new String[]{"E", ECHO, "G", "minecraft:goat_horn", "N", NETHERITE, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        PIKACHU_EMPRESARIO(UBEndgameSpec.PIKACHU_EMPRESARIO, "Pikachu's Attack Mace",
                "Hold use and release to throw it: it flies back to you and chains lightning to the enemies it hits.",
                "Thor's hammer. Sold by the Wandering Trader. Without Twilight Forest: pay 1 emerald for lightning on 4 enemies.",
                "Maza de Ataque de Pikachu", "Mantén usar y suelta para lanzarla: vuelve a ti y encadena rayos a los enemigos que golpea.",
                "El martillo de Thor. Lo vende el vendedor ambulante. Sin Twilight Forest: paga 1 esmeralda por un rayo sobre 4 enemigos.",
                new String[]{"RBR", "NCN", "GSG"}, new String[]{"R", "minecraft:lightning_rod", "B", "minecraft:emerald_block", "N", NETHERITE,
                "G", "minecraft:gold_block", "S", STAR},
                ItemTags.SWORDS),
        CULT_LOVATO(UBEndgameSpec.CULT_LOVATO, "Frostsong Staff", "Use: fires a sonic boom (14 damage) that freezes and slows what it hits.",
                "Range 20 blocks. Cooldown 5 s.",
                "Bastón Canción de Escarcha", "Usar: dispara un estallido sónico (14 de daño) que congela y ralentiza lo que golpea.",
                "Alcance 20 bloques. Enfriamiento 5 s.",
                new String[]{"EIE", "NCN", "BSB"}, new String[]{"E", ECHO, "I", "minecraft:blue_ice", "N", NETHERITE, "B", "minecraft:breeze_rod", "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        CULT_OWNER(UBEndgameSpec.CULT_OWNER, "Mirror Ward Chestplate", "Reflects projectiles: you take no damage and the shooter takes half, with Wither II.",
                "Once every 3 s. Better than netherite.",
                "Peto del Escudo Espejo", "Refleja proyectiles: no recibes daño y el tirador recibe la mitad, con Descomposición II.",
                "Una vez cada 3 s. Mejor que la netherita.",
                new String[]{"ECE", "WPW", "ESE"}, new String[]{"E", ECHO, "W", "minecraft:wither_rose", "P", "minecraft:netherite_chestplate", "S", STAR},
                ItemTags.CHEST_ARMOR),
        HEROBRINE(UBEndgameSpec.HEROBRINE, "Crown of Herobrine", "Night vision; monsters within 24 blocks glow.",
                "Whoever hurts you is struck by lightning (8 damage). Cooldown 5 s.",
                "Corona de Herobrine", "Visión nocturna; los monstruos a 24 bloques brillan.",
                "Quien te hiere recibe un rayo (8 de daño). Enfriamiento 5 s.",
                new String[]{"KCK", "KHK", "NSN"}, new String[]{"K", CURSED, "H", "minecraft:netherite_helmet", "N", NETHERITE, "S", STAR},
                ItemTags.HEAD_ARMOR),
        HEROBRINE_WARRIOR(UBEndgameSpec.HEROBRINE_WARRIOR, "Berserker Greataxe", "Berserk: deals up to 60% more damage the lower your health is.",
                "A netherite-grade axe that hits harder.",
                "Gran Hacha Berserker", "Furia: hace hasta un 60% más de daño cuanta menos vida tienes.",
                "Un hacha de grado netherita que pega más fuerte.",
                new String[]{"KCK", "KAK", "NSN"}, new String[]{"K", CURSED, "A", "minecraft:netherite_axe", "N", NETHERITE, "S", STAR},
                ItemTags.AXES),
        HEROBRINE_MAGE(UBEndgameSpec.HEROBRINE_MAGE, "Fang Ring Grimoire", "Use: two rings of evoker fangs around you. Sneak and use: a line of fangs.",
                "Cooldown 6 s.",
                "Grimorio del Anillo de Colmillos", "Usar: dos anillos de colmillos de evocador a tu alrededor. Agáchate y usa: una línea de colmillos.",
                "Enfriamiento 6 s.",
                new String[]{"KTK", "BCB", "KSK"}, new String[]{"K", CURSED, "T", "minecraft:totem_of_undying", "B", "minecraft:book", "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        HEROBRINE_BUILDER(UBEndgameSpec.HEROBRINE_BUILDER, "Builder's Wrecking Hammer", "Mines 3x3 on the face you dig.",
                "Sneak to mine a single block.",
                "Martillo Demoledor del Constructor", "Pica en 3x3 sobre la cara que minas.",
                "Agáchate para picar un solo bloque.",
                new String[]{"KCK", "NPN", " S "}, new String[]{"K", CURSED, "N", NETHERITE, "P", "minecraft:netherite_pickaxe", "S", STAR},
                ItemTags.PICKAXES),
        HEROBRINE_SPY(UBEndgameSpec.HEROBRINE_SPY, "Shadow Cloak of the Spy",
                "Use: invisibility and Speed II for 10 s; creatures hunting you lose you.",
                "Your next melee hit within 10 s deals double damage. Cooldown 45 s.",
                "Capa de Sombra del Espía", "Usar: invisibilidad y Velocidad II durante 10 s; las criaturas que te cazan te pierden.",
                "Tu siguiente golpe cuerpo a cuerpo en 10 s hace el doble de daño. Enfriamiento 45 s.",
                new String[]{"MKM", "ECE", "MSM"}, new String[]{"M", "minecraft:phantom_membrane", "K", CURSED, "E", ECHO, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        HEROBRINE_STALKER(UBEndgameSpec.HEROBRINE_STALKER, "Stalker's Ender Fang", "Use: teleports you behind the creature you look at (24 blocks).",
                "Fast blade. Cooldown 8 s.",
                "Colmillo Ender del Acechador", "Usar: te teletransporta detrás de la criatura que miras (24 bloques).",
                "Hoja rápida. Enfriamiento 8 s.",
                new String[]{"YSY", "ECE", "KWK"}, new String[]{"Y", "minecraft:ender_eye", "S", STAR, "E", ECHO, "K", CURSED, "W", "minecraft:netherite_sword"},
                ItemTags.SWORDS),
        SRNADIEN(UBEndgameSpec.SRNADIEN, "Pomeca Wither Staff", "Use: fires a volley of three wither skulls that never break blocks.",
                "Cooldown 2.5 s. Mandale pomeca!",
                "Bastón Wither Pomeca", "Usar: dispara una ráfaga de tres cráneos de wither que nunca rompen bloques.",
                "Enfriamiento 2,5 s. ¡Mandale pomeca!",
                new String[]{"WSW", "NCN", " B "}, new String[]{"W", "minecraft:wither_skeleton_skull", "S", STAR, "N", NETHERITE, "B", "minecraft:blaze_rod"},
                ItemTags.DURABILITY_ENCHANTABLE),
        JOANFO(UBEndgameSpec.JOANFO, "Lucky Roulette Charm", "Luck while carried. Use: spin for a 30 s buff, 20% chance of two.",
                "10% chance to bust (Bad Luck, Glowing). Cooldown 60 s.",
                "Amuleto de la Ruleta de la Suerte", "Suerte mientras lo llevas. Usar: gira por una mejora de 30 s, 20% de que sean dos.",
                "10% de perder (Mala suerte, Brillo). Enfriamiento 60 s.",
                new String[]{"GRG", "NCN", "GSG"}, new String[]{"G", "minecraft:gold_block", "R", "minecraft:rabbit_foot", "N", NETHERITE, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        GOTEN(UBEndgameSpec.GOTEN, "Alto Guiso Pot", "Eat: a full meal that cures harmful effects and gives Regeneration II.",
                "The stew simmers again in 90 s.",
                "Olla del Alto Guiso", "Comer: una comida completa que cura los efectos dañinos y da Regeneración II.",
                "El guiso vuelve a estar listo en 90 s.",
                new String[]{"MDM", "NCN", "MSM"}, new String[]{"M", "minecraft:suspicious_stew", "D", BREATH, "N", NETHERITE, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        TROE(UBEndgameSpec.TROE, "Chrono Amethyst Clock", "Use: slows time within 8 blocks for 6 s: enemies crawl, projectiles nearly stop.",
                "You get Speed II and Haste II. Cooldown 40 s.",
                "Reloj Cronoamatista", "Usar: ralentiza el tiempo a 8 bloques durante 6 s: los enemigos se arrastran y los proyectiles casi se paran.",
                "Recibes Velocidad II y Prisa II. Enfriamiento 40 s.",
                new String[]{"ALA", "NCN", "ASA"}, new String[]{"A", "minecraft:amethyst_block", "L", "minecraft:clock", "N", NETHERITE, "S", STAR},
                ItemTags.DURABILITY_ENCHANTABLE),
        MUSHASHI(UBEndgameSpec.MUSHASHI, "Haymaker Scythe", "Use: a sweeping haymaker in front of you (16 damage) that launches enemies.",
                "Cooldown 6 s. Que matas bobo!",
                "Guadaña Haymaker", "Usar: un golpe barrido frente a ti (16 de daño) que lanza a los enemigos.",
                "Enfriamiento 6 s. ¡Que matas bobo!",
                new String[]{"GCG", "NXN", "HSH"}, new String[]{"G", "minecraft:golden_carrot", "N", NETHERITE, "X", "minecraft:netherite_hoe",
                "H", "minecraft:hay_block", "S", STAR},
                ItemTags.SWORDS),
        ARRIVEDBOG(UBEndgameSpec.ARRIVEDBOG, "Cactus Thorn Leggings", "Melee attackers take 30% of the damage back and get Hunger II.",
                "Immune to cactus and berry bushes. Better than netherite.",
                "Grebas de Espinas de Cactus", "Quien te ataca cuerpo a cuerpo recibe el 30% del daño y Hambre II.",
                "Inmune a cactus y arbustos de bayas. Mejor que la netherita.",
                new String[]{"TCT", "DLD", "TST"}, new String[]{"T", "minecraft:cactus", "D", BREATH, "L", "minecraft:netherite_leggings", "S", STAR},
                ItemTags.LEG_ARMOR),
        MATHEU(UBEndgameSpec.MATHEU, "Elder Tide Spear", "Hold use to charge an elder guardian beam (18 damage, Mining Fatigue III).",
                "Charges twice as fast in water or rain. Cooldown 4 s.",
                "Lanza de la Marea Anciana", "Mantén usar para cargar un rayo de guardián anciano (18 de daño, Fatiga minera III).",
                "Carga el doble de rápido en el agua o con lluvia. Enfriamiento 4 s.",
                new String[]{"PHP", "NCN", "PSP"}, new String[]{"P", "minecraft:prismarine_shard", "H", "minecraft:heart_of_the_sea", "N", NETHERITE, "S", STAR},
                ItemTags.SWORDS);

        private final UBEndgameSpec spec;
        private final String english;
        private final String englishDesc;
        private final String englishDesc2;
        private final String spanish;
        private final String spanishDesc;
        private final String spanishDesc2;
        private final String[] pattern;
        private final String[] keys;
        private final List<TagKey<Item>> tags;

        Endgame(UBEndgameSpec spec, String english, String englishDesc, String englishDesc2, String spanish, String spanishDesc,
                String spanishDesc2, String[] pattern, String[] keys, TagKey<Item> tag) {
            this.spec = spec;
            this.english = english;
            this.englishDesc = englishDesc;
            this.englishDesc2 = englishDesc2;
            this.spanish = spanish;
            this.spanishDesc = spanishDesc;
            this.spanishDesc2 = spanishDesc2;
            this.pattern = pattern;
            this.keys = keys;
            this.tags = List.of(tag, ItemTags.DURABILITY_ENCHANTABLE).stream().distinct().toList();
        }
    }

    /** The mutant version of the boss' loot: its core, a chance at the boss' summon crystal, treasure and themed drops. */
    private static JsonObject lootTable(MutantUBProfile profile) {
        JsonObject table = new JsonObject();
        JsonArray conditions = new JsonArray();
        conditions.add(modLoaded("ultimatebosses"));
        conditions.add(modLoaded("mutantmonsters"));
        table.add("neoforge:conditions", conditions);
        table.addProperty("type", "minecraft:entity");
        JsonArray pools = new JsonArray();
        // The core is the special drop: 0.1% chance, only when a player made the kill.
        JsonObject corePool = pool(new LootSpec(UltimateModCompats.MODID + ":" + profile.coreId(), 1, 1, 1.0F), false);
        JsonArray coreConditions = new JsonArray();
        JsonObject killed = new JsonObject();
        killed.addProperty("condition", "minecraft:killed_by_player");
        coreConditions.add(killed);
        coreConditions.add(MutantBossesDataGen.specialChance());
        corePool.add("conditions", coreConditions);
        pools.add(corePool);
        if (profile == MutantUBProfile.PIKACHU_EMPRESARIO) {
            // The empty Infinity Gauntlet (stones are set at the crafting table), only when a player made the kill.
            pools.add(InfinityGauntletDataGen.gauntletDropPool());
        }
        pools.add(pool(new LootSpec("ultimatebosses:" + profile.crystalId(), 1, 1, 0.35F), false));
        pools.add(pool(new LootSpec("minecraft:diamond", 2, 5, 1.0F), true));
        pools.add(pool(new LootSpec("minecraft:emerald", 3, 8, 1.0F), true));
        pools.add(pool(new LootSpec("minecraft:experience_bottle", 3, 6, 1.0F), true));
        for (LootSpec spec : profile.loot()) {
            pools.add(pool(spec, true));
        }
        table.add("pools", pools);
        table.addProperty("random_sequence", UltimateModCompats.MODID + ":entities/" + profile.mutantId());
        return table;
    }

    private static JsonObject pool(LootSpec spec, boolean looting) {
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", spec.item());
        JsonArray functions = new JsonArray();
        if (spec.max() > 1) {
            JsonObject count = new JsonObject();
            count.addProperty("function", "minecraft:set_count");
            count.add("count", uniform(spec.min(), spec.max()));
            functions.add(count);
        }
        if (looting) {
            JsonObject bonus = new JsonObject();
            bonus.addProperty("function", "minecraft:enchanted_count_increase");
            bonus.addProperty("enchantment", "minecraft:looting");
            bonus.add("count", uniform(0, 1));
            functions.add(bonus);
        }
        if (!functions.isEmpty()) {
            entry.add("functions", functions);
        }
        JsonArray entries = new JsonArray();
        entries.add(entry);
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0F);
        pool.addProperty("bonus_rolls", 0.0F);
        pool.add("entries", entries);
        if (spec.chance() < 1.0F) {
            JsonObject chance = new JsonObject();
            chance.addProperty("condition", "minecraft:random_chance");
            chance.addProperty("chance", spec.chance());
            JsonArray when = new JsonArray();
            when.add(chance);
            pool.add("conditions", when);
        }
        return pool;
    }

    private static JsonObject uniform(int min, int max) {
        JsonObject range = new JsonObject();
        range.addProperty("type", "minecraft:uniform");
        range.addProperty("min", (float) min);
        range.addProperty("max", (float) max);
        return range;
    }

    private static JsonObject modLoaded(String mod) {
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "neoforge:mod_loaded");
        condition.addProperty("modid", mod);
        return condition;
    }

    private static String entityKey(MutantUBProfile profile) {
        return "entity." + UltimateModCompats.MODID + "." + profile.mutantId();
    }

    private static String itemKey(String id) {
        return "item." + UltimateModCompats.MODID + "." + id;
    }
}

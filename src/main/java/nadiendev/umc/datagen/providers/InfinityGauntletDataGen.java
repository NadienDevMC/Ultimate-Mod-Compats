package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import nadiendev.umc.datagen.DataModule;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Data of the Infinity Gauntlet and the six Infinity Stones: names and tooltips, the {@code builtin/entity} item models
 * (the client item renderers draw the exact meshes), the stone-setting recipe and the gauntlet drop pool. The stones are not
 * crafted: mutants drop them (GauntletStoneDrops). The empty gauntlet is not crafted either: the Mutant Pikachu Empresario
 * (Ultimate Bosses) drops it, and the stones are set in it at the crafting table (umc:infinity_gauntlet_socket); it only
 * snaps with all six.
 */
public class InfinityGauntletDataGen implements DataModule {

    /** The six stones, in the order of the particle sprites below. */
    private static final String[] STONES = {"space", "power", "mind", "reality", "time", "soul"};
    /** Particle sprite (block atlas) of each stone, used when the item breaks or is eaten by lava. */
    private static final String[] STONE_PARTICLES = {"minecraft:block/blue_stained_glass", "minecraft:block/purple_stained_glass",
            "minecraft:block/yellow_stained_glass", "minecraft:block/red_stained_glass", "minecraft:block/lime_stained_glass",
            "minecraft:block/orange_stained_glass"};

    @Override
    public void addEnglish(LanguageProvider lang) {
        lang.add("item.umc.infinity_gauntlet", "Infinity Gauntlet");
        lang.add("item.umc.infinity_gauntlet.wear", "Wear it in the chestplate slot: it goes on your off-hand arm. Held in a hand it does nothing.");
        lang.add("item.umc.infinity_gauntlet.desc", "With all six stones, press the snap key (G) or right click with an empty hand: after 1 second it snaps, and every animal, monster and player within 15 chunks turns to dust.");
        lang.add("item.umc.infinity_gauntlet.desc2", "Cooldown: %s s. Unbreakable; takes chestplate enchantments.");
        lang.add("item.umc.infinity_gauntlet.protection", "Protects like 4 netherite and 2 diamond armor sets combined.");
        lang.add("item.umc.infinity_gauntlet.cooldown", "The Infinity Gauntlet is recharging.");
        lang.add("key.umc.gauntlet_snap", "Snap (Infinity Gauntlet)");
        lang.add("key.categories.umc.gauntlet", "Ultimate Mod Compats");
        lang.add("item.umc.infinity_gauntlet.source", "Dropped by the Mutant Pikachu Empresario. Set the six Infinity Stones in it at the crafting table.");
        lang.add("item.umc.infinity_gauntlet.stones", "Stones: %s/6");
        lang.add("item.umc.infinity_gauntlet.missing", "Missing stones: %s/6");
        lang.add("jei.umc.infinity_gauntlet.info", "The empty Infinity Gauntlet has a 0.1% chance to drop from the Mutant Pikachu Empresario (Ultimate Bosses) when a player kills it. Set the Infinity Stones in it at the crafting table (gauntlet + stones in the grid). Wear it in the chestplate slot: it goes on your off-hand arm and protects like 4 netherite and 2 diamond armor sets. With all six stones, press the snap key (G) or right click with an empty hand: after 1 second it snaps and every animal, monster and player within 15 chunks turns to dust.");
        jeiStone(lang, "space", "0.1% chance from the Mutant Enderman, Shulker, Drowned, Husk, Frozen Zombie and Jungle Zombie, when a player kills them.");
        jeiStone(lang, "power", "0.1% chance from the Mutant Warden, when a player kills it.");
        jeiStone(lang, "mind", "0.1% chance from the Mutant Skeleton, Creeper, Snow Golem, Wither Skeleton, Blaze, Spider, Hoglin, Ravager, Iron Golem, Wolf, Axolotl, Cat and Bat, when a player kills them.");
        jeiStone(lang, "reality", "0.1% chance from the Mutant Zombie on its final death, when a player kills it.");
        jeiStone(lang, "time", "0.1% chance from the End Hydra (Mutant Ender Dragon), when a player kills it.");
        jeiStone(lang, "soul", "0.1% chance from the Void Colossus (Mutant Wither), when a player kills it.");
        stone(lang, "space", "Space Stone", "0.1% chance to drop from the Mutant Enderman, Shulker, Drowned, Husk, Frozen Zombie and Jungle Zombie, when a player kills them. Set it in the Infinity Gauntlet at the crafting table.");
        stone(lang, "power", "Power Stone", "0.1% chance to drop from the Mutant Warden when a player kills it. Set it in the Infinity Gauntlet at the crafting table.");
        stone(lang, "mind", "Mind Stone", "0.1% chance to drop from the Mutant Skeleton, Creeper, Snow Golem, Wither Skeleton, Blaze, Spider, Hoglin, Ravager, Iron Golem, Wolf, Axolotl, Cat and Bat, when a player kills them. Set it in the Infinity Gauntlet at the crafting table.");
        stone(lang, "reality", "Reality Stone", "0.1% chance to drop from the Mutant Zombie on its final death, when a player kills it. Set it in the Infinity Gauntlet at the crafting table.");
        stone(lang, "time", "Time Stone", "0.1% chance to drop from the End Hydra (Mutant Ender Dragon) when a player kills it. Set it in the Infinity Gauntlet at the crafting table.");
        stone(lang, "soul", "Soul Stone", "0.1% chance to drop from the Void Colossus (Mutant Wither) when a player kills it. Set it in the Infinity Gauntlet at the crafting table.");
    }

    @Override
    public void addSpanish(LanguageProvider lang) {
        lang.add("item.umc.infinity_gauntlet", "Guantelete del Infinito");
        lang.add("item.umc.infinity_gauntlet.wear", "Equípalo en el hueco del peto: va en el brazo de la mano secundaria. En la mano no hace nada.");
        lang.add("item.umc.infinity_gauntlet.desc", "Con las seis gemas, pulsa la tecla de chasquido (G) o clic derecho con la mano vacía: al segundo chasquea y todos los animales, monstruos y jugadores a 15 chunks se hacen polvo.");
        lang.add("item.umc.infinity_gauntlet.desc2", "Espera: %s s. Irrompible; admite encantamientos de peto.");
        lang.add("item.umc.infinity_gauntlet.protection", "Protege como 4 armaduras de netherite y 2 de diamante combinadas.");
        lang.add("item.umc.infinity_gauntlet.cooldown", "El Guantelete del Infinito se está recargando.");
        lang.add("key.umc.gauntlet_snap", "Chasquido (Guantelete del Infinito)");
        lang.add("key.categories.umc.gauntlet", "Ultimate Mod Compats");
        lang.add("item.umc.infinity_gauntlet.source", "Lo suelta el Pikachu Empresario mutante. Ponle las seis Gemas del Infinito en la mesa de trabajo.");
        lang.add("item.umc.infinity_gauntlet.stones", "Gemas: %s/6");
        lang.add("item.umc.infinity_gauntlet.missing", "Faltan gemas: %s/6");
        lang.add("jei.umc.infinity_gauntlet.info", "El Guantelete del Infinito vacío tiene un 0,1 % de probabilidad de caer del Pikachu Empresario mutante (Ultimate Bosses) si lo mata un jugador. Las Gemas del Infinito se le ponen en la mesa de trabajo (guantelete + gemas en la cuadrícula). Equípalo en el hueco del peto: va en el brazo de la mano secundaria y protege como 4 armaduras de netherite y 2 de diamante. Con las seis gemas, pulsa la tecla de chasquido (G) o clic derecho con la mano vacía: al segundo chasquea y todos los animales, monstruos y jugadores a 15 chunks se hacen polvo.");
        jeiStone(lang, "space", "0,1 % de probabilidad de que la suelten el Enderman, Shulker, Ahogado, Zombi momificado, Zombi congelado y Zombi de la jungla mutantes, si los mata un jugador.");
        jeiStone(lang, "power", "0,1 % de probabilidad de que la suelte el Warden mutante, si lo mata un jugador.");
        jeiStone(lang, "mind", "0,1 % de probabilidad de que la suelten el Esqueleto, Creeper, Gólem de nieve, Esqueleto wither, Blaze, Araña, Hoglin, Devastador, Gólem de hierro, Lobo, Ajolote, Gato y Murciélago mutantes, si los mata un jugador.");
        jeiStone(lang, "reality", "0,1 % de probabilidad de que la suelte el Zombi mutante en su muerte definitiva, si lo mata un jugador.");
        jeiStone(lang, "time", "0,1 % de probabilidad de que la suelte la Hidra del End (Dragón del End mutante), si la mata un jugador.");
        jeiStone(lang, "soul", "0,1 % de probabilidad de que la suelte el Coloso del Vacío (Wither mutante), si lo mata un jugador.");
        stone(lang, "space", "Gema del Espacio", "0,1 % de probabilidad de que la suelten el Enderman, Shulker, Ahogado, Zombi momificado, Zombi congelado y Zombi de la jungla mutantes, si los mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
        stone(lang, "power", "Gema del Poder", "0,1 % de probabilidad de que la suelte el Warden mutante si lo mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
        stone(lang, "mind", "Gema de la Mente", "0,1 % de probabilidad de que la suelten el Esqueleto, Creeper, Gólem de nieve, Esqueleto wither, Blaze, Araña, Hoglin, Devastador, Gólem de hierro, Lobo, Ajolote, Gato y Murciélago mutantes, si los mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
        stone(lang, "reality", "Gema de la Realidad", "0,1 % de probabilidad de que la suelte el Zombi mutante en su muerte definitiva, si lo mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
        stone(lang, "time", "Gema del Tiempo", "0,1 % de probabilidad de que la suelte la Hidra del End (Dragón del End mutante) si la mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
        stone(lang, "soul", "Gema del Alma", "0,1 % de probabilidad de que la suelte el Coloso del Vacío (Wither mutante) si lo mata un jugador. Se pone en el Guantelete del Infinito en la mesa de trabajo.");
    }

    private static void jeiStone(LanguageProvider lang, String stone, String text) {
        lang.add("jei.umc." + stone + "_stone.info", text);
    }

    private static void stone(LanguageProvider lang, String stone, String name, String desc) {
        lang.add("item.umc." + stone + "_stone", name);
        lang.add("item.umc." + stone + "_stone.desc", desc);
    }

    /** Chestplate enchantments (vanilla and other mods), at the enchanting table and the anvil. */
    @Override
    public void itemTags(java.util.function.Function<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>,
            net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.item.Item>> tags) {
        net.minecraft.resources.ResourceLocation gauntlet = MutantBossesDataGen.umc("infinity_gauntlet");
        tags.apply(net.minecraft.tags.ItemTags.CHEST_ARMOR_ENCHANTABLE).addOptional(gauntlet);
        tags.apply(net.minecraft.tags.ItemTags.ARMOR_ENCHANTABLE).addOptional(gauntlet);
        tags.apply(net.minecraft.tags.ItemTags.EQUIPPABLE_ENCHANTABLE).addOptional(gauntlet);
    }

    @Override
    public void json(UmcJsonSink sink) {
        sink.assets("models/item/infinity_gauntlet", gauntletModel());
        for (int i = 0; i < STONES.length; i++) {
            String stone = STONES[i];
            sink.assets("models/item/" + stone + "_stone", stoneModel(STONE_PARTICLES[i]));
        }
        // Setting stones: the gauntlet and one or more stones anywhere in the crafting grid (InfinityGauntletSocketRecipe).
        JsonObject socket = new JsonObject();
        socket.add("neoforge:conditions", MutantBossesDataGen.conditions("mutantmonsters"));
        socket.addProperty("type", "umc:infinity_gauntlet_socket");
        socket.addProperty("category", "equipment");
        sink.data("recipe/infinity_gauntlet/infinity_gauntlet_socket", socket);
    }

    /**
     * The loot pool of the empty Infinity Gauntlet, added to the Mutant Pikachu Empresario's table by
     * MutantUltimateBossesDataGen: one gauntlet, always, only when a player made the kill.
     */
    static JsonObject gauntletDropPool() {
        JsonObject pool = MutantBossesDataGen.special("umc:infinity_gauntlet");
        pool.addProperty("bonus_rolls", 0.0F);
        return pool;
    }

    /**
     * The gauntlet: the mesh origin is the middle of the palm (fingers +Y, back of the hand +Z, thumb -X). Third person:
     * worn on the hand, fingers down along the arm, back of the hand outwards and the thumb forwards; first person: back
     * of the hand towards the camera, fingers up; GUI: 3D, turned so the stones show. The mesh is a right hand: in the
     * left hand it is drawn mirrored (negative X scale) with the right hand values, which the game mirrors for the left
     * hand (Y and Z rotation, X translation), so the left hand shows a left gauntlet in the mirrored pose.
     */
    private static JsonObject gauntletModel() {
        JsonObject model = builtin("minecraft:block/gold_block");
        JsonObject display = new JsonObject();
        display.add("thirdperson_righthand", transform(0, 90, -90, 0, -2, 1.5, 0.5));
        display.add("thirdperson_lefthand", mirrored(transform(0, 90, -90, 0, -2, 1.5, 0.5)));
        display.add("firstperson_righthand", transform(0, -15, 5, 0, 1, 0, 0.45));
        display.add("firstperson_lefthand", mirrored(transform(0, -15, 5, 0, 1, 0, 0.45)));
        display.add("gui", transform(15, -25, 0, 0, 1.4, 0, 0.72));
        display.add("ground", transform(0, 0, 0, 0, 3, 0, 0.35));
        display.add("head", transform(0, 180, 0, 0, 14, 0, 0.6));
        display.add("fixed", transform(0, 180, 0, 0, 1.4, 0, 0.65));
        model.add("display", display);
        return model;
    }

    /** A stone: the mesh is 8 pixels tall, centred on its bounding box. */
    private static JsonObject stoneModel(String particle) {
        JsonObject model = builtin(particle);
        JsonObject display = new JsonObject();
        display.add("thirdperson_righthand", transform(75, 45, 0, 0, 2.5, 0, 0.9));
        display.add("thirdperson_lefthand", transform(75, -45, 0, 0, 2.5, 0, 0.9));
        display.add("firstperson_righthand", transform(0, 45, 0, 0, 2, 0, 1.0));
        display.add("firstperson_lefthand", transform(0, -45, 0, 0, 2, 0, 1.0));
        display.add("gui", transform(20, 35, 0, 0, 0, 0, 1.6));
        display.add("ground", transform(0, 0, 0, 0, 3, 0, 1.0));
        display.add("head", transform(0, 180, 0, 0, 10, 0, 1.4));
        display.add("fixed", transform(0, 180, 0, 0, 0, 0, 1.5));
        model.add("display", display);
        return model;
    }

    private static JsonObject builtin(String particle) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:builtin/entity");
        model.addProperty("gui_light", "front");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", particle);
        model.add("textures", textures);
        return model;
    }

    private static JsonObject transform(double rx, double ry, double rz, double tx, double ty, double tz, double scale) {
        JsonObject transform = new JsonObject();
        transform.add("rotation", vector(rx, ry, rz));
        transform.add("translation", vector(tx, ty, tz));
        transform.add("scale", vector(scale, scale, scale));
        return transform;
    }

    /** The same transform with the X scale negated: the mesh is drawn mirrored. */
    private static JsonObject mirrored(JsonObject transform) {
        JsonArray scale = transform.getAsJsonArray("scale");
        scale.set(0, new com.google.gson.JsonPrimitive(-scale.get(0).getAsDouble()));
        return transform;
    }

    private static JsonArray vector(double x, double y, double z) {
        JsonArray array = new JsonArray();
        array.add(x);
        array.add(y);
        array.add(z);
        return array;
    }

}

package nadiendev.umc.datagen.providers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Item model of the items drawn as the Mjölnir (Thor's Mace and Pikachu's Attack Mace): {@code builtin/entity}, so the client
 * MjolnirItemRenderer draws the exact Blockbench mesh, with the display transforms. The mesh origin (block centre) is the
 * grip of the handle, so every transform rotates around the hand.
 */
final class MjolnirModels {

    private MjolnirModels() {
    }

    static JsonObject itemModel(String particle) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:builtin/entity");
        model.addProperty("gui_light", "front");
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", particle);
        model.add("textures", textures);
        JsonObject display = new JsonObject();
        // GUI: handle bottom-left, head top-right, turned 35 degrees around the handle so the head shows its depth; the
        // whole hammer with the lanyard fits 15 of the 16 pixels of the slot.
        display.add("gui", transform(26.3, 23.9, -50.7, -2.7, -2.6, 0, 0.6));
        // Hands: same pose as vanilla handheld items. The sprite blade is diagonal (45 degrees) and the handle is vertical,
        // so the Z rotations are vanilla - 45; the head ends up in the swing plane.
        display.add("thirdperson_righthand", transform(0, -90, 10, 0, -0.75, 1.25, 0.75));
        display.add("thirdperson_lefthand", transform(0, 90, -10, 0, -0.75, 1.25, 0.75));
        display.add("firstperson_righthand", transform(0, -90, -20, 1.13, -0.4, -0.2, 0.6));
        display.add("firstperson_lefthand", transform(0, 90, 20, 1.13, -0.4, -0.2, 0.6));
        display.add("ground", transform(0, 0, 0, 0, 4, 0, 0.3));
        display.add("head", transform(0, 180, 0, 0, 14, 0, 0.5));
        display.add("fixed", transform(0, 180, 0, 0, -1.25, 0, 0.36));
        model.add("display", display);
        return model;
    }

    private static JsonObject transform(double rx, double ry, double rz, double tx, double ty, double tz, double scale) {
        JsonObject transform = new JsonObject();
        transform.add("rotation", vector(rx, ry, rz));
        transform.add("translation", vector(tx, ty, tz));
        transform.add("scale", vector(scale, scale, scale));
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

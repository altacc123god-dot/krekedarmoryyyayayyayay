package dev.crackedarmor;

import net.minecraft.client.render.entity.equipment.EquipmentModel;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/** Decides which crack stage an armor piece is in and which overlay texture goes with it. */
public final class CrackStages {
    public static final String MOD_ID = "crackedarmor";

    // Remaining-durability thresholds. Edit these to taste.
    public static final double STAGE_1_AT = 0.70; // <= 70% remaining: a bit cracked
    public static final double STAGE_2_AT = 0.45; // <= 45% remaining: way more cracked
    public static final double STAGE_3_AT = 0.20; // <= 20% remaining: almost broken

    private static final Identifier[] OUTER = build("humanoid_stage");
    private static final Identifier[] LEGGINGS = build("humanoid_leggings_stage");

    private CrackStages() {}

    private static Identifier[] build(String prefix) {
        Identifier[] ids = new Identifier[4]; // index 0 = no cracks
        for (int i = 1; i <= 3; i++) {
            ids[i] = Identifier.of(MOD_ID, "textures/armor/" + prefix + i + ".png");
        }
        return ids;
    }

    /** 0 = untouched, 1..3 = increasingly cracked. */
    public static int stageOf(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageable()) return 0;
        int max = stack.getMaxDamage();
        if (max <= 0) return 0;
        double remaining = (double) (max - stack.getDamage()) / max;
        if (remaining <= STAGE_3_AT) return 3;
        if (remaining <= STAGE_2_AT) return 2;
        if (remaining <= STAGE_1_AT) return 1;
        return 0;
    }

    /** Overlay texture for this layer type and stage, or null if the layer isn't humanoid armor. */
    public static Identifier textureFor(EquipmentModel.LayerType layerType, int stage) {
        if (stage < 1 || stage > 3) return null;
        if (layerType == EquipmentModel.LayerType.HUMANOID) return OUTER[stage];
        if (layerType == EquipmentModel.LayerType.HUMANOID_LEGGINGS) return LEGGINGS[stage];
        return null;
    }
}

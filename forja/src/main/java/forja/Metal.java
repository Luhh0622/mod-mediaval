package forja;

import net.minecraft.item.*;

public enum Metal {
    HIERRO("hierro", ToolMaterials.IRON, Items.IRON_INGOT),
    DIAMANTE("diamante", ToolMaterials.DIAMOND, Items.DIAMOND),
    NETHERITA("netherita", ToolMaterials.NETHERITE, Items.NETHERITE_INGOT);

    public final String id;
    public final ToolMaterial tool;
    public final Item ingot;

    Metal(String id, ToolMaterial tool, Item ingot) { this.id = id; this.tool = tool; this.ingot = ingot; }

    public int cost(Kind k) { return this == NETHERITA ? (k.metal + 1) / 2 : k.metal; }
}

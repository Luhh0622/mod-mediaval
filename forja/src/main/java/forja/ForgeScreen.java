package forja;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.util.ArrayList;
import java.util.List;

public class ForgeScreen extends HandledScreen<ForgeHandler> {
    private static final Identifier BG = Identifier.of("forja", "textures/gui/forja.png");
    private ButtonWidget forge;

    public ForgeScreen(ForgeHandler handler, PlayerInventory inv, Text title) {
        super(handler, inv, title);
        backgroundWidth = 248;
        backgroundHeight = 204;
    }

    @Override
    protected void init() {
        super.init();
        for (Kind k : Kind.values()) {
            addDrawableChild(ButtonWidget.builder(Text.translatable("kind.forja." + k.id), b -> click(k.ordinal()))
                    .dimensions(x + 8, y + 18 + k.ordinal() * 16, 74, 15).build());
        }
        forge = addDrawableChild(ButtonWidget.builder(Text.translatable("screen.forja.start"), b -> click(10))
                .dimensions(x + 112, y + 96, 80, 18).build());
    }

    private void click(int id) { client.interactionManager.clickButton(handler.syncId, id); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        forge.active = handler.ready() && handler.data.get(1) == 0;
        super.render(ctx, mx, my, delta);
        drawMouseoverTooltip(ctx, mx, my);
    }

    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mx, int my) {
        ctx.drawTexture(BG, x, y, 0, 0, backgroundWidth, backgroundHeight);
        int w = handler.data.get(1) * 78 / ForgeHandler.TIME;
        ctx.fill(x + 113, y + 90, x + 113 + w, y + 94, 0xFFE0782A);
    }

    @Override
    protected void drawForeground(DrawContext ctx, int mx, int my) {
        Kind k = handler.kind();
        Metal m = handler.metal() == null ? Metal.HIERRO : handler.metal();
        ctx.drawText(textRenderer, title, 8, 6, 0xF0D8A0, false);
        ItemStack preview = new ItemStack(Forja.weapon(k, m));
        ctx.getMatrices().push();
        ctx.getMatrices().translate(208, 20, 0);
        ctx.getMatrices().scale(2f, 2f, 1f);
        ctx.drawItem(preview, 0, 0);
        ctx.getMatrices().pop();

        float dmg = 1 + k.damage + m.tool.getAttackDamage();
        line(ctx, Text.translatable("screen.forja.damage", dmg), 20);
        line(ctx, Text.translatable("screen.forja.speed", String.format("%.1f", 4 + k.speed)), 30);
        line(ctx, Text.translatable("screen.forja.reach", String.format("%.2f", 3 + k.reach)), 40);
        line(ctx, Text.translatable("screen.forja.durability", m.tool.getDurability()), 50);

        List<Text> missing = new ArrayList<>();
        need(missing, "metal", handler.metal() == null ? 0 : handler.inv.getStack(0).getCount(), m.cost(k));
        need(missing, "stick", handler.inv.getStack(1).isOf(net.minecraft.item.Items.STICK) ? handler.inv.getStack(1).getCount() : 0, k.sticks);
        need(missing, "leather", handler.inv.getStack(2).isOf(net.minecraft.item.Items.LEATHER) ? handler.inv.getStack(2).getCount() : 0, k.leather);
        for (int i = 0; i < missing.size(); i++) ctx.drawText(textRenderer, missing.get(i), 112, 62 + i * 9, 0x8a1c10, false);
    }

    private void line(DrawContext ctx, Text t, int y) { ctx.drawText(textRenderer, t, 112, y, 0x3a2414, false); }

    private void need(List<Text> list, String key, int have, int want) {
        if (have < want) list.add(Text.translatable("screen.forja.need." + key, have, want));
    }
}

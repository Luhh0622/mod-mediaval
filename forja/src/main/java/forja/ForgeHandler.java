package forja;

import net.minecraft.entity.player.*;
import net.minecraft.inventory.*;
import net.minecraft.item.*;
import net.minecraft.screen.*;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.*;
import net.minecraft.util.math.Vec3d;

public class ForgeHandler extends ScreenHandler {
    public static final int TIME = 60;
    public final SimpleInventory inv = new SimpleInventory(4);
    public final PropertyDelegate data = new ArrayPropertyDelegate(2); // 0 arma, 1 progreso
    private final PlayerEntity player;
    private final Vec3d origin;
    private long start;

    public ForgeHandler(int syncId, PlayerInventory pi) {
        super(Forja.FORGE, syncId);
        player = pi.player;
        origin = player.getPos();
        for (int i = 0; i < 3; i++) addSlot(new Slot(inv, i, 90, 30 + i * 22));
        addSlot(new Slot(inv, 3, 216, 76) {
            @Override public boolean canInsert(ItemStack s) { return false; }
        });
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(pi, c + r * 9 + 9, 44 + c * 18, 122 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(pi, c, 44 + c * 18, 180));
        addProperties(data);
    }

    public Kind kind() { return Kind.values()[Math.floorMod(data.get(0), Kind.values().length)]; }

    public Metal metal() {
        for (Metal m : Metal.values()) if (inv.getStack(0).isOf(m.ingot)) return m;
        return null;
    }

    public boolean ready() {
        Metal m = metal();
        Kind k = kind();
        return m != null && inv.getStack(0).getCount() >= m.cost(k)
                && inv.getStack(1).isOf(Items.STICK) && inv.getStack(1).getCount() >= k.sticks
                && inv.getStack(2).isOf(Items.LEATHER) && inv.getStack(2).getCount() >= k.leather
                && inv.getStack(3).isEmpty();
    }

    @Override
    public boolean onButtonClick(PlayerEntity p, int id) {
        if (data.get(1) > 0) return false;
        if (id >= 0 && id < Kind.values().length) { data.set(0, id); return true; }
        if (id == 10 && ready()) { start = p.getWorld().getTime(); data.set(1, 1); return true; }
        return false;
    }

    @Override
    public void sendContentUpdates() {
        if (!player.getWorld().isClient && data.get(1) > 0) {
            int done = (int) (player.getWorld().getTime() - start) + 1;
            if (!ready()) data.set(1, 0);
            else if (done < TIME) {
                if (done / 15 != data.get(1) / 15) sound(SoundEvents.BLOCK_ANVIL_LAND, 0.3f);
                data.set(1, done);
            } else {
                Metal m = metal();
                Kind k = kind();
                data.set(1, 0);
                inv.removeStack(0, m.cost(k));
                inv.removeStack(1, k.sticks);
                inv.removeStack(2, k.leather);
                inv.setStack(3, new ItemStack(Forja.weapon(k, m)));
                sound(SoundEvents.BLOCK_ANVIL_USE, 1f);
            }
        }
        super.sendContentUpdates();
    }

    private void sound(SoundEvent s, float volume) {
        player.getWorld().playSound(null, player.getBlockPos(), s, SoundCategory.BLOCKS, volume, 1f);
    }

    @Override
    public ItemStack quickMove(PlayerEntity p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasStack()) return ItemStack.EMPTY;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < 4) {
            if (!insertItem(stack, 4, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            int target = stack.isOf(Items.STICK) ? 1 : stack.isOf(Items.LEATHER) ? 2 : -1;
            for (Metal m : Metal.values()) if (stack.isOf(m.ingot)) target = 0;
            if (target < 0 || !insertItem(stack, target, target + 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY); else slot.markDirty();
        return copy;
    }

    @Override
    public boolean canUse(PlayerEntity p) { return p.getPos().squaredDistanceTo(origin) < 64; }

    @Override
    public void onClosed(PlayerEntity p) {
        super.onClosed(p);
        dropInventory(p, inv);
    }
}

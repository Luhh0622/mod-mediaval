package forja;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.effect.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.*;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import java.util.HashMap;
import java.util.Map;

public class Forja implements ModInitializer {
    public static final Map<String, Item> WEAPONS = new HashMap<>();
    public static ScreenHandlerType<ForgeHandler> FORGE;
    public static RegistryEntry<StatusEffect> SUNDER;

    private static class Sunder extends StatusEffect {
        Sunder() { super(StatusEffectCategory.HARMFUL, 0x8a4a2a); }
    }

    public static Item weapon(Kind k, Metal m) { return WEAPONS.get(k.id + "_" + m.id); }

    @Override
    public void onInitialize() {
        SUNDER = Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of("forja", "quebranto"),
                new Sunder().addAttributeModifier(EntityAttributes.GENERIC_ARMOR, Identifier.of("forja", "quebranto"),
                        -0.3, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        for (Kind k : Kind.values()) for (Metal m : Metal.values()) {
            Item.Settings s = new Item.Settings();
            if (m == Metal.NETHERITA) s.fireproof();
            Item item = Registry.register(Registries.ITEM, Identifier.of("forja", k.id + "_" + m.id), new WeaponItem(k, m, s));
            WEAPONS.put(k.id + "_" + m.id, item);
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> e.add(item));
        }
        FORGE = Registry.register(Registries.SCREEN_HANDLER, Identifier.of("forja", "forja"),
                new ScreenHandlerType<>(ForgeHandler::new, FeatureFlags.VANILLA_FEATURES));
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) Charge.record(player);
            return ActionResult.PASS;
        });
        PayloadTypeRegistry.playC2S().register(OpenForge.ID, OpenForge.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(OpenForge.ID, (payload, context) -> {
            var player = context.player();
            if (!(player.currentScreenHandler instanceof AnvilScreenHandler)) return;
            player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (id, inv, p) -> new ForgeHandler(id, inv), Text.translatable("screen.forja")));
        });
    }
}

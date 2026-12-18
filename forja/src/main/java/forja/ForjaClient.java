package forja;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.ingame.AnvilScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ForjaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(Forja.FORGE, ForgeScreen::new);
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AnvilScreen)) return;
            Screens.getButtons(screen).add(ButtonWidget.builder(Text.translatable("screen.forja"),
                            b -> ClientPlayNetworking.send(OpenForge.INSTANCE))
                    .dimensions((w + 176) / 2 + 4, (h - 166) / 2, 56, 20).build());
        });
    }
}

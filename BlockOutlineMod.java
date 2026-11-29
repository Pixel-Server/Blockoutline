package com.blockoutline;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;

public class BlockOutlineMod implements ClientModInitializer {
    private static boolean openMenu = false;

    @Override
    public void onInitializeClient() {
        // /blockoutline -> Menü öffnen (erst im nächsten Tick, sonst schließt der Chat es wieder)
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("blockoutline").executes(ctx -> {
                openMenu = true;
                return 1;
            })));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openMenu) {
                openMenu = false;
                client.setScreen(new BlockOutlineScreen(null));
            }
        });

        // Vanilla-Outline abschalten und eigene zeichnen
        WorldRenderEvents.BLOCK_OUTLINE.register((worldContext, outlineContext) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!BlockOutlineConfig.outlineEnabled && !BlockOutlineConfig.overlayEnabled) return true;
            if (mc.player != null && mc.player.isSpectator() && !BlockOutlineConfig.showInSpectator) return true;
            OutlineRenderer.render(worldContext, outlineContext);
            return false; // Vanilla-Outline nicht zeichnen
        });
    }
}

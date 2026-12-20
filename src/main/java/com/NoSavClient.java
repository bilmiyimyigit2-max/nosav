package com.nosavmodu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class NoSavClient implements ClientModInitializer {
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nosavmodu.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "key.categories.nosavmodu"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                if (client.player == null) {
                    continue;
                }
                if (ClientPlayNetworking.canSend(NoSavMod.TOGGLE_PACKET)) {
                    // The server owns the state and answers with the ON/OFF action bar message.
                    ClientPlayNetworking.send(NoSavMod.TOGGLE_PACKET, PacketByteBufs.create());
                } else {
                    client.inGameHud.setOverlayMessage(
                            Text.literal("nosavmodu: this server does not have the mod"), false);
                }
            }
        });
    }
}

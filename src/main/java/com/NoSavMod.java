package com.nosavmodu;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class NoSavMod implements ModInitializer {
    public static final Identifier TOGGLE_PACKET = new Identifier("nosavmodu", "toggle");

    @Override
    public void onInitialize() {
        ServerPlayNetworking.registerGlobalReceiver(TOGGLE_PACKET,
                (server, player, handler, buf, responseSender) -> server.execute(() -> {
                    boolean on = NoSavState.toggle(player.getUuid());
                    player.sendMessage(Text.literal("nosavmodu: " + (on ? "ON" : "OFF")), true);
                }));

        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> NoSavState.clear(handler.getPlayer().getUuid()));
    }
}

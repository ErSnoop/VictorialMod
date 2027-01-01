package victorial.geo;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class GeoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("geopolitico", "general"));
        // RIGHT_BRACKET es la tecla "+" en teclados español y alemán
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.geopolitico.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, cat));
        KeyMapping ping = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.geopolitico.ping", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));

        PayloadTypeRegistry.playC2S().register(Payload.Send.TYPE, Payload.Send.CODEC);
        PayloadTypeRegistry.playS2C().register(Payload.Receive.TYPE, Payload.Receive.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(Payload.Receive.TYPE, (payload, context) ->
                context.client().execute(() -> Pings.leer(context.client(), payload.data())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Pings.ACTIVOS.clear());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.setScreen(new MenuScreen());
            while (ping.consumeClick()) Pings.crear(client);
        });
    }
}

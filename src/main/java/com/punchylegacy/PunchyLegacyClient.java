package com.punchylegacy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.TranslatableText;
import org.lwjgl.glfw.GLFW;

public class PunchyLegacyClient implements ClientModInitializer {
	private static KeyBinding toggleKey;
	private static KeyBinding reloadKey;

	@Override
	public void onInitializeClient() {
		PunchyConfig.load();

		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.punchy_legacy.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.punchy_legacy"));
		reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.punchy_legacy.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.punchy_legacy"));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			PunchyState.tick(client.player);

			while (toggleKey.wasPressed()) {
				PunchyConfig cfg = PunchyConfig.get();
				cfg.enabled = !cfg.enabled;
				PunchyConfig.save();
				if (client.player != null) {
					client.player.sendMessage(new TranslatableText(
							cfg.enabled ? "message.punchy_legacy.enabled" : "message.punchy_legacy.disabled"), true);
				}
			}
			while (reloadKey.wasPressed()) {
				PunchyConfig.load();
				if (client.player != null) {
					client.player.sendMessage(new TranslatableText("message.punchy_legacy.reloaded"), true);
				}
			}
		});
	}
}

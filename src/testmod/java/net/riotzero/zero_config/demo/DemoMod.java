package net.riotzero.zero_config.demo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Adds a "Zero Config Demo" button to the title screen in runClient. */
public class DemoMod implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			if (screen instanceof TitleScreen) {
				Screens.getWidgets(screen).add(Button.builder(Component.literal("Zero Config Demo"),
						b -> minecraft.setScreenAndShow(DemoScreens.chooser(screen))).bounds(4, 4, 110, 20).build());
			}
		});
	}
}

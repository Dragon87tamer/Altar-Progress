package io.github.dragon87tamer.altarprogress;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.commands.Commands;
import net.minecraft.Util;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Hooks into Forge. Dist.CLIENT means a server never loads any of this. */
public final class ClientEvents
{
	/** Alt+P by default. Shows up in Options > Controls, where it can be changed. */
	private static final KeyMapping PIN_KEY = new KeyMapping("key.altarprogress.pin", KeyConflictContext.IN_GAME, KeyModifier.ALT,
			InputConstants.Type.KEYSYM, InputConstants.KEY_P, "key.categories.altarprogress");

	private ClientEvents()
	{
	}

	/** Things that happen once, while the game is loading. */
	@Mod.EventBusSubscriber(modid = AltarProgress.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static final class Loading
	{
		@SubscribeEvent
		public static void registerOverlay(RegisterGuiOverlaysEvent event)
		{
			event.registerAboveAll("altar_bar", ClientEvents::renderBar);
			event.registerAboveAll("pinned_altar", ClientEvents::renderPin);
		}

		@SubscribeEvent
		public static void registerKeys(RegisterKeyMappingsEvent event)
		{
			event.register(PIN_KEY);
		}
	}

	/** Things that happen while playing. */
	@Mod.EventBusSubscriber(modid = AltarProgress.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
	public static final class Playing
	{
		@SubscribeEvent
		public static void registerCommand(RegisterClientCommandsEvent event)
		{
			event.getDispatcher().register(Commands.literal("altarbar").executes(context -> {
				// Chat closes itself right after a command runs, which would close our screen too.
				// tell() waits until that's done.
				Minecraft mc = Minecraft.getInstance();
				mc.tell(() -> mc.setScreen(new BarPositionScreen()));
				return 1;
			}));
		}

		@SubscribeEvent
		public static void tick(TickEvent.ClientTickEvent event)
		{
			if (event.phase != TickEvent.Phase.END)
				return;
			Minecraft mc = Minecraft.getInstance();
			while (PIN_KEY.consumeClick())
				PinnedAltar.toggle(mc);
			PinnedAltar.tick(mc);
		}

		@SubscribeEvent
		public static void leaveWorld(ClientPlayerNetworkEvent.LoggingOut event)
		{
			PinnedAltar.clear();
		}
	}

	/** Runs every frame. */
	private static void renderBar(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.screen instanceof BarPositionScreen)
			return;

		BarData data = AltarReader.read(mc);
		if (data == null)
			return;

		int width = BarPainter.width(mc.font, data, screenWidth);
		int x = (int) Math.round(BarConfig.X.get() * (screenWidth - width));
		int y = (int) Math.round(BarConfig.Y.get() * (screenHeight - BarPainter.HEIGHT));
		BarPainter.draw(graphics, mc.font, data, x, y, width, Util.getMillis());
	}

	private static void renderPin(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight)
	{
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.screen instanceof BarPositionScreen)
			return;

		PinView pin = PinnedAltar.view(mc);
		if (pin == null)
			return;

		int x = (int) Math.round(BarConfig.PIN_X.get() * (screenWidth - BarPainter.PIN_WIDTH));
		int y = (int) Math.round(BarConfig.PIN_Y.get() * (screenHeight - BarPainter.PIN_HEIGHT));
		BarPainter.drawPin(graphics, mc.font, pin, x, y, Util.getMillis());
	}
}

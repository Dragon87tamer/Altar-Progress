package io.github.dragon87tamer.altarprogress;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.common.tile.TileAltar;

/**
 * The altar you've pinned to the screen.
 *
 * While it's in range we copy its real numbers every tick. Once it's out of range (or in another
 * dimension) the server stops telling us about it, so we carry on counting from the last copy.
 */
public final class PinnedAltar
{
	@Nullable
	private static BlockPos pos;
	private static ResourceKey<Level> dimension;
	private static AltarSnapshot last;
	private static int ticksSinceSeen;
	private static int ticksMissing;
	private static SmoothProgress smooth;

	private PinnedAltar()
	{
	}

	/** Pin the altar you're looking at. Anywhere else, or on the altar already pinned, unpin. */
	public static void toggle(Minecraft mc)
	{
		if (mc.level == null || mc.player == null)
			return;
		TileAltar altar = AltarReader.lookedAt(mc);
		String message;
		if (altar != null && !(altar.getBlockPos().equals(pos) && mc.level.dimension() == dimension))
		{
			pos = altar.getBlockPos().immutable();
			dimension = mc.level.dimension();
			last = AltarSnapshot.of(altar);
			ticksSinceSeen = 0;
			smooth = new SmoothProgress();
			message = "altarprogress.pin.pinned";
		} else if (pos != null)
		{
			clear();
			message = "altarprogress.pin.unpinned";
		} else
			message = "altarprogress.pin.look";
		mc.player.displayClientMessage(Component.translatable(message), true);
	}

	public static void clear()
	{
		pos = null;
		last = null;
	}

	/** Runs 20 times a second. */
	public static void tick(Minecraft mc)
	{
		if (pos == null || mc.level == null || mc.isPaused())
			return;
		ticksSinceSeen++;
		if (mc.level.dimension() != dimension || !mc.level.isLoaded(pos))
			return;
		if (mc.level.getBlockEntity(pos) instanceof TileAltar altar)
		{
			last = AltarSnapshot.of(altar);
			ticksSinceSeen = 0;
			ticksMissing = 0;
		} else if (++ticksMissing > 100)
			clear(); // area has been loaded for a while and there's no altar: it was broken
	}

	/** @return what to draw, or null if nothing is pinned */
	@Nullable
	public static PinView view(Minecraft mc)
	{
		if (pos == null || mc.level == null)
			return null;
		boolean estimated = ticksSinceSeen > 40;
		AltarSnapshot now = estimated ? last.after(ticksSinceSeen, mc.level) : last;
		if (now.input().isEmpty())
			return new PinView(now.input(), Component.translatable("altarprogress.pin.empty").getString(), 0F, PinView.GREY);

		BarData bar = now.toBar(mc.level, pos, smooth, Util.getMillis());
		String about = estimated ? "~" : "";
		if (bar == null)
			return new PinView(now.input(), about + Component.translatable("altarprogress.pin.done").getString(), 1F, PinView.GREEN);
		return PinView.of(bar, about);
	}
}

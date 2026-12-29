package io.github.dragon87tamer.altarprogress;

import net.minecraft.world.item.ItemStack;

/** What the small pinned box shows: an item, a line of text and how full the bar is. */
public record PinView(ItemStack item, String status, float fraction, int colour)
{
	public static final int GREY = 0xFFB8B0B0;
	public static final int GREEN = 0xFF55FF55;
	public static final int RED = 0xFFFF5555;

	/** @param about "~" when the numbers are worked out rather than read from the altar */
	public static PinView of(BarData bar, String about)
	{
		ItemStack making = bar.output().copy();
		making.setCount(bar.input().getCount());
		boolean low = bar.missingLp() > 0;
		return new PinView(making, about + (low ? BarPainter.missingText(bar.missingLp()) : bar.timeText()), bar.fraction(), low ? RED : GREY);
	}
}

package io.github.dragon87tamer.altarprogress;

import net.minecraft.world.item.ItemStack;

/**
 * Everything the bar needs to draw one frame.
 *
 * @param input     what's in the altar (the stack count matters)
 * @param output    what it is turning into
 * @param progress  LP put in so far
 * @param total     LP needed for the whole stack
 * @param missingLp how much more LP the altar needs to finish, 0 if it has enough
 * @param ticksLeft time to finish, in ticks (20 per second)
 */
public record BarData(ItemStack input, ItemStack output, int progress, int total, int missingLp, int ticksLeft)
{
	public float fraction()
	{
		return total <= 0 ? 0F : Math.min(1F, Math.max(0F, progress / (float) total));
	}

	/** 95 seconds -> "1m 35s" */
	public String timeText()
	{
		int seconds = (ticksLeft + 19) / 20;
		if (seconds >= 3600)
			return seconds / 3600 + "h " + seconds % 3600 / 60 + "m";
		if (seconds >= 60)
			return seconds / 60 + "m " + seconds % 60 + "s";
		return seconds + "s";
	}
}

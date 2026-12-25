package io.github.dragon87tamer.altarprogress;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Saved bar position.
 *
 * Stored as fractions rather than pixels: 0 = left/top edge, 0.5 = middle, 1 = right/bottom edge.
 * That way the bar stays put when the window or GUI scale changes, and can never end up off screen.
 */
public final class BarConfig
{
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.DoubleValue X;
	public static final ForgeConfigSpec.DoubleValue Y;

	static
	{
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		builder.comment("Bar position. Easier to change in game with /altarbar").push("position");
		X = builder.comment("0 = left edge, 1 = right edge").defineInRange("x", 0.5, 0.0, 1.0);
		Y = builder.comment("0 = top edge, 1 = bottom edge").defineInRange("y", 0.68, 0.0, 1.0);
		builder.pop();
		SPEC = builder.build();
	}

	private BarConfig()
	{
	}

	public static void save(double x, double y)
	{
		X.set(x);
		Y.set(y);
		SPEC.save();
	}
}

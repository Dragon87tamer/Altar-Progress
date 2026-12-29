package io.github.dragon87tamer.altarprogress;

import javax.annotation.Nullable;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import wayoftime.bloodmagic.common.tile.TileAltar;

/** Finds the altar you're looking at and works out what it's doing. Only ever reads, never changes anything. */
public final class AltarReader
{
	private static final SmoothProgress SMOOTH = new SmoothProgress();

	private AltarReader()
	{
	}

	@Nullable
	public static TileAltar lookedAt(Minecraft mc)
	{
		if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
			return null;
		return mc.level.getBlockEntity(hit.getBlockPos()) instanceof TileAltar altar ? altar : null;
	}

	/** @return null when there is nothing to show, which hides the bar */
	@Nullable
	public static BarData read(Minecraft mc)
	{
		TileAltar altar = lookedAt(mc);
		return altar == null ? null : AltarSnapshot.of(altar).toBar(mc.level, altar.getBlockPos(), SMOOTH, Util.getMillis());
	}
}

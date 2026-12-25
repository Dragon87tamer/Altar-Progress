package io.github.dragon87tamer.altarprogress;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import wayoftime.bloodmagic.common.tile.TileAltar;
import wayoftime.bloodmagic.impl.BloodMagicAPI;
import wayoftime.bloodmagic.recipe.RecipeBloodAltar;

/** Finds the altar you're looking at and works out what it's doing. Only ever reads, never changes anything. */
public final class AltarReader
{
	private static final SmoothProgress SMOOTH = new SmoothProgress();

	private AltarReader()
	{
	}

	/** @return null when there is nothing to show, which hides the bar */
	@Nullable
	public static BarData read(Minecraft mc)
	{
		if (mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK)
			return null;
		if (!(mc.level.getBlockEntity(hit.getBlockPos()) instanceof TileAltar altar))
			return null;

		ItemStack input = altar.getItem(0);
		if (input.isEmpty())
			return null;

		// Ask Blood Magic for the recipe, so costs changed by the modpack are picked up automatically.
		RecipeBloodAltar recipe = BloodMagicAPI.INSTANCE.getRecipeRegistrar().getBloodAltar(mc.level, input);

		// Recipes count altar tiers from 0, altars count from 1.
		if (recipe == null || recipe.getMinimumTier() >= altar.getTier())
			return null;

		// The altar converts the whole stack in one go, so the cost is per item x item count.
		int total = recipe.getSyphon() * input.getCount();
		int rate = Math.max(1, (int) (recipe.getConsumeRate() * (1 + altar.getConsumptionMultiplier())));
		int synced = altar.isActive() ? altar.getProgress() : 0;
		int stored = altar.getCurrentBlood() + altar.getTotalCharge();
		int missing = Math.max(0, total - synced - stored);

		List<Object> craft = List.of(hit.getBlockPos(), recipe.getId(), input.getCount());
		int available = altar.isActive() ? altar.getCurrentBlood() : 0;
		int progress = SMOOTH.update(craft, synced, total, rate, available, Util.getMillis());

		// Stored charge (from Charging Runes) is used up instantly, so it takes no time.
		int slowLp = Math.max(0, total - progress - altar.getTotalCharge());
		int ticksLeft = (slowLp + rate - 1) / rate;

		return new BarData(input, recipe.getOutput(), progress, total, missing, ticksLeft);
	}
}

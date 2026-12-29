package io.github.dragon87tamer.altarprogress;

import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.common.tile.TileAltar;
import wayoftime.bloodmagic.impl.BloodMagicAPI;
import wayoftime.bloodmagic.recipe.RecipeBloodAltar;

/** What an altar looked like at one moment. Being a copy, it still works after you walk away from the altar. */
public record AltarSnapshot(ItemStack input, int tier, boolean active, int progress, int blood, int charge, float speedBonus)
{
	/** The altar waits this long between finishing one craft and starting the next. */
	private static final int COOLDOWN_TICKS = 30;

	public static AltarSnapshot of(TileAltar altar)
	{
		return new AltarSnapshot(altar.getItem(0).copy(), altar.getTier(), altar.isActive(), altar.isActive() ? altar.getProgress() : 0,
				altar.getCurrentBlood(), altar.getTotalCharge(), altar.getConsumptionMultiplier());
	}

	/** @return the recipe this altar can make from what's in it, or null */
	@Nullable
	public RecipeBloodAltar recipe(Level level)
	{
		if (input.isEmpty())
			return null;
		// Ask Blood Magic for the recipe, so costs changed by the modpack are picked up automatically.
		RecipeBloodAltar recipe = BloodMagicAPI.INSTANCE.getRecipeRegistrar().getBloodAltar(level, input);
		// Recipes count altar tiers from 0, altars count from 1.
		return recipe == null || recipe.getMinimumTier() >= tier ? null : recipe;
	}

	/** LP used per tick */
	public int rate(RecipeBloodAltar recipe)
	{
		return Math.max(1, (int) (recipe.getConsumeRate() * (1 + speedBonus)));
	}

	/** The altar converts the whole stack in one go, so the cost is per item x item count. */
	public int total(RecipeBloodAltar recipe)
	{
		return recipe.getSyphon() * input.getCount();
	}

	/**
	 * Works out where the altar should be after some time has passed, following slates on to the next tier.
	 * Used when the altar is too far away for the server to send us updates.
	 */
	public AltarSnapshot after(int ticks, Level level)
	{
		AltarSnapshot now = this;
		while (ticks > 0)
		{
			RecipeBloodAltar recipe = now.recipe(level);
			if (recipe == null)
				return now;

			int needed = Math.max(0, now.total(recipe) - now.progress);
			int fromCharge = Math.min(now.charge, needed);
			int fromBlood = needed - fromCharge;
			int rate = now.rate(recipe);
			int ticksNeeded = (fromBlood + rate - 1) / rate;

			if (fromBlood > now.blood || ticksNeeded > ticks)
			{
				// Doesn't finish: either it runs dry or there hasn't been enough time yet.
				int used = (int) Math.min(Math.min(now.blood, fromBlood), (long) ticks * rate);
				return new AltarSnapshot(now.input, now.tier, true, now.progress + fromCharge + used, now.blood - used, now.charge - fromCharge, now.speedBonus);
			}

			ItemStack result = recipe.getOutput().copy();
			result.setCount(now.input.getCount());
			now = new AltarSnapshot(result, now.tier, true, 0, now.blood - fromBlood, now.charge - fromCharge, now.speedBonus);
			ticks -= ticksNeeded + COOLDOWN_TICKS;
		}
		return now;
	}

	/** @return numbers for the bar, or null if the altar isn't making anything */
	@Nullable
	public BarData toBar(Level level, Object altarId, SmoothProgress smooth, long now)
	{
		RecipeBloodAltar recipe = recipe(level);
		if (recipe == null)
			return null;

		int total = total(recipe);
		int rate = rate(recipe);
		int missing = Math.max(0, total - progress - blood - charge);
		Object craft = java.util.List.of(altarId, recipe.getId(), input.getCount());
		int shown = smooth.update(craft, progress, total, rate, active ? blood : 0, now);

		// Stored charge (from Charging Runes) is used up instantly, so it takes no time.
		int slowLp = Math.max(0, total - shown - charge);
		return new BarData(input, recipe.getOutput(), shown, total, missing, (slowLp + rate - 1) / rate);
	}
}

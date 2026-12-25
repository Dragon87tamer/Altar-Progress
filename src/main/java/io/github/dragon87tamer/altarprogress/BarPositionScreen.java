package io.github.dragon87tamer.altarprogress;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.common.item.BloodMagicItems;

/** Opened by /altarbar. Drag the example bar, Apply to save and lock it, OK to close. */
public class BarPositionScreen extends Screen
{
	private final BarData example = new BarData(new ItemStack(BloodMagicItems.SLATE.get(), 8), new ItemStack(BloodMagicItems.REINFORCED_SLATE.get()), 6720, 16000, 0, 1856);

	private double fx = BarConfig.X.get();
	private double fy = BarConfig.Y.get();
	private boolean locked;
	private boolean dragging;
	private double grabX;
	private double grabY;
	private Button applyButton;

	public BarPositionScreen()
	{
		super(Component.translatable("altarprogress.screen.title"));
	}

	@Override
	protected void init()
	{
		int cx = width / 2;
		applyButton = addRenderableWidget(Button.builder(applyLabel(), b -> toggleLock()).bounds(cx - 104, 34, 100, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("altarprogress.screen.ok"), b -> {
			save();
			onClose();
		}).bounds(cx + 4, 34, 100, 20).build());
	}

	private Component applyLabel()
	{
		return Component.translatable(locked ? "altarprogress.screen.move" : "altarprogress.screen.apply");
	}

	private void toggleLock()
	{
		if (!locked)
			save();
		locked = !locked;
		dragging = false;
		applyButton.setMessage(applyLabel());
	}

	private void save()
	{
		BarConfig.save(fx, fy);
	}

	private int barWidth()
	{
		return BarPainter.width(font, example, width);
	}

	private int barX()
	{
		return (int) Math.round(fx * (width - barWidth()));
	}

	private int barY()
	{
		return (int) Math.round(fy * (height - BarPainter.HEIGHT));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick)
	{
		// No dark background, so you can see how the bar sits against the rest of your screen.
		int x = barX(), y = barY(), w = barWidth();
		int outline = locked ? 0xFF55FF55 : 0xFFFFFFFF;
		g.renderOutline(x - 1, y - 1, w + 2, BarPainter.HEIGHT + 2, outline);
		BarPainter.draw(g, font, example, x, y, w, Util.getMillis());

		// Lift the text and buttons above the item icons in case the bar is dragged behind them.
		g.pose().pushPose();
		g.pose().translate(0, 0, 300);
		g.drawCenteredString(font, title, width / 2, 8, 0xFFFFFFFF);
		g.drawCenteredString(font, Component.translatable(locked ? "altarprogress.screen.locked" : "altarprogress.screen.hint"), width / 2, 20, 0xFFB8B0B0);
		super.render(g, mouseX, mouseY, partialTick);
		g.pose().popPose();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button)
	{
		if (super.mouseClicked(mouseX, mouseY, button))
			return true; // a button was pressed
		int x = barX(), y = barY();
		if (!locked && button == 0 && mouseX >= x && mouseX < x + barWidth() && mouseY >= y && mouseY < y + BarPainter.HEIGHT)
		{
			dragging = true;
			grabX = mouseX - x;
			grabY = mouseY - y;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
	{
		if (!dragging)
			return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
		fx = Mth.clamp((mouseX - grabX) / Math.max(1, width - barWidth()), 0.0, 1.0);
		fy = Mth.clamp((mouseY - grabY) / Math.max(1, height - BarPainter.HEIGHT), 0.0, 1.0);
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button)
	{
		dragging = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean isPauseScreen()
	{
		return false;
	}
}

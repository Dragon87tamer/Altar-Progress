package io.github.dragon87tamer.altarprogress;

import javax.annotation.Nullable;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.common.item.BloodMagicItems;

/** Opened by /altarbar. Drag the example boxes, Apply to save and lock it, OK to close. */
public class BarPositionScreen extends Screen
{
	private final BarData example = new BarData(new ItemStack(BloodMagicItems.SLATE.get(), 8), new ItemStack(BloodMagicItems.REINFORCED_SLATE.get()), 6720, 16000, 0, 1856);

	/** Something that can be dragged. x and y are fractions, as in BarConfig. */
	private static final class Box
	{
		private final int height;
		private double x;
		private double y;

		private Box(double x, double y, int height)
		{
			this.x = x;
			this.y = y;
			this.height = height;
		}
	}

	private final Box bar = new Box(BarConfig.X.get(), BarConfig.Y.get(), BarPainter.HEIGHT);
	private final Box pin = new Box(BarConfig.PIN_X.get(), BarConfig.PIN_Y.get(), BarPainter.PIN_HEIGHT);
	private boolean locked;
	@Nullable
	private Box dragging;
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
		dragging = null;
		applyButton.setMessage(applyLabel());
	}

	private void save()
	{
		BarConfig.save(bar.x, bar.y, pin.x, pin.y);
	}

	private int boxWidth(Box box)
	{
		return box == bar ? BarPainter.width(font, example, width) : BarPainter.PIN_WIDTH;
	}

	private int left(Box box)
	{
		return (int) Math.round(box.x * (width - boxWidth(box)));
	}

	private int top(Box box)
	{
		return (int) Math.round(box.y * (height - box.height));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick)
	{
		// No dark background, so you can see how the boxes sit against the rest of your screen.
		int outline = locked ? 0xFF55FF55 : 0xFFFFFFFF;
		for (Box box : new Box[] { bar, pin })
			g.renderOutline(left(box) - 1, top(box) - 1, boxWidth(box) + 2, box.height + 2, outline);
		BarPainter.draw(g, font, example, left(bar), top(bar), boxWidth(bar), Util.getMillis());
		BarPainter.drawPin(g, font, PinView.of(example, ""), left(pin), top(pin), Util.getMillis());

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
		if (locked || button != 0)
			return false;
		for (Box box : new Box[] { pin, bar })
		{
			int x = left(box), y = top(box);
			if (mouseX >= x && mouseX < x + boxWidth(box) && mouseY >= y && mouseY < y + box.height)
			{
				dragging = box;
				grabX = mouseX - x;
				grabY = mouseY - y;
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY)
	{
		if (dragging == null)
			return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
		dragging.x = Mth.clamp((mouseX - grabX) / Math.max(1, width - boxWidth(dragging)), 0.0, 1.0);
		dragging.y = Mth.clamp((mouseY - grabY) / Math.max(1, height - dragging.height), 0.0, 1.0);
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button)
	{
		dragging = null;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean isPauseScreen()
	{
		return false;
	}
}

package io.github.dragon87tamer.altarprogress;

import java.util.Locale;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** Draws the bar. Used by both the in-game overlay and the positioning screen, so they always match. */
public final class BarPainter
{
	public static final int HEIGHT = 50;
	public static final int PIN_WIDTH = 150;
	public static final int PIN_HEIGHT = 42;
	private static final int MIN_WIDTH = 180;
	private static final int PAD = 5;
	private static final int ICON = 16;
	private static final int BAR_HEIGHT = 12;
	private static final String ARROW = "\u2192";

	// Colours are 0xAARRGGBB: opacity, red, green, blue.
	private static final int PANEL = 0xB0100808;
	private static final int BORDER = 0xFF4A1010;
	private static final int TRACK = 0xFF1C0A0A;
	private static final int FILL_TOP = 0xFFE02828;
	private static final int FILL_BOTTOM = 0xFF7A0808;
	private static final int SHINE = 0x40FFFFFF;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFB8B0B0;
	private static final int WARNING = 0xFFFF5555;

	private BarPainter()
	{
	}

	private static String inputText(BarData data)
	{
		String name = data.input().getHoverName().getString();
		return data.input().getCount() > 1 ? name + " x" + data.input().getCount() : name;
	}

	/** Wide enough for the item names, but never wider than the screen. */
	public static int width(Font font, BarData data, int screenWidth)
	{
		int names = PAD * 2 + ICON * 2 + 6 + font.width(inputText(data)) + font.width(ARROW) + 12
				+ font.width(data.output().getHoverName().getString());
		// Room for the longest the bottom row can get, so its two halves never overlap
		// and the bar doesn't change size as the numbers go up.
		int bottom = PAD * 2 + font.width(lpText(data.total(), data.total())) + 14 + font.width(missingText(data.total()));
		return Math.min(Math.max(MIN_WIDTH, Math.max(names, bottom)), screenWidth);
	}

	public static void draw(GuiGraphics g, Font font, BarData data, int x, int y, int width, long now)
	{
		int right = x + width;
		g.fill(x, y, right, y + HEIGHT, PANEL);

		// Top row: [icon] Blank Slate x8  ->  [icon] Reinforced Slate
		String from = inputText(data);
		int tx = x + PAD;
		g.renderItem(data.input(), tx, y + 3);
		tx += ICON + 3;
		g.drawString(font, from, tx, y + 7, WHITE, true);
		tx += font.width(from) + 6;
		g.drawString(font, ARROW, tx, y + 7, GREY, true);
		tx += font.width(ARROW) + 6;
		g.renderItem(data.output(), tx, y + 3);
		tx += ICON + 3;
		g.drawString(font, data.output().getHoverName().getString(), tx, y + 7, WHITE, true);

		// Middle: the loading bar
		int bx = x + PAD, by = y + 22, bw = width - PAD * 2;
		drawBar(g, font, data.fraction(), bx, by, bw, now);

		// Bottom row: LP on the left, time left (or how much LP is missing) on the right
		boolean low = data.missingLp() > 0;
		g.drawString(font, lpText(data.progress(), data.total()), bx, y + 38, low ? WARNING : GREY, true);
		String status = low ? missingText(data.missingLp()) : data.timeText();
		g.drawString(font, status, right - PAD - font.width(status), y + 38, low ? WARNING : GREY, true);
	}

	/** The small pinned box: [icon] name / time left, with a bar underneath. */
	public static void drawPin(GuiGraphics g, Font font, PinView pin, int x, int y, long now)
	{
		g.fill(x, y, x + PIN_WIDTH, y + PIN_HEIGHT, PANEL);
		int tx = x + PAD;
		if (!pin.item().isEmpty())
		{
			g.renderItem(pin.item(), tx, y + 4);
			tx += ICON + 4;
			String count = pin.item().getCount() > 1 ? " x" + pin.item().getCount() : "";
			int room = x + PIN_WIDTH - PAD - tx - font.width(count);
			g.drawString(font, font.plainSubstrByWidth(pin.item().getHoverName().getString(), room) + count, tx, y + 4, WHITE, true);
		}
		g.drawString(font, pin.status(), tx, y + 14, pin.colour(), true);
		drawBar(g, font, pin.fraction(), x + PAD, y + 25, PIN_WIDTH - PAD * 2, now);
	}

	private static void drawBar(GuiGraphics g, Font font, float fraction, int bx, int by, int bw, long now)
	{
		g.fill(bx, by, bx + bw, by + BAR_HEIGHT, BORDER);
		int innerX = bx + 1, innerY = by + 1, innerW = bw - 2, innerH = BAR_HEIGHT - 2;
		g.fill(innerX, innerY, innerX + innerW, innerY + innerH, TRACK);
		int filled = Math.round(innerW * fraction);
		if (filled > 0)
		{
			g.fillGradient(innerX, innerY, innerX + filled, innerY + innerH, FILL_TOP, FILL_BOTTOM);
			// A soft highlight sweeps along the filled part every 2 seconds.
			int shineX = innerX - 14 + (int) ((innerW + 14) * (now % 2000L) / 2000L);
			int s0 = Math.max(innerX, shineX), s1 = Math.min(innerX + filled, shineX + 14);
			if (s1 > s0)
				g.fill(s0, innerY, s1, innerY + innerH, SHINE);
		}
		String percent = (int) (fraction * 100) + "%";
		g.drawString(font, percent, bx + (bw - font.width(percent)) / 2, by + 2, WHITE, true);
	}

	private static String lpText(int progress, int total)
	{
		return number(progress) + " / " + number(total) + " LP";
	}

	public static String missingText(int missing)
	{
		return "Needs " + number(missing) + " more";
	}

	private static String number(int value)
	{
		return String.format(Locale.UK, "%,d", value);
	}
}

package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.utils.EnumWithText;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum PreviewBackground implements EnumWithText {

	DARK(0x66000000, 0x66000000),
	GRAY(0xFF3C3C3C, 0xFF4A4A4A),
	LIGHT(0xFF8C8C8C, 0xFF9C9C9C);

	private static final int CELL = 8;

	private final int first;
	private final int second;

	PreviewBackground(int first, int second) {
		this.first = first;
		this.second = second;
	}

	public PreviewBackground next() {
		PreviewBackground[] values = values();
		return values[(ordinal() + 1) % values.length];
	}

	public void render(ConfigPainter painter, int left, int top, int right, int bottom) {

		painter.fill(left, top, right, bottom, first);
		if (first == second) {
			return;
		}

		for (int y = top; y < bottom; y += CELL) {
			int shift = (y - top) / CELL % 2 * CELL;
			for (int x = left + shift; x < right; x += 2 * CELL) {
				painter.fill(x, y, Math.min(x + CELL, right), Math.min(y + CELL, bottom), second);
			}
		}
	}

	@Override
	public Component getText() {
		return TalkingHeads.text("config.preview.background." + name().toLowerCase(Locale.ROOT));
	}

}
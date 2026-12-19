package me.zipestudio.talkingheads.client.screen.config;

import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ConfigLayout {

	public static final int MIN_SIDEBAR_WIDTH = 140;
	public static final int MAX_SIDEBAR_WIDTH = 220;
	public static final int MIN_PREVIEW_WIDTH = 90;
	public static final int MAX_PREVIEW_WIDTH = 200;
	public static final int NARROW_PREVIEW_WIDTH = 170;
	public static final int MAX_PANEL_HEIGHT = 262;
	public static final int ROW_HEIGHT = 18;
	public static final int ROW_GAP = 2;
	public static final int GAP = 4;
	public static final int HEADING_HEIGHT = 11;
	public static final int GROUP_GAP = 7;
	public static final int FRAME_PAD = 6;
	public static final int EDGE = 6;
	public static final int TITLE_HEIGHT = 20;
	public static final int SCROLL_STEP = ROW_HEIGHT + ROW_GAP;
	public static final int CONTROL_SIZE = ROW_HEIGHT;

	public int sidebarWidth = MAX_SIDEBAR_WIDTH;
	public int previewWidth = MAX_PREVIEW_WIDTH;
	public int panelLeft;
	public int panelTop;
	public int panelRight;
	public int panelBottom;
	public int contentLeft;
	public int contentRight;
	public int contentTop;
	public int contentBottom;
	public int footerY;
	public int previewLeft;
	public int previewTop;
	public int previewRight;
	public int previewBottom;

	public void measure(int screenWidth, int screenHeight) {
		int available = screenWidth - 2 * EDGE - 3 * FRAME_PAD;
		sidebarWidth = Math.clamp(available - NARROW_PREVIEW_WIDTH, MIN_SIDEBAR_WIDTH, MAX_SIDEBAR_WIDTH);
		previewWidth = Math.clamp(available - sidebarWidth, MIN_PREVIEW_WIDTH, MAX_PREVIEW_WIDTH);

		int panelWidth = previewWidth + sidebarWidth + 3 * FRAME_PAD;
		int panelHeight = Math.min(screenHeight - 2 * EDGE, MAX_PANEL_HEIGHT);
		panelLeft = (screenWidth - panelWidth) / 2;
		panelTop = (screenHeight - panelHeight) / 2;
		panelRight = panelLeft + panelWidth;
		panelBottom = panelTop + panelHeight;

		previewLeft = panelLeft + FRAME_PAD;
		previewRight = previewLeft + previewWidth;
		contentLeft = previewRight + FRAME_PAD;
		contentRight = contentLeft + sidebarWidth;

		contentTop = panelTop + TITLE_HEIGHT + 1;
		footerY = panelBottom - FRAME_PAD - ROW_HEIGHT;
		contentBottom = footerY - FRAME_PAD - 1;

		previewTop = contentTop + FRAME_PAD;
		previewBottom = contentBottom - FRAME_PAD / 2;
	}

	public void frame(ConfigPainter painter, Component title) {
		painter.panel(panelLeft, panelTop, panelRight, panelBottom);
		painter.title(title, (panelLeft + panelRight) / 2, panelTop + (TITLE_HEIGHT - 8) / 2);
		painter.rule(panelLeft + FRAME_PAD, contentTop - 1, panelRight - panelLeft - 2 * FRAME_PAD);
		painter.rule(panelLeft + FRAME_PAD, contentBottom + FRAME_PAD / 2, panelRight - panelLeft - 2 * FRAME_PAD);
	}

	public int viewportHeight() {
		return contentBottom - contentTop;
	}

	public boolean overSidebar(double x, double y) {
		return x >= contentLeft && x < panelRight && y >= panelTop && y < panelBottom;
	}

	public boolean overPreview(double x, double y) {
		return x >= previewLeft && x < previewRight && y >= previewTop && y < previewBottom;
	}

	public Column column(ConfigPainter painter, int scroll) {
		return new Column(painter, contentLeft, sidebarWidth, previewTop - scroll);
	}

	public Pair footer() {
		return pair(contentLeft, footerY, sidebarWidth);
	}

	private static Pair pair(int x, int y, int width) {
		int half = (width - ROW_GAP) / 2;
		return new Pair(new Slot(x, y, half, ROW_HEIGHT), new Slot(x + width - half, y, half, ROW_HEIGHT));
	}

	public Slot control(int index) {
		return new Slot(previewLeft + index * (CONTROL_SIZE + GAP), footerY, CONTROL_SIZE, CONTROL_SIZE);
	}

	public record Slot(int x, int y, int width, int height) {

	}

	public record Pair(Slot left, Slot right) {

	}

	public static class Column {

		private final ConfigPainter painter;
		private final int x;
		private final int width;
		private final int top;
		private int cursorY;
		private boolean afterRow;

		private Column(ConfigPainter painter, int x, int width, int top) {
			this.painter = painter;
			this.x = x;
			this.width = width;
			this.top = top;
			cursorY = top;
		}

		public void heading(Component label) {
			if (afterRow) {
				cursorY += GROUP_GAP - ROW_GAP;
			}

			painter.heading(label, x + width / 2, cursorY);
			cursorY += HEADING_HEIGHT;
			afterRow = false;
		}

		public Slot full() {
			Slot slot = new Slot(x, cursorY, width, ROW_HEIGHT);
			cursorY += ROW_HEIGHT + ROW_GAP;
			afterRow = true;
			return slot;
		}

		public Pair pair() {
			return ConfigLayout.pair(x, full().y(), width);
		}

		public int height() {
			return cursorY - top;
		}

	}

}
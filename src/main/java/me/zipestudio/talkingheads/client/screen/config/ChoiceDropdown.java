package me.zipestudio.talkingheads.client.screen.config;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class ChoiceDropdown {

	private static final int ROW_HEIGHT = 12;
	private static final int COLOR_BACKDROP = 0xF0100010;
	private static final int COLOR_BORDER = 0xFF808080;
	private static final int COLOR_HOVERED = 0x66FFFFFF;
	private static final int COLOR_CHOSEN = 0x33FFFFFF;
	private static final int COLOR_LABEL = 0xFFB0B0B0;
	private static final int COLOR_LABEL_CHOSEN = 0xFFFFFFFF;

	private boolean open;
	private AbstractWidget owner;
	private List<Object> values = List.of();
	private Object chosen;
	private Function<Object, Component> labels = value -> Component.empty();
	private Consumer<Object> onPick = value -> {

	};
	private int left;
	private int top;
	private int right;
	private int bottom;

	public boolean isOpen() {
		return open;
	}

	public boolean isOpenFor(AbstractWidget widget) {
		return open && owner == widget;
	}

	public void close() {
		open = false;
	}

	@SuppressWarnings("unchecked")
	public <T> void open(AbstractWidget owner, int screenHeight, List<T> values, T chosen,
			Function<T, Component> labels, Consumer<T> onPick) {
		this.owner = owner;
		this.values = (List<Object>) values;
		this.chosen = chosen;
		this.labels = value -> labels.apply((T) value);
		this.onPick = value -> onPick.accept((T) value);
		open = true;

		int height = values.size() * ROW_HEIGHT + 2;
		left = owner.getX();
		right = owner.getX() + owner.getWidth();

		int below = owner.getY() + owner.getHeight();
		if (below + height <= screenHeight) {
			top = below;
		} else if (owner.getY() - height >= 0) {
			top = owner.getY() - height;
		} else {
			top = Math.max(0, screenHeight - height);
		}

		bottom = top + height;
	}

	public boolean over(double mouseX, double mouseY) {
		return open && mouseX >= left && mouseX < right && mouseY >= top && mouseY < bottom;
	}

	public boolean mouseClicked(double mouseX, double mouseY, boolean leftButton) {
		if (!open) {
			return false;
		}

		boolean onList = over(mouseX, mouseY);
		open = false;
		if (!leftButton || !onList) {
			return true;
		}

		int index = indexAt(mouseY);
		if (index >= 0) {
			chosen = values.get(index);
			onPick.accept(chosen);
		}

		return true;
	}

	private int indexAt(double mouseY) {
		int index = (int) ((mouseY - top - 1) / ROW_HEIGHT);
		return index >= 0 && index < values.size() ? index : -1;
	}

	public void render(ConfigPainter painter, int mouseX, int mouseY) {
		if (!open || values.isEmpty()) {
			return;
		}

		painter.raise();
		painter.fill(left, top, right, bottom, COLOR_BACKDROP);

		int hovered = over(mouseX, mouseY) ? indexAt(mouseY) : -1;
		for (int i = 0; i < values.size(); i++) {
			int rowTop = top + 1 + i * ROW_HEIGHT;
			boolean picked = values.get(i).equals(chosen);

			if (i == hovered) {
				painter.fill(left + 1, rowTop, right - 1, rowTop + ROW_HEIGHT, COLOR_HOVERED);
			} else if (picked) {
				painter.fill(left + 1, rowTop, right - 1, rowTop + ROW_HEIGHT, COLOR_CHOSEN);
			}

			int color = picked || i == hovered ? COLOR_LABEL_CHOSEN : COLOR_LABEL;
			painter.text(labels.apply(values.get(i)), left + 5, rowTop + 2, color);
		}

		painter.frame(left, top, right, bottom, COLOR_BORDER);
		painter.lower();
	}

}
package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.screen.config.ConfigLayout.Slot;
import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Choice;
import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Slider;
import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Toggle;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ConfigWidgets {

	private static final long TOOLTIP_DELAY_MS = 500L;
	private static final int ICON_SIZE = 16;
	private static final int TINT_ALPHA = 0x60000000;
	private static final BooleanSupplier ALWAYS = () -> true;

	private final TalkingHeadsConfig config;
	private final Consumer<AbstractWidget> sink;
	private final Runnable onChange;
	private final List<Entry> entries = new ArrayList<>();
	private final List<ValueSlider> sliders = new ArrayList<>();
	private final List<IconButton> iconButtons = new ArrayList<>();
	private final ChoiceDropdown dropdown = new ChoiceDropdown();
	private int screenHeight;

	public ConfigWidgets(TalkingHeadsConfig config, Consumer<AbstractWidget> sink, Runnable onChange) {
		this.config = config;
		this.sink = sink;
		this.onChange = onChange;
	}

	public void clear() {
		entries.clear();
		sliders.clear();
		iconButtons.clear();
		dropdown.close();
	}

	public static <T extends AbstractWidget> T tip(T widget, Component text) {
		widget.setTooltip(Tooltip.create(text));
		//? if >=1.21 {
		widget.setTooltipDelay(Duration.ofMillis(TOOLTIP_DELAY_MS));
		//?} else {
		/*widget.setTooltipDelay((int) TOOLTIP_DELAY_MS);
		*///?}
		return widget;
	}

	public Button button(Slot slot, String key, Runnable action) {
		return button(slot, () -> TalkingHeads.text(key), TalkingHeads.text(key + ".description"), action);
	}

	public Button button(Slot slot, Supplier<Component> label, Component tooltip, Runnable action) {
		Button widget = Button.builder(label.get(), ignored -> action.run())
				.bounds(slot.x(), slot.y(), slot.width(), slot.height())
				.build();

		tip(widget, tooltip);
		sink.accept(widget);
		return widget;
	}

	public void iconButton(Slot slot, String icon, Supplier<Component> label, Component description,
			Supplier<IconState> state, Runnable action, Runnable reset) {
		Button widget = Button.builder(Component.empty(), ignored -> {
					action.run();
					refreshIconTooltips();
				})
				.bounds(slot.x(), slot.y(), slot.width(), slot.height())
				.createNarration(ignored -> label.get().copy())
				.build();

		IconButton button = new IconButton(widget, TalkingHeads.id("textures/gui/icon/" + icon + ".png"), label, description, state, reset);
		button.refreshTooltip();
		sink.accept(widget);
		iconButtons.add(button);
	}

	private void refreshIconTooltips() {
		for (IconButton button : iconButtons) {
			button.refreshTooltip();
		}
	}

	public void drawIcons(ConfigPainter painter) {
		for (IconButton button : iconButtons) {
			AbstractWidget widget = button.widget();
			int left = widget.getX();
			int top = widget.getY();
			int right = left + widget.getWidth();
			int bottom = top + widget.getHeight();
			IconState state = button.state().get();

			if (state.accent != 0) {
				painter.fill(left + 1, top + 1, right - 1, bottom - 1, TINT_ALPHA | state.accent);
				painter.frame(left, top, right, bottom, 0xFF000000 | state.accent);
			}

			painter.icon(button.icon(), left + (widget.getWidth() - ICON_SIZE) / 2, top + (widget.getHeight() - ICON_SIZE) / 2,
					ICON_SIZE, state.ink);
		}
	}

	public Button toggle(Slot slot, Toggle option) {
		return toggle(slot, option, ALWAYS);
	}

	public Button toggle(Slot slot, Toggle option, BooleanSupplier relevant) {
		Button widget = Button.builder(toggleLabel(option), button -> {
			option.set(config, !option.get(config));
			button.setMessage(toggleLabel(option));
			onChange.run();
		}).bounds(slot.x(), slot.y(), slot.width(), slot.height()).build();

		register(widget, option, relevant, () -> widget.setMessage(toggleLabel(option)));
		return widget;
	}

	public <T> Button choice(Slot slot, Choice<T> option) {
		Button widget = Button.builder(choiceLabel(option), button -> toggleDropdown(button, option))
				.bounds(slot.x(), slot.y(), slot.width(), slot.height()).build();

		register(widget, option, ALWAYS, () -> widget.setMessage(choiceLabel(option)));
		return widget;
	}

	private <T> void toggleDropdown(Button button, Choice<T> option) {
		if (dropdown.isOpenFor(button)) {
			dropdown.close();
			return;
		}

		dropdown.open(button, screenHeight, List.of(option.values().get()), option.get(config), option.text(), value -> {
			option.set(config, value);
			button.setMessage(choiceLabel(option));
			onChange.run();
		});
	}

	public ChoiceDropdown dropdown() {
		return dropdown;
	}

	public void setScreenHeight(int screenHeight) {
		this.screenHeight = screenHeight;
	}

	public ValueSlider slider(Slot slot, Slider option) {
		return slider(slot, option, ALWAYS);
	}

	public ValueSlider slider(Slot slot, Slider option, BooleanSupplier relevant) {
		ValueSlider widget = new ValueSlider(slot, option, config, onChange);
		register(widget, option, relevant, widget::sync);
		sliders.add(widget);
		return widget;
	}

	private void register(AbstractWidget widget, ConfigOption option, BooleanSupplier relevant, Runnable refreshLabel) {
		tip(widget, withResetHint(option.tooltip()));
		sink.accept(widget);
		entries.add(new Entry(widget, option, relevant, refreshLabel));
	}

	public static Component withResetHint(MutableComponent text) {
		return text.append("\n\n").append(TalkingHeads.text("config.hint.reset").withStyle(ChatFormatting.DARK_GRAY));
	}

	public Component toggleLabel(Toggle option) {
		return option.label().append(": ").append(onOff(option.get(config)));
	}

	private <T> Component choiceLabel(Choice<T> option) {
		return option.label().append(": ").append(option.text().apply(option.get(config)));
	}

	public static Component onOff(boolean state) {
		return TalkingHeads.text(state ? "config.on" : "config.off");
	}

	public void refresh(int top, int bottom) {
		for (Entry entry : entries) {
			AbstractWidget widget = entry.widget();
			setVisible(widget, widget.getY() >= top && widget.getY() + widget.getHeight() <= bottom);
			widget.active = entry.relevant().getAsBoolean();
		}
	}

	public static boolean isVisible(AbstractWidget widget) {
		//? if >=26.4 {
		return widget.isVisible();
		//?} else {
		/*return widget.visible;
		*///?}
	}

	public static void setVisible(AbstractWidget widget, boolean visible) {
		//? if >=26.4 {
		widget.setVisible(visible);
		//?} else {
		/*widget.visible = visible;
		*///?}
	}

	public boolean resetHovered(double mouseX, double mouseY) {
		for (IconButton button : iconButtons) {
			if (!button.widget().isMouseOver(mouseX, mouseY)) {
				continue;
			}

			button.reset().run();
			refreshIconTooltips();
			return true;
		}

		for (Entry entry : entries) {
			AbstractWidget widget = entry.widget();
			if (!isVisible(widget) || !widget.active || !widget.isMouseOver(mouseX, mouseY)) {
				continue;
			}

			entry.option().reset(config, TalkingHeadsConfig.getNewInstance());
			entry.refreshLabel().run();
			onChange.run();
			return true;
		}

		return false;
	}

	public boolean nudgeHovered(double mouseX, double mouseY, double scroll) {
		for (ValueSlider slider : sliders) {
			if (!isVisible(slider) || !slider.active || !slider.isMouseOver(mouseX, mouseY)) {
				continue;
			}

			slider.nudge(scroll);
			return true;
		}

		return false;
	}

	public enum IconState {

		PLAIN(0, 0xFFFFFFFF),
		OFF(0, 0xFFC0C0C0),
		ON(0x7DBF3B, 0xFFFFFFFF),
		FAILED(0xD94A4A, 0xFFFFFFFF);

		private final int accent;
		private final int ink;

		IconState(int accent, int ink) {
			this.accent = accent;
			this.ink = ink;
		}

		public static IconState of(boolean on) {
			return on ? ON : OFF;
		}

	}

	private record IconButton(Button widget, Identifier icon, Supplier<Component> label, Component description,
			Supplier<IconState> state, Runnable reset) {

		private void refreshTooltip() {
			tip(widget, withResetHint(label.get().copy().append("\n").append(description.copy().withStyle(ChatFormatting.GRAY))));
		}

	}

	private record Entry(AbstractWidget widget, ConfigOption option, BooleanSupplier relevant, Runnable refreshLabel) {

	}

}
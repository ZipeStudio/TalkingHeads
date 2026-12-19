package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.client.screen.config.ConfigOption.Slider;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class ValueSlider extends AbstractSliderButton {

	private final Slider option;
	private final TalkingHeadsConfig config;
	private final Runnable onChange;
	private long changedAt;

	ValueSlider(ConfigLayout.Slot slot, Slider option, TalkingHeadsConfig config, Runnable onChange) {
		super(slot.x(), slot.y(), slot.width(), slot.height(), Component.empty(), fraction(option, config));
		this.option = option;
		this.config = config;
		this.onChange = onChange;
		updateMessage();
	}

	private static double fraction(Slider option, TalkingHeadsConfig config) {
		double fraction = (option.get(config) - option.min()) / (option.max() - option.min());
		return Math.clamp(fraction, 0.0, 1.0);
	}

	public void sync() {
		value = fraction(option, config);
		updateMessage();
	}

	void nudge(double scroll) {
		if (scroll == 0) {
			return;
		}

		option.set(config, option.get(config) + (scroll > 0 ? option.step() : -option.step()));
		changedAt = System.currentTimeMillis();
		sync();
		onChange.run();
	}

	public boolean isInUse(long holdMs) {
		return ConfigWidgets.isVisible(this) && (isHovered() || System.currentTimeMillis() - changedAt < holdMs);
	}

	@Override
	protected void updateMessage() {
		setMessage(option.label().append(": ").append(option.format().apply(option.get(config))));
	}

	@Override
	protected void applyValue() {
		option.set(config, option.min() + value * (option.max() - option.min()));
		changedAt = System.currentTimeMillis();
		onChange.run();
	}

}
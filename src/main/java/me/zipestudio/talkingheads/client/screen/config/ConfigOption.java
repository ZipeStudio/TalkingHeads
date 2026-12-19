package me.zipestudio.talkingheads.client.screen.config;

import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

import java.util.function.BiConsumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

public sealed interface ConfigOption permits ConfigOption.Toggle, ConfigOption.Choice, ConfigOption.Slider {

	String key();

	void reset(TalkingHeadsConfig config, TalkingHeadsConfig defaults);

	default MutableComponent label() {
		return TalkingHeads.text("config.option." + key() + ".name");
	}

	default MutableComponent tooltip() {
		return TalkingHeads.text("config.option." + key() + ".description");
	}

	record Toggle(String key, Predicate<TalkingHeadsConfig> getter, BiConsumer<TalkingHeadsConfig, Boolean> setter) implements ConfigOption {

		public boolean get(TalkingHeadsConfig config) {
			return getter.test(config);
		}

		public void set(TalkingHeadsConfig config, boolean value) {
			setter.accept(config, value);
		}

		@Override
		public void reset(TalkingHeadsConfig config, TalkingHeadsConfig defaults) {
			set(config, get(defaults));
		}

	}

	record Choice<T>(String key, Supplier<T[]> values, Function<T, Component> text,
			Function<TalkingHeadsConfig, T> getter, BiConsumer<TalkingHeadsConfig, T> setter) implements ConfigOption {

		public T get(TalkingHeadsConfig config) {
			return getter.apply(config);
		}

		public void set(TalkingHeadsConfig config, T value) {
			setter.accept(config, value);
		}

		@Override
		public void reset(TalkingHeadsConfig config, TalkingHeadsConfig defaults) {
			set(config, get(defaults));
		}

	}

	record Slider(String key, double min, double max, double step, DoubleFunction<String> format,
			ToDoubleFunction<TalkingHeadsConfig> getter, ObjDoubleConsumer<TalkingHeadsConfig> setter) implements ConfigOption {

		public double get(TalkingHeadsConfig config) {
			return getter.applyAsDouble(config);
		}

		public void set(TalkingHeadsConfig config, double value) {
			setter.accept(config, snap(value));
		}

		public double snap(double value) {
			double snapped = Math.round(value / step) * step;
			return Math.clamp(snapped, min, max);
		}

		@Override
		public void reset(TalkingHeadsConfig config, TalkingHeadsConfig defaults) {
			set(config, get(defaults));
		}

	}

}
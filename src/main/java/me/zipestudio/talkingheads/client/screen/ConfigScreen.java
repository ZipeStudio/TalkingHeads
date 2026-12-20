package me.zipestudio.talkingheads.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import me.zipestudio.talkingheads.TalkingHeads;
import me.zipestudio.talkingheads.client.TalkingHeadsClient;
import me.zipestudio.talkingheads.client.screen.config.ConfigLayout;
import me.zipestudio.talkingheads.client.screen.config.ConfigLayout.Column;
import me.zipestudio.talkingheads.client.screen.config.ConfigOptions;
import me.zipestudio.talkingheads.client.screen.config.ConfigPainter;
import me.zipestudio.talkingheads.client.screen.config.ConfigWidgets;
import me.zipestudio.talkingheads.client.screen.config.ConfigWidgets.IconState;
import me.zipestudio.talkingheads.client.screen.config.PlayerPreview;
import me.zipestudio.talkingheads.client.screen.config.PlayerPreview.Subject;
import me.zipestudio.talkingheads.client.screen.config.PreviewBackground;
import me.zipestudio.talkingheads.client.screen.config.ValueSlider;
import me.zipestudio.talkingheads.config.TalkingHeadsConfig;
import me.zipestudio.talkingheads.config.option.HeadAnimation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ConfigScreen extends Screen {

	private static final int COLOR_BORDER = 0xFF555555;

	private static PreviewBackground background = PreviewBackground.DARK;

	@Nullable
	private final Screen parent;
	private final TalkingHeadsConfig config;
	private final ConfigLayout layout = new ConfigLayout();
	private final ConfigWidgets widgets;
	private ConfigPainter painter;
	private PlayerPreview preview;
	private Button enableButton;

	private int scroll;
	private int contentHeight;
	private boolean microphoneFailed;
	private boolean rotating;
	private boolean scrollbarDragging;
	private int scrollbarGrab;
	private HeadAnimation builtAnimation;
	private ValueSlider splitHeightSlider;

	private static final long SPLIT_SHOWCASE_MS = 1500L;

	public ConfigScreen(@Nullable Screen parent) {
		super(TalkingHeads.text("config.title"));
		this.parent = parent;
		config = TalkingHeadsConfig.getInstance();
		widgets = new ConfigWidgets(config, this::addRenderableWidget, this::onOptionChanged);
	}

	@Override
	protected void init() {
		if (painter == null) {
			painter = new ConfigPainter(font);
		}

		if (preview == null) {
			preview = new PlayerPreview(minecraft);
		}

		painter.clear();
		widgets.clear();
		widgets.setScreenHeight(height);

		layout.measure(width, height);
		layout.frame(painter, title);

		Column column = layout.column(painter, scroll);
		buildVoiceMods(column);
		buildAnimation(column);
		buildHelmet(column);
		contentHeight = column.height() + ConfigLayout.FRAME_PAD;

		buildFooter();
		buildPreviewControls();

		if (clampScroll()) {
			rebuildWidgets();
			return;
		}

		painter.clip(layout.contentTop, layout.contentBottom);
		refreshWidgets();
	}

	private void buildVoiceMods(Column column) {
		column.heading(TalkingHeads.text("config.category.voice.name"));
		ConfigLayout.Pair row = column.pair();
		widgets.toggle(row.left(), ConfigOptions.PLASMO_VOICE);
		widgets.toggle(row.right(), ConfigOptions.SIMPLE_VOICE_CHAT);
	}

	private void buildAnimation(Column column) {
		column.heading(TalkingHeads.text("config.category.animation.name"));
		widgets.choice(column.full(), ConfigOptions.ANIMATION);

		builtAnimation = config.getAnimation();
		splitHeightSlider = null;
		switch (builtAnimation) {
			case SCALE -> {
				widgets.slider(column.full(), ConfigOptions.SCALE_X);
				widgets.slider(column.full(), ConfigOptions.SCALE_Y);
				widgets.slider(column.full(), ConfigOptions.SCALE_Z);
			}
			case SQUISH -> widgets.slider(column.full(), ConfigOptions.SQUISH_AMOUNT);
			case NOD -> widgets.slider(column.full(), ConfigOptions.NOD_ANGLE);
			case BOUNCE -> widgets.slider(column.full(), ConfigOptions.BOUNCE_HEIGHT);
			case SPLIT_JAW -> {
				splitHeightSlider = widgets.slider(column.full(), ConfigOptions.JAW_SPLIT_HEIGHT);
				widgets.slider(column.full(), ConfigOptions.SPLIT_ANGLE);
			}
			case SPLIT_LIFT -> {
				splitHeightSlider = widgets.slider(column.full(), ConfigOptions.LIFT_SPLIT_HEIGHT);
				widgets.slider(column.full(), ConfigOptions.SPLIT_LIFT);
			}
		}

		widgets.slider(column.full(), ConfigOptions.FADE_TIME);
	}

	private void onOptionChanged() {
		if (config.getAnimation() != builtAnimation) {
			rebuildWidgets();
			return;
		}

		refreshWidgets();
	}

	private void buildHelmet(Column column) {
		column.heading(TalkingHeads.text("config.category.helmet.name"));
		widgets.toggle(column.full(), ConfigOptions.HIDE_HELMET);
		widgets.slider(column.full(), ConfigOptions.HELMET_DELAY, config::isHelmetHideWhileTalking);
	}

	private void buildFooter() {
		ConfigLayout.Pair row = layout.footer();
		enableButton = widgets.button(row.left(), () -> widgets.toggleLabel(ConfigOptions.ENABLE_MOD), ConfigWidgets.withResetHint(ConfigOptions.ENABLE_MOD.tooltip()),
				() -> setEnableMod(!config.isEnableMod()));
		widgets.button(row.right(), "config.done", this::onClose);
	}

	private void setEnableMod(boolean enabled) {
		config.setEnableMod(enabled);
		enableButton.setMessage(widgets.toggleLabel(ConfigOptions.ENABLE_MOD));
	}

	private void buildPreviewControls() {
		widgets.iconButton(layout.control(0), "background", this::backgroundLabel, TalkingHeads.text("config.preview.background.description"),
				() -> IconState.PLAIN, () -> background = background.next(), () -> background = PreviewBackground.DARK);

		widgets.iconButton(layout.control(1), "person", this::subjectLabel, TalkingHeads.text("config.preview.subject.description"),
				() -> IconState.PLAIN, () -> {
					Subject[] subjects = Subject.values();
					preview.setSubject(subjects[(PlayerPreview.subject().ordinal() + 1) % subjects.length]);
				}, () -> preview.setSubject(Subject.YOU));

		widgets.iconButton(layout.control(2), "microphone", this::microphoneLabel, TalkingHeads.text("config.preview.microphone.description"),
				() -> microphoneFailed ? IconState.FAILED : IconState.of(preview.isListening()),
				() -> microphoneFailed = !preview.toggleMicrophone(), () -> {
					microphoneFailed = false;
					preview.stopMicrophone();
				});

		widgets.iconButton(layout.control(3), "play", this::simulationLabel, TalkingHeads.text("config.preview.simulate.description"),
				() -> IconState.of(preview.isSimulating()), () -> {
					preview.toggleSimulation();
					microphoneFailed = false;
				}, preview::stopSimulation);
	}

	private Component backgroundLabel() {
		return TalkingHeads.text("config.preview.background").append(": ").append(background.getText());
	}

	private Component subjectLabel() {
		return TalkingHeads.text("config.preview.subject").append(": ").append(PlayerPreview.subject().getText());
	}

	private Component microphoneLabel() {
		Component state = microphoneFailed
				? TalkingHeads.text("config.preview.microphone.failed")
				: ConfigWidgets.onOff(preview.isListening());
		return TalkingHeads.text("config.preview.microphone").append(": ").append(state);
	}

	private Component simulationLabel() {
		return TalkingHeads.text("config.preview.simulate").append(": ").append(ConfigWidgets.onOff(preview.isSimulating()));
	}

	private boolean clampScroll() {
		int clamped = Math.clamp(scroll, 0, Math.max(0, contentHeight - layout.viewportHeight()));
		boolean moved = clamped != scroll;
		scroll = clamped;
		return moved;
	}

	private void refreshWidgets() {
		widgets.refresh(layout.contentTop, layout.contentBottom);
	}

	@Override
	public void tick() {
		super.tick();
		preview.tick();
		if (splitHeightSlider != null && splitHeightSlider.isInUse(SPLIT_SHOWCASE_MS)) {
			preview.showcase();
		}
	}

	//? if >=26.4 {
	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		drawBackground(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		if (widgets.dropdown().isOpen()) {
			graphics.extractWithoutMouse(() -> super.extractRenderState(graphics));
		} else {
			super.extractRenderState(graphics);
		}
		drawForeground(graphics, graphics.mouseX(), graphics.mouseY());
	}
	//?} elif >=26.1 {
	/*@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		drawBackground(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		boolean blocked = widgets.dropdown().isOpen();
		super.extractRenderState(graphics, blocked ? -1 : mouseX, blocked ? -1 : mouseY, partialTick);
		drawForeground(graphics, mouseX, mouseY);
	}
	*///?} elif >=1.20.2 {
	/*@Override
	public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.renderBackground(graphics, mouseX, mouseY, partialTick);
		drawBackground(graphics);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		boolean blocked = widgets.dropdown().isOpen();
		super.render(graphics, blocked ? -1 : mouseX, blocked ? -1 : mouseY, partialTick);
		drawForeground(graphics, mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		renderBackground(graphics);
		drawBackground(graphics);
		boolean blocked = widgets.dropdown().isOpen();
		super.render(graphics, blocked ? -1 : mouseX, blocked ? -1 : mouseY, partialTick);
		drawForeground(graphics, mouseX, mouseY);
	}
	*///?}

	private void drawBackground(GuiGraphicsExtractor graphics) {
		painter.target(graphics);
		painter.drawBackdrops();
		background.render(painter, layout.previewLeft + 1, layout.previewTop + 1, layout.previewRight - 1, layout.previewBottom - 1);
		painter.frame(layout.previewLeft, layout.previewTop, layout.previewRight, layout.previewBottom, COLOR_BORDER);

		preview.render(painter, layout.previewLeft + 1, layout.previewTop + 1, layout.previewRight - 1, layout.previewBottom - 1);
	}

	private void drawForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		painter.target(graphics);
		painter.drawForeground();
		widgets.drawIcons(painter);
		painter.drawScrollbar(layout.panelRight - ConfigPainter.SCROLLBAR_WIDTH - 1, layout.contentTop, layout.contentBottom, scroll, contentHeight,
				scrollbarDragging || overScrollbar(mouseX, mouseY));
		widgets.dropdown().render(painter, mouseX, mouseY);
	}

	private boolean handleClick(double x, double y, int button) {
		if (widgets.dropdown().isOpen()) {
			return widgets.dropdown().mouseClicked(x, y, button == InputConstants.MOUSE_BUTTON_LEFT);
		}

		if (button == InputConstants.MOUSE_BUTTON_LEFT && startScrollbarDrag(x, y)) {
			return true;
		}

		if (button != InputConstants.MOUSE_BUTTON_RIGHT) {
			return false;
		}

		if (widgets.resetHovered(x, y)) {
			return true;
		}

		if (enableButton.isMouseOver(x, y)) {
			setEnableMod(TalkingHeadsConfig.getNewInstance().isEnableMod());
			return true;
		}

		if (!layout.overPreview(x, y)) {
			return false;
		}

		preview.resetCamera();
		return true;
	}

	private boolean hasScrollbar() {
		return contentHeight > layout.viewportHeight();
	}

	private boolean overScrollbar(double x, double y) {
		return hasScrollbar() && x >= layout.contentRight && x < layout.panelRight
				&& y >= layout.contentTop && y < layout.contentBottom;
	}

	private boolean startScrollbarDrag(double x, double y) {
		if (!overScrollbar(x, y)) {
			return false;
		}

		int view = layout.viewportHeight();
		int height = ConfigPainter.thumbHeight(view, contentHeight);
		int top = ConfigPainter.thumbTop(layout.contentTop, view, scroll, contentHeight);
		boolean onThumb = y >= top && y < top + height;

		setFocused(null);
		scrollbarDragging = true;
		scrollbarGrab = onThumb ? (int) y - top : height / 2;
		dragScrollbar(y);
		return true;
	}

	private void dragScrollbar(double y) {
		int view = layout.viewportHeight();
		int track = view - ConfigPainter.thumbHeight(view, contentHeight);
		int thumbOffset = Math.clamp((int) y - scrollbarGrab - layout.contentTop, 0, Math.max(0, track));
		int target = track <= 0 ? 0 : thumbOffset * (contentHeight - view) / track;
		if (target == scroll) {
			return;
		}

		scroll = target;
		rebuildWidgets();
	}

	private boolean startRotate(double x, double y, int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT || !layout.overPreview(x, y)) {
			return false;
		}

		setFocused(null);
		rotating = true;
		return true;
	}

	private boolean handleRelease(int button) {
		if (button != InputConstants.MOUSE_BUTTON_LEFT) {
			return false;
		}

		if (scrollbarDragging) {
			scrollbarDragging = false;
			return true;
		}

		if (!rotating) {
			return false;
		}

		rotating = false;
		return true;
	}

	private boolean handleDrag(double mouseY, double dragX, double dragY) {
		if (scrollbarDragging) {
			dragScrollbar(mouseY);
			return true;
		}

		if (!rotating) {
			return false;
		}

		preview.rotate(dragX, dragY);
		return true;
	}

	private boolean handleScroll(double x, double y, double amount) {
		if (amount == 0) {
			return false;
		}

		if (widgets.dropdown().isOpen()) {
			widgets.dropdown().close();
			return true;
		}

		if (layout.overPreview(x, y)) {
			preview.zoom(amount);
			return true;
		}

		if (!layout.overSidebar(x, y)) {
			return false;
		}

		if (widgets.nudgeHovered(x, y, amount)) {
			return true;
		}

		if (contentHeight <= layout.viewportHeight()) {
			return true;
		}

		scroll -= (int) Math.signum(amount) * ConfigLayout.SCROLL_STEP;
		rebuildWidgets();
		return true;
	}

	//? if >=1.21.9 {
	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
		if (handleClick(event.x(), event.y(), event.button())) {
			return true;
		}

		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}

		setFocused(null);
		return startRotate(event.x(), event.y(), event.button());
	}

	@Override
	public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
		return handleRelease(event.button()) || super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
		return handleDrag(event.y(), dragX, dragY) || super.mouseDragged(event, dragX, dragY);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (handleClick(mouseX, mouseY, button)) {
			return true;
		}

		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}

		setFocused(null);
		return startRotate(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		return handleRelease(button) || super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		return handleDrag(mouseY, dragX, dragY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}
	*///?}

	//? if >=1.20.2 {
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		return handleScroll(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}
	//?} else {
	/*@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		return handleScroll(mouseX, mouseY, amount) || super.mouseScrolled(mouseX, mouseY, amount);
	}
	*///?}

	@Override
	public void removed() {
		if (preview != null) {
			preview.close();
		}
	}

	@Override
	public void onClose() {
		config.saveAsync();
		TalkingHeadsClient.setScreen(minecraft, parent);
	}

}
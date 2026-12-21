package zako.opt;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import zako.opt.gui.FillBatch;

public abstract class PanelScreen extends Screen {
	protected PanelScreen(Component title) {
		super(title);
	}

	protected abstract void draw(Canvas canvas, int mouseX, int mouseY);

	protected abstract boolean click(double x, double y, int button);

	protected abstract void drag(double x, double y);

	protected abstract void release();

	protected boolean escape() {
		return false;
	}

	protected boolean erase(boolean all) {
		return false;
	}

	protected boolean typed(int codepoint) {
		return false;
	}

	protected boolean overScene() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		if (!overScene()) {
			super.extractBackground(graphics);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return !overScene();
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		draw(new Canvas() {
			@Override
			public void fill(int x0, int y0, int x1, int y1, int argb) {
				graphics.fill(x0, y0, x1, y1, argb);
			}

			@Override
			public void fills(int[] rects, int count) {
				FillBatch.submit(graphics, rects, count);
			}

			@Override
			public void text(Component text, int x, int y, int argb) {
				graphics.text(font, text, x, y, argb, false);
			}

			@Override
			public void text(FormattedCharSequence text, int x, int y, int argb) {
				graphics.text(font, text, x, y, argb, false);
			}

			@Override
			public void text(Component text, int x, int y, int argb, float scale) {
				graphics.pose().pushMatrix();
				graphics.pose().translate(x, y).scale(scale);
				graphics.text(font, text, 0, 0, argb, false);
				graphics.pose().popMatrix();
			}

			@Override
			public void item(Item item, int x, int y, float scale) {
				if (!item.builtInRegistryHolder().areComponentsBound()) {
					return;
				}
				graphics.pose().pushMatrix();
				graphics.pose().translate(x, y).scale(scale);
				graphics.item(new ItemStack(item), 0, 0);
				graphics.pose().popMatrix();
			}

			@Override
			public void clip(int x0, int y0, int x1, int y1) {
				graphics.enableScissor(x0, y0, x1, y1);
			}

			@Override
			public void unclip() {
				graphics.disableScissor();
			}
		}, graphics.mouseX(), graphics.mouseY());
	}

	public void drawOver(GuiGraphicsExtractor graphics) {
		if (width != graphics.guiWidth() || height != graphics.guiHeight()) {
			ScreenInit.init(this, graphics.guiWidth(), graphics.guiHeight());
		}
		extractRenderState(graphics);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return click(event.x(), event.y(), event.button() == InputConstants.MOUSE_BUTTON_LEFT ? 0 : -1) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		drag(event.x(), event.y());
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		release();
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_F3) {
			DebugToggle.toggle();
			return true;
		}
		if (event.isEscape() && escape() || event.key() == InputConstants.KEY_BACKSPACE && erase(event.hasControlDown())) {
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		return typed(event.codepoint()) || super.charTyped(event);
	}
}

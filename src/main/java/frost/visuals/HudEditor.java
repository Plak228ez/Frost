package frost.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Перетаскивание элементов HUD за метки. */
public class HudEditor extends Screen {
	private Module drag;

	HudEditor() {
		super(Component.literal("HUD"));
	}

	private int[] pos(Module m) {
		int i = m.ordinal() - Module.WATERMARK.ordinal();
		int[][] def = {{6, 6}, {6, 26}, {6, 48}, {6, 130}, {width - 170, 6}, {width / 2 + 16, height / 2 + 12}, {6, height - 84}};
		return FrostVisuals.config.pos.getOrDefault(m.name(), def[i]);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		g.drawCenteredString(font, "Тяните метки мышью. ESC: сохранить", width / 2, height / 2 - 30, 0xFFFFFFFF);
		for (Module m : Module.values()) {
			if (m.tab != 1) continue;
			int[] p = pos(m);
			Ui.round(g, p[0], p[1], 84, 14, 0xE08FE3FF);
			g.drawString(font, m.title, p[0] + 4, p[1] + 3, 0xFF0E141A, false);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		for (Module m : Module.values()) {
			if (m.tab != 1) continue;
			int[] p = pos(m);
			if (e.x() >= p[0] && e.x() < p[0] + 84 && e.y() >= p[1] && e.y() < p[1] + 14) drag = m;
		}
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		if (drag != null) {
			int nx = (int) Math.max(0, Math.min(width - 84, e.x() - 42));
			int ny = (int) Math.max(0, Math.min(height - 14, e.y() - 7));
			FrostVisuals.config.pos.put(drag.name(), new int[] {nx, ny});
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		drag = null;
		return true;
	}

	@Override
	public void removed() {
		FrostVisuals.config.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

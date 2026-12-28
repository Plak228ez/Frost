package frost.visuals;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private static final String[] TABS = {"Visuals", "HUD", "Utilities", "Configs"};
	private static final float[] ANIM = new float[Module.values().length];
	private static int tab;
	private int x, y, scroll;
	private String query = "";
	private float open;

	MenuScreen() {
		super(Component.literal("Frost Visuals"));
	}

	@Override
	protected void init() {
		x = width / 2 - 200;
		y = height / 2 - 120;
		if (tab == 3) {
			Config c = FrostVisuals.config;
			field(0, "Discord Application ID", c.appId, v -> c.appId = v);
			field(1, "Макрос G", c.macroG, v -> c.macroG = v);
			field(2, "Макрос H", c.macroH, v -> c.macroH = v);
			field(3, "Макрос J", c.macroJ, v -> c.macroJ = v);
			field(4, "Авто-команда", c.autoCommand, v -> c.autoCommand = v);
			field(5, "Интервал, сек (от 5)", c.autoSeconds, v -> c.autoSeconds = v);
			field(6, "Кликов в секунду", c.clicks, v -> c.clicks = v);
		} else {
			EditBox search = new EditBox(font, x + 230, y + 10, 150, 16, Component.literal("Поиск"));
			search.setHint(Component.literal("Поиск"));
			search.setValue(query);
			search.setResponder(v -> {
				query = v;
				scroll = 0;
			});
			addRenderableWidget(search);
		}
	}

	private void field(int row, String name, String value, Consumer<String> save) {
		EditBox box = new EditBox(font, x + 232, y + 40 + row * 24, 156, 18, Component.literal(name));
		box.setMaxLength(200);
		box.setValue(value);
		box.setResponder(save);
		addRenderableWidget(box);
	}

	private List<Module> cards() {
		List<Module> list = new ArrayList<>();
		for (Module m : Module.values()) {
			boolean found = (m.title + " " + m.info).toLowerCase().contains(query.toLowerCase());
			if (query.isEmpty() ? m.tab == tab : found) list.add(m);
		}
		return list;
	}

	private int cardX(int i) {
		return x + 108 + i % 2 * 144;
	}

	private int cardY(int i) {
		return y + 42 + i / 2 * 46 - scroll;
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float delta) {
		open += (1 - open) * 0.25f;
		int slide = (int) ((1 - open) * 20);
		Ui.round(g, x - 1, y - 1 + slide, 402, 242, 0x608FE3FF);
		Ui.round(g, x, y + slide, 400, 240, 0xF5141519);
		g.fill(x + 100, y + slide, x + 101, y + 240 + slide, 0xFF24262C);
		g.drawString(font, "❄ Frost Visuals", x + 10, y + 14 + slide, FrostVisuals.ICE);
		for (int i = 0; i < TABS.length; i++) {
			int ty = y + 40 + i * 26;
			if (i == tab) Ui.round(g, x + 8, ty, 84, 22, FrostVisuals.ICE);
			g.drawString(font, TABS[i], x + 18, ty + 7, i == tab ? 0xFF0E141A : 0xFFC8D0D8, false);
		}
		g.drawString(font, TABS[tab], x + 110, y + 14, 0xFFFFFFFF);
		if (tab != 1) g.drawString(font, "v1.1", x + 10, y + 224, 0xFF6B707A);
		else {
			Ui.round(g, x + 8, y + 212, 84, 20, 0xFF24262C);
			g.drawCenteredString(font, "Двигать HUD", x + 50, y + 218, FrostVisuals.ICE);
		}

		if (tab == 3) {
			String[] names = {"Discord App ID", "Макрос G", "Макрос H", "Макрос J", "Авто-команда", "Интервал, сек", "Клики в сек."};
			for (int i = 0; i < names.length; i++) g.drawString(font, names[i], x + 112, y + 45 + i * 24, 0xFFC8D0D8);
		} else {
			g.enableScissor(x + 101, y + 34, x + 400, y + 236);
			List<Module> list = cards();
			for (int i = 0; i < list.size(); i++) {
				Module m = list.get(i);
				int cx = cardX(i), cy = cardY(i);
				boolean hover = mx >= cx && mx < cx + 140 && my >= cy && my < cy + 42;
				Ui.round(g, cx, cy, 140, 42, hover ? 0xFF22262E : 0xFF1A1C21);
				g.drawString(font, m.title, cx + 6, cy + 6, 0xFFFFFFFF);
				float a = ANIM[m.ordinal()] += ((m.on() ? 1 : 0) - ANIM[m.ordinal()]) * 0.3f;
				Ui.round(g, cx + 114, cy + 4, 20, 11, m.on() ? FrostVisuals.ICE : 0xFF34363E);
				Ui.round(g, cx + 116 + Math.round(a * 9), cy + 6, 7, 7, 0xFFFFFFFF);
				g.pose().pushMatrix();
				g.pose().translate(cx + 6, cy + 22);
				g.pose().scale(0.65f, 0.65f);
				g.drawWordWrap(font, Component.literal(m.info), 0, 0, 196, 0xFF8A909C);
				g.pose().popMatrix();
			}
			g.disableScissor();
		}
		super.render(g, mx, my, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
		double mx = e.x(), my = e.y();
		for (int i = 0; i < TABS.length; i++) {
			if (mx >= x + 8 && mx < x + 92 && my >= y + 40 + i * 26 && my < y + 62 + i * 26) {
				tab = i;
				scroll = 0;
				query = "";
				rebuildWidgets();
				return true;
			}
		}
		if (tab == 1 && mx >= x + 8 && mx < x + 92 && my >= y + 212 && my < y + 232) {
			FrostVisuals.config.save();
			minecraft.setScreen(new HudEditor());
			return true;
		}
		if (tab != 3 && mx > x + 101 && my >= y + 34 && my < y + 236) {
			List<Module> list = cards();
			for (int i = 0; i < list.size(); i++) {
				if (mx >= cardX(i) && mx < cardX(i) + 140 && my >= cardY(i) && my < cardY(i) + 42) {
					list.get(i).flip();
					return true;
				}
			}
		}
		return super.mouseClicked(e, twice);
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double dx, double dy) {
		int max = Math.max(0, (cards().size() + 1) / 2 * 46 - 194);
		scroll = (int) Math.max(0, Math.min(max, scroll - dy * 20));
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

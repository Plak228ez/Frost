package frost.visuals;

public enum Module {
	SHARDS(0, "Ice Shards", "Ледяные осколки при ударе", true),
	CROSSHAIR(0, "Crosshair", "Ледяной прицел", true),
	BLOCK(0, "Block Overlay", "Подсветка блока", true),
	SNOW(0, "Snow", "Снег вокруг игрока", true),
	TINT(0, "Frost Tint", "Дымка по краям экрана", false),
	FULLBRIGHT(0, "Fullbright", "Видно в темноте", false),
	WATERMARK(1, "Watermark", "Название, FPS и пинг", true),
	COORDS(1, "Coordinates", "Координаты и сервер", true),
	ARMOR(1, "Armor HUD", "Прочность брони", true),
	POTIONS(1, "Potions", "Активные эффекты", true),
	INVENTORY(1, "Inventory HUD", "Инвентарь на экране", false),
	TARGET(1, "Target HUD", "Здоровье и броня цели", true),
	KEYS(1, "Keystrokes", "WASD, пробел, CPS", true),
	ZOOM(2, "Zoom", "Приближение на клавишу C", true),
	SPRINT(2, "Auto Sprint", "Бег без удержания клавиши", false),
	SCROLLER(2, "Item Scroller", "Перенос стаков колесом мыши", true),
	CLICKER(2, "Auto Clicker", "Клики при зажатой ЛКМ. Риск бана", false),
	MACROS(2, "Macros", "Команды на G, H, J. См. Configs", false),
	AUTOCMD(2, "Auto Command", "Команда по таймеру. Риск бана", false),
	RESPAWN(2, "Auto Respawn", "Возрождение после смерти", false),
	DISCORD(2, "Discord Status", "Статус Frost Visuals в Discord", true);

	final int tab;
	final String title, info;
	final boolean def;

	Module(int tab, String title, String info, boolean def) {
		this.tab = tab;
		this.title = title;
		this.info = info;
		this.def = def;
	}

	boolean on() {
		return FrostVisuals.config.on.getOrDefault(name(), def);
	}

	void flip() {
		FrostVisuals.config.on.put(name(), !on());
	}
}

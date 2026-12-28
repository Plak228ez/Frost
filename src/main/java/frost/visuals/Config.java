package frost.visuals;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public Map<String, Boolean> on = new HashMap<>();
	public Map<String, int[]> pos = new HashMap<>();
	public String appId = "", macroG = "/spawn", macroH = "/home", macroJ = "gg", autoCommand = "", autoSeconds = "60", clicks = "8";

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("frostvisuals.json");

	static Config load() {
		try {
			Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
			return c != null ? c : new Config();
		} catch (Exception e) {
			return new Config();
		}
	}

	void save() {
		try {
			Files.writeString(FILE, new Gson().toJson(this));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	static int number(String s, int def, int min, int max) {
		try {
			return Math.max(min, Math.min(max, Integer.parseInt(s.trim())));
		} catch (NumberFormatException e) {
			return def;
		}
	}
}

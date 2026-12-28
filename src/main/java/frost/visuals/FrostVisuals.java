package frost.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import frost.visuals.mixin.SlotAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class FrostVisuals implements ClientModInitializer {
	public static final int ICE = 0xFF8FE3FF;
	public static Config config;
	private KeyMapping menu, zoom;
	private KeyMapping[] macros;
	private int ticks, savedFov = -1;
	private boolean bright;

	@Override
	public void onInitializeClient() {
		config = Config.load();
		KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("frostvisuals", "main"));
		menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
		zoom = key("zoom", GLFW.GLFW_KEY_C, cat);
		macros = new KeyMapping[] {key("macro_g", GLFW.GLFW_KEY_G, cat), key("macro_h", GLFW.GLFW_KEY_H, cat), key("macro_j", GLFW.GLFW_KEY_J, cat)};

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("frostvisuals", "hud"), Hud::render);
		WorldRenderEvents.BEFORE_TRANSLUCENT.register(BlockHighlight::render);

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClientSide() && Module.SHARDS.on() && !player.isSpectator()) {
				ItemParticleOption ice = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BLUE_ICE));
				RandomSource r = player.getRandom();
				for (int i = 0; i < 25; i++) {
					world.addParticle(ice, entity.getX(), entity.getY(0.6), entity.getZ(),
							(r.nextDouble() - 0.5) * 0.4, r.nextDouble() * 0.3, (r.nextDouble() - 0.5) * 0.4);
				}
			}
			return InteractionResult.PASS;
		});

		ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
			if (!(screen instanceof AbstractContainerScreen<?> inv)) return;
			ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, dx, dy) -> {
				Slot slot = ((SlotAccessor) inv).frost$slot();
				if (!Module.SCROLLER.on() || slot == null || !slot.hasItem() || mc.player == null || mc.gameMode == null) return true;
				mc.gameMode.handleInventoryMouseClick(inv.getMenu().containerId, slot.index, 0, ClickType.QUICK_MOVE, mc.player);
				return false;
			});
		});
		Discord.start();
	}

	private static KeyMapping key(String name, int code, KeyMapping.Category cat) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.frostvisuals." + name, InputConstants.Type.KEYSYM, code, cat));
	}

	private void tick(Minecraft mc) {
		while (menu.consumeClick()) mc.setScreen(new MenuScreen());

		boolean zooming = Module.ZOOM.on() && zoom.isDown() && mc.screen == null;
		if (zooming && savedFov < 0) {
			savedFov = mc.options.fov().get();
			mc.options.fov().set(30);
		} else if (!zooming && savedFov >= 0) {
			mc.options.fov().set(savedFov);
			savedFov = -1;
		}

		String[] texts = {config.macroG, config.macroH, config.macroJ};
		for (int i = 0; i < 3; i++) {
			while (macros[i].consumeClick()) if (Module.MACROS.on()) say(mc, texts[i]);
		}

		if (mc.player == null || mc.level == null || mc.isPaused()) {
			ticks = 0;
			return;
		}
		ticks++;
		if (Module.RESPAWN.on() && mc.screen instanceof DeathScreen && ticks % 20 == 0) mc.player.respawn();
		if (Module.SPRINT.on() && mc.screen == null && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) mc.player.setSprinting(true);
		if (Module.CLICKER.on() && mc.screen == null && mc.options.keyAttack.isDown()
				&& ticks % Math.max(1, 20 / Config.number(config.clicks, 8, 1, 20)) == 0) {
			KeyMapping.click(KeyBindingHelper.getBoundKeyOf(mc.options.keyAttack));
		}
		if (Module.AUTOCMD.on() && ticks % (20 * Config.number(config.autoSeconds, 60, 5, 3600)) == 0) say(mc, config.autoCommand);

		if (Module.FULLBRIGHT.on()) {
			if (bright || !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
				mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
				bright = true;
			}
		} else if (bright) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
			bright = false;
		}

		if (Module.SNOW.on()) {
			RandomSource r = mc.player.getRandom();
			for (int i = 0; i < 3; i++) {
				mc.level.addParticle(ParticleTypes.SNOWFLAKE, mc.player.getX() + (r.nextDouble() - 0.5) * 20,
						mc.player.getY() + 2 + r.nextDouble() * 6, mc.player.getZ() + (r.nextDouble() - 0.5) * 20, 0, -0.05, 0);
			}
		}
	}

	private static void say(Minecraft mc, String text) {
		if (mc.player == null || text.isBlank()) return;
		if (text.startsWith("/")) mc.player.connection.sendCommand(text.substring(1));
		else mc.player.connection.sendChat(text);
	}
}

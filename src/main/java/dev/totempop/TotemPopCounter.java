package dev.totempop;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class TotemPopCounter implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyBinding reset = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.totempopcounter.reset", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F10, KeyBinding.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (reset.wasPressed()) {
				PopTracker.reset();
				if (client.player != null) {
					client.player.sendMessage(Text.literal("Totem-Pops zurückgesetzt"), true);
				}
			}
		});

		// Anker-Explosionen haben keinen Verursacher, deshalb merken wir uns eigene Klicks.
		UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
			if (world.isClient()) {
				BlockState state = world.getBlockState(hit.getBlockPos());
				if (state.getBlock() instanceof RespawnAnchorBlock
						&& state.get(RespawnAnchorBlock.CHARGES) > 0
						&& !player.getStackInHand(hand).isOf(Items.GLOWSTONE)) {
					PopTracker.onAnchorUsed(Vec3d.ofCenter(hit.getBlockPos()));
				}
			}
			return ActionResult.PASS;
		});
	}
}

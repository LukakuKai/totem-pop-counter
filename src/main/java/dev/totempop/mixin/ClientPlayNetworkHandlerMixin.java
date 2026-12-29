package dev.totempop.mixin;

import dev.totempop.PopTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
	@Inject(method = "onEntityDamage", at = @At("TAIL"))
	private void totempop$onDamage(EntityDamageS2CPacket packet, CallbackInfo ci) {
		PopTracker.onDamage(packet.entityId(), packet.sourceCauseId());
	}

	@Inject(method = "onEntityStatus", at = @At("TAIL"))
	private void totempop$onStatus(EntityStatusS2CPacket packet, CallbackInfo ci) {
		MinecraftClient client = MinecraftClient.getInstance();
		// 35 = Totem of Undying benutzt
		if (packet.getStatus() == 35 && client.world != null) {
			Entity entity = packet.getEntity(client.world);
			if (entity != null) {
				PopTracker.onPop(entity);
			}
		}
	}
}

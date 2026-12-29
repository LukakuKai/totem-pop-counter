package dev.totempop.mixin;

import dev.totempop.PopTracker;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	private void totempop$addCount(CallbackInfoReturnable<Text> cir) {
		if ((Object) this instanceof OtherClientPlayerEntity other) {
			int pops = PopTracker.get(other.getUuid());
			if (pops > 0) {
				cir.setReturnValue(Text.empty()
						.append(Text.literal("-" + pops + " ").formatted(Formatting.RED))
						.append(cir.getReturnValue()));
			}
		}
	}
}

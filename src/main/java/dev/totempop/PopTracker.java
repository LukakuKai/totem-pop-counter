package dev.totempop;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class PopTracker {
	private static final long WINDOW_MS = 1000;

	private record Damage(int causeId, long time) {}

	private static final Map<UUID, Integer> POPS = new HashMap<>();
	private static final Map<Integer, Damage> LAST_DAMAGE = new HashMap<>();
	private static Vec3d anchorPos;
	private static long anchorTime;

	private PopTracker() {}

	public static void onDamage(int victimId, int causeId) {
		LAST_DAMAGE.put(victimId, new Damage(causeId, System.currentTimeMillis()));
	}

	public static void onAnchorUsed(Vec3d pos) {
		anchorPos = pos;
		anchorTime = System.currentTimeMillis();
	}

	public static void onPop(Entity entity) {
		PlayerEntity me = MinecraftClient.getInstance().player;
		if (me == null || entity == me || !(entity instanceof PlayerEntity)) {
			return;
		}
		Damage damage = LAST_DAMAGE.get(entity.getId());
		long now = System.currentTimeMillis();
		if (damage == null || now - damage.time() > WINDOW_MS) {
			return;
		}
		boolean mine = damage.causeId() == me.getId();
		boolean myAnchor = damage.causeId() == -1 && anchorPos != null
				&& now - anchorTime <= WINDOW_MS && entity.squaredDistanceTo(anchorPos) <= 100;
		if (mine || myAnchor) {
			POPS.merge(entity.getUuid(), 1, Integer::sum);
		}
	}

	public static int get(UUID player) {
		return POPS.getOrDefault(player, 0);
	}

	public static void reset() {
		POPS.clear();
	}
}

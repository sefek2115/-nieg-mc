package pl.snieg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Harmonogram opadów + układanie śniegu wokół graczy.
 * Koszt: raz na sekundę sprawdzenie pogody, a podczas opadu kilka prób na gracza co 2 ticki.
 * Poza opadami: zero pracy.
 */
public final class SnowManager {
	private static boolean wasRaining = false;
	private static long eventStart = 0;
	private static long eventMaxTicks = 0;
	private static final RandomSource RND = RandomSource.create();

	private SnowManager() {}

	public static void onServerStarted(MinecraftServer server) {
		wasRaining = false;
		// pierwszy opad niedługo po starcie (jeśli akurat nie pada)
		ServerLevel level = server.overworld();
		if (level != null && !level.isRaining()) {
			weather(server, "clear", minutes(SnowConfig.startMinMinutes, SnowConfig.startMaxMinutes));
		}
	}

	public static void tick(MinecraftServer server) {
		ServerLevel level = server.overworld();
		if (level == null) return;
		int t = server.getTickCount();

		if (t % 20 == 0) schedule(server, level);
		if (level.isRaining() && t % 2 == 0) accumulate(level);
	}

	private static void schedule(MinecraftServer server, ServerLevel level) {
		boolean raining = level.isRaining();
		long now = level.getGameTime();

		if (raining && !wasRaining) {
			eventStart = now;
			eventMaxTicks = minutes(SnowConfig.durationMinMinutes, SnowConfig.durationMaxMinutes);
			if (level.isThundering()) weather(server, "rain", eventMaxTicks); // bez burz: spokojny śnieg
		}
		if (raining && now - eventStart > eventMaxTicks) {
			weather(server, "clear", minutes(SnowConfig.gapMinMinutes, SnowConfig.gapMaxMinutes));
			wasRaining = false;
			return;
		}
		if (!raining && wasRaining) {
			weather(server, "clear", minutes(SnowConfig.gapMinMinutes, SnowConfig.gapMaxMinutes));
		}
		wasRaining = raining;
	}

	private static void weather(MinecraftServer server, String mode, long ticks) {
		server.getCommands().performPrefixedCommand(
			server.createCommandSourceStack().withSuppressedOutput(), "weather " + mode + " " + ticks);
	}

	private static long minutes(int min, int max) {
		return (long) (min + RND.nextInt(max - min + 1)) * 1200L;
	}

	private static void accumulate(ServerLevel level) {
		int r = SnowConfig.radius;
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator()) continue;
			BlockPos c = player.blockPosition();
			for (int i = 0; i < SnowConfig.attempts; i++) {
				int dx = RND.nextInt(2 * r + 1) - r;
				int dz = RND.nextInt(2 * r + 1) - r;
				if (dx * dx + dz * dz > r * r) continue;
				tryPlace(level, c.getX() + dx, c.getZ() + dz);
			}
		}
	}

	private static void tryPlace(ServerLevel level, int x, int z) {
		// tylko załadowane chunki - nigdy nie wymuszamy ładowania
		if (level.getChunkSource().getChunkNow(x >> 4, z >> 4) == null) return;
		int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		BlockPos pos = new BlockPos(x, y, z);

		Biome biome = level.getBiome(pos).value();
		if (biome.getPrecipitationAt(pos, level.getSeaLevel()) == Biome.Precipitation.NONE) return; // pustynie itp.
		if (biome.shouldSnow(level, pos)) return; // zimne biomy: śnieg układa vanilla
		if (level.getBrightness(LightLayer.BLOCK, pos) >= 10) return; // przy pochodniach nie leży

		BlockState cur = level.getBlockState(pos);
		Block soft = Snieg.SOFT_SNOW;
		if (cur.isAir()) {
			BlockState s = soft.defaultBlockState();
			if (s.canSurvive(level, pos)) level.setBlock(pos, s, Block.UPDATE_CLIENTS);
		} else if (cur.is(soft)) {
			int l = cur.getValue(SoftSnowBlock.LAYERS);
			if (l < SnowConfig.maxLayers) {
				level.setBlock(pos, cur.setValue(SoftSnowBlock.LAYERS, l + 1), Block.UPDATE_CLIENTS);
			}
		}
		// inne bloki (trawa, kwiaty, uprawy) zostają nietknięte - śnieg nie niszczy upraw
	}
}

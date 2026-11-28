package pl.snieg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class Snieg implements ModInitializer {
	public static final String MOD_ID = "snieg";
	public static Block SOFT_SNOW;

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		SnowConfig.load();

		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id("soft_snow"));
		SOFT_SNOW = Registry.register(BuiltInRegistries.BLOCK, key, new SoftSnowBlock(
			BlockBehaviour.Properties.of()
				.mapColor(MapColor.SNOW)
				.noCollision().replaceable().randomTicks()
				.strength(0.1f).sound(SoundType.SNOW)
				.pushReaction(PushReaction.DESTROY)
				.setId(key)));

		ServerLifecycleEvents.SERVER_STARTED.register(SnowManager::onServerStarted);
		ServerTickEvents.END_SERVER_TICK.register(SnowManager::tick);
	}
}

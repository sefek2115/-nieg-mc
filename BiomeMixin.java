package pl.snieg.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.snieg.SnowConfig;

/**
 * Deszcz w biomach z opadami staje się śniegiem (wizualnie i dźwiękowo - bez dźwięku deszczu).
 * Pustynie/sawanny/badlands nadal bez opadów, Nether i End bez zmian.
 */
@Mixin(Biome.class)
public abstract class BiomeMixin {
	@Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true)
	private void snieg$rainToSnow(BlockPos pos, int seaLevel, CallbackInfoReturnable<Biome.Precipitation> cir) {
		if (SnowConfig.rainBecomesSnow && cir.getReturnValue() == Biome.Precipitation.RAIN) {
			cir.setReturnValue(Biome.Precipitation.SNOW);
		}
	}
}

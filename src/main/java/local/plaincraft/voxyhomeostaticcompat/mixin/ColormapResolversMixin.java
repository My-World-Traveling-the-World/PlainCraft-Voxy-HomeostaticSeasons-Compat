package local.plaincraft.voxyhomeostaticcompat.mixin;

import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "homeostaticseasons.common.biome.client.ColormapResolvers", remap = false)
public abstract class ColormapResolversMixin {
    private static final Logger PLAINCRAFT_LOGGER = LoggerFactory.getLogger(
            "PlainCraft Voxy/Homeostatic Seasons Compat");

    @Shadow
    private static ColorResolver builtinGrassColorResolver;

    @Shadow
    private static ColorResolver builtinFoliageColorResolver;

    @Inject(method = "init", at = @At("RETURN"), remap = false)
    private static void plaincraft$repairMissingBuiltinResolvers(CallbackInfo ci) {
        boolean repairedGrass = false;
        boolean repairedFoliage = false;

        if (builtinGrassColorResolver == null) {
            builtinGrassColorResolver = (biome, temperature, humidity) -> biome != null
                    ? biome.getGrassColor(temperature, humidity)
                    : GrassColor.get(temperature, humidity);
            repairedGrass = true;
        }

        if (builtinFoliageColorResolver == null) {
            builtinFoliageColorResolver = (biome, temperature, humidity) -> biome != null
                    ? biome.getFoliageColor()
                    : FoliageColor.getDefaultColor();
            repairedFoliage = true;
        }

        if (repairedGrass || repairedFoliage) {
            PLAINCRAFT_LOGGER.warn(
                    "Repaired missing Homeostatic Seasons vanilla color delegates: grass={}, foliage={}",
                    repairedGrass,
                    repairedFoliage);
        } else {
            PLAINCRAFT_LOGGER.info("Homeostatic Seasons vanilla color delegates are valid");
        }
    }
}

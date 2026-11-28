package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.dimensionlink;

import com.github.mahmudindev.mcmod.createportalintegration.compat.DimensionLinkCompat;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.trains.track.AllPortalTracks;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = AllPortalTracks.class, priority = 1250)
public abstract class AllPortalTracksHMixin {
    @ModifyExpressionValue(
            method = "lambda$tryRegisterSimpleInteraction$0",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/level/Level;OVERWORLD:Lnet/minecraft/resources/ResourceKey;"
            )
    )
    private static ResourceKey<Level> netherOverworldKey(
            ResourceKey<Level> original,
            @Local(argsOnly = true) ServerLevel level
    ) {
        ResourceKey<Level> levelKeyB = DimensionLinkCompat.getWorldOverworld(level, original);
        if (level.getServer().getLevel(levelKeyB) != null) {
            return levelKeyB;
        }

        return original;
    }

    @ModifyArg(
            method = "lambda$tryRegisterSimpleInteraction$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/contraption/train/PortalTrackProvider;fromPortal(Lnet/minecraft/server/level/ServerLevel;Lnet/createmod/catnip/math/BlockFace;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/block/Portal;)Lcom/simibubi/create/api/contraption/train/PortalTrackProvider$Exit;"
            ),
            index = 3
    )
    private static ResourceKey<Level> netherNetherKey(
            ResourceKey<Level> secondDimension,
            @Local(argsOnly = true) ServerLevel level
    ) {
        ResourceKey<Level> levelKeyB = DimensionLinkCompat.getWorldTheNether(level, secondDimension);
        if (level.getServer().getLevel(levelKeyB) != null) {
            return levelKeyB;
        }

        return secondDimension;
    }
}

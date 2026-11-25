package com.github.mahmudindev.mcmod.createportalintegration.fabric.mixin.compat.worldportal;

import com.github.mahmudindev.mcmod.createportalintegration.compat.WorldPortalCompat;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import com.simibubi.create.content.trains.track.AllPortalTracks;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.PortalInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiFunction;

@Mixin(value = AllPortalTracks.class, priority = 750)
public abstract class AllPortalTracksLMixin {
    @Inject(
            method = "fromProbe",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/contraptions/glue/SuperGlueEntity;setPortalEntrancePos()V",
                    shift = At.Shift.AFTER
            ),
            cancellable = true,
            remap = false
    )
    private static void fromProbePrepare(
            ServerLevel level,
            BlockFace inboundTrack,
            ResourceKey<Level> firstDimension,
            ResourceKey<Level> secondDimension,
            BiFunction<ServerLevel, SuperGlueEntity, PortalInfo> portalInfoProvider,
            CallbackInfoReturnable<PortalTrackProvider.Exit> cir,
            @Local(ordinal = 1) LocalRef<ServerLevel> otherLevel,
            @Local SuperGlueEntity probe
    ) {
        if (!level.getBlockState(inboundTrack.getConnectedPos()).is(Blocks.NETHER_PORTAL)) {
            return;
        }

        ServerLevel levelB = level.getServer().getLevel(WorldPortalCompat.setupPortal(
                probe,
                otherLevel.get().dimension()
        ));
        if (levelB != null) {
            otherLevel.set(levelB);
        } else {
            cir.setReturnValue(null);
        }
    }
}

package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core;

import com.github.mahmudindev.mcmod.createportalintegration.CreatePortalIntegration;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.simibubi.create.api.contraption.train.PortalTrackProvider;
import com.simibubi.create.content.trains.track.TrackBlock;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.portal.PortalPlaceholderBlock;

import java.util.List;

@Mixin(TrackBlock.class)
public abstract class TrackBlockMixin {
    @ModifyExpressionValue(
            method = "connectToPortal",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/contraption/train/PortalTrackProvider;isSupportedPortal(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            remap = false
    )
    private boolean connectToPortalSupport(
            boolean original,
            ServerLevel level,
            @Local Direction d,
            @Local(ordinal = 2) BlockPos portalPos,
            @Share(
                    value = "portal",
                    namespace = CreatePortalIntegration.MOD_ID
            ) LocalRef<Portal> portalRef
    ) {
        if (original) {
            return true;
        }

        List<Portal> portals = level.getEntitiesOfClass(
                Portal.class,
                new AABB(portalPos),
                entity -> {
                    return entity.getApproximateFacingDirection() == d.getOpposite();
                }
        );
        if (!portals.isEmpty()) {
            portalRef.set(portals.getFirst());

            return true;
        }

        return false;
    }

    @WrapOperation(
            method = "connectToPortal",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/contraption/train/PortalTrackProvider;getOtherSide(Lnet/minecraft/server/level/ServerLevel;Lnet/createmod/catnip/math/BlockFace;)Lcom/simibubi/create/api/contraption/train/PortalTrackProvider$Exit;"
            ),
            remap = false
    )
    private PortalTrackProvider.Exit connectToPortalOtherSide(
            ServerLevel level,
            BlockFace inboundTrack,
            Operation<PortalTrackProvider.Exit> original,
            @Local(ordinal = 2) BlockPos portalPos,
            @Share(
                    value = "portal",
                    namespace = CreatePortalIntegration.MOD_ID
            ) LocalRef<Portal> portalRef
    ) {
        PortalTrackProvider.Exit result = original.call(level, inboundTrack);
        if (result != null) {
            return result;
        }

        Portal portal = portalRef.get();
        if (portal != null) {
            BlockPos originPos = BlockPos.containing(portal.getOriginPos());

            BlockPos delta = portalPos.subtract(originPos);
            Direction direction = Direction.getNearest(delta.getX(), delta.getY(), delta.getZ());
            int offset = originPos.distManhattan(portalPos);

            BlockPos otherPortalPos = BlockPos.containing(portal.getDestPos());
            Direction targetDirection = inboundTrack.getFace();
            BlockPos otherPos = otherPortalPos.relative(targetDirection);

            return new PortalTrackProvider.Exit(
                    (ServerLevel) portal.getDestinationWorld(),
                    new BlockFace(otherPos.relative(direction, offset), targetDirection.getOpposite())
            );
        }

        return null;
    }

    @ModifyExpressionValue(
            method = "updateShape",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/api/contraption/train/PortalTrackProvider;isSupportedPortal(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean updateShapeSupport(boolean original, @Local(ordinal = 2) BlockState portalState) {
        if (original) {
            return true;
        }

        return portalState.getBlock() instanceof PortalPlaceholderBlock;
    }
}

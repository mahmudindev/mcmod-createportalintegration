package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.trains.entity.Carriage;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import qouteall.imm_ptl.core.McHelper;
import qouteall.imm_ptl.core.portal.Portal;
import qouteall.imm_ptl.core.teleportation.ServerTeleportationManager;

import java.util.UUID;

@Mixin(Carriage.DimensionalCarriageEntity.class)
public abstract class DimensionalCarriageEntityMixin {
    @WrapOperation(
            method = "updatePassengerLoadout",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;getPlayer(Ljava/util/UUID;)Lnet/minecraft/server/level/ServerPlayer;"
            )
    )
    private ServerPlayer updatePassengerLoadoutSkip(PlayerList instance, UUID uUID, Operation<ServerPlayer> original) {
        ServerPlayer player = original.call(instance, uUID);

        if (ServerTeleportationManager.of(instance.getServer()).isTeleporting(player)) {
            return null;
        }

        return player;
    }

    @WrapOperation(
            method = "dismountPlayer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerPlayer;teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDFF)V"
            )
    )
    private void dismountPlayerTeleport(
            ServerPlayer instance,
            ServerLevel arg,
            double d,
            double e,
            double f,
            float g,
            float h,
            Operation<Void> original,
            ServerLevel sLevel
    ) {
        if (!sLevel.getEntitiesOfClass(
                Portal.class,
                new AABB(instance.blockPosition()),
                entity -> {
                    return true;
                }
        ).isEmpty()) {
            ServerTeleportationManager.of(sLevel.getServer()).teleportPlayer(
                    instance,
                    arg.dimension(),
                    new Vec3(d, e, f).add(McHelper.getEyeOffset(instance))
            );
            instance.setYRot(g);
            instance.setXRot(h);
            return;
        }

        original.call(instance, arg, d, e, f, g, h);
    }
}

package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import qouteall.imm_ptl.core.portal.Portal;

@Mixin(Portal.class)
public abstract class PortalMixin {
    @ModifyReturnValue(method = "canTeleportEntity", at = @At("RETURN"), remap = false)
    private boolean canTeleportEntitySupport(boolean original, Entity entity) {
        if (original) {
            if (entity.getRootVehicle() instanceof CarriageContraptionEntity) {
                return false;
            }
        }

        return original;
    }
}

package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core;

import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import qouteall.imm_ptl.core.api.ImmPtlEntityExtension;

@Mixin(CarriageContraptionEntity.class)
public abstract class CarriageContraptionEntityMixin implements ImmPtlEntityExtension {
    @Override
    public boolean imm_ptl_canTeleportThroughPortal(Entity portal) {
        return false;
    }
}

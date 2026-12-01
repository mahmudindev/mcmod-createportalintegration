package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import qouteall.imm_ptl.core.portal.Portal;

@Mixin(AbstractContraptionEntity.class)
public abstract class AbstractContraptionEntityMixin {
    @Inject(
            method = "canCollideWith",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/simibubi/create/content/contraptions/AbstractContraptionEntity;getVehicle()Lnet/minecraft/world/entity/Entity;"
            ),
            cancellable = true
    )
    private void canCollideWithSupport(Entity e, CallbackInfoReturnable<Boolean> cir) {
        if (e instanceof Portal) {
            cir.setReturnValue(false);
        }
    }
}

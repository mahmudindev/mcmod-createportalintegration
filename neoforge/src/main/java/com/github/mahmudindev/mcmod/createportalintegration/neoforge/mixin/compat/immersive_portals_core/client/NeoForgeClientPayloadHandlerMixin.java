package com.github.mahmudindev.mcmod.createportalintegration.neoforge.mixin.compat.immersive_portals_core.client;

import com.llamalad7.mixinextras.injector.ModifyReceiver;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handlers.ClientPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPayloadHandler.class)
public abstract class NeoForgeClientPayloadHandlerMixin {
    @ModifyReceiver(
            method = "handle(Lnet/neoforged/neoforge/network/payload/AdvancedAddEntityPayload;Lnet/neoforged/neoforge/network/handling/IPayloadContext;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getEntity(I)Lnet/minecraft/world/entity/Entity;"
            ),
            require = 0
    )
    private static Level handleAdvancedAddEntityPayloadFix(
            Level instance,
            int i,
            AdvancedAddEntityPayload advancedAddEntityPayload,
            IPayloadContext context
    ) {
        return ((ClientPacketListener) context.listener()).getLevel();
    }
}
